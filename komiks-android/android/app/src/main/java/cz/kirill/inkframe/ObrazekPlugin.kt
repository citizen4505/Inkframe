package cz.kirill.inkframe

import android.content.ClipData
import android.content.ContentValues
import android.content.Intent
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.util.Base64
import androidx.annotation.RequiresApi
import androidx.core.content.FileProvider
import com.getcapacitor.JSObject
import com.getcapacitor.Plugin
import com.getcapacitor.PluginCall
import com.getcapacitor.PluginMethod
import com.getcapacitor.annotation.CapacitorPlugin
import java.io.File
import java.io.IOException

/**
 * Most mezi editorem (JavaScript) a Androidem.
 *
 * Editor volá třeba Capacitor.Plugins.Obrazek.ulozit({ data, nazev }) a dostane Promise.
 * call.resolve() ji splní, call.reject("…") ji ukončí chybou.
 * Capacitor spouští tyhle metody mimo hlavní vlákno, takže zápis souboru nezasekne obrazovku.
 */
@CapacitorPlugin(name = "Obrazek")                     // jméno, pod kterým plugin vidí JavaScript
class ObrazekPlugin : Plugin() {

    /** Řekne editoru, jestli umíme ukládat do galerie. Bez zvláštního oprávnění to jde od Androidu 10. */
    @PluginMethod
    fun moznosti(call: PluginCall) {
        val vysledek = JSObject()                      // val = proměnná, kterou nejde znovu přiřadit (const)
        vysledek.put("galerie", Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q)   // Q = Android 10
        call.resolve(vysledek)
    }

    /** Uloží PNG do galerie, do složky Obrázky/InkFrame. */
    @PluginMethod
    fun ulozit(call: PluginCall) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            call.reject("Ukládání do galerie funguje až od Androidu 10")
            return
        }
        try {
            zapisDoGalerie(prectiPng(call), prectiNazev(call))
            call.resolve()
        } catch (e: Exception) {                       // třeba plný disk
            // ?: = "když je vlevo null, vezmi to vpravo"
            call.reject(e.message ?: "neznámá chyba", e)
        }
    }

    /** Otevře systémovou nabídku sdílení. */
    @PluginMethod
    fun sdilet(call: PluginCall) {
        try {
            val soubor = pripravSoubor(prectiPng(call), prectiNazev(call))

            // Jiná aplikace do našich souborů nesmí. FileProvider vyrobí adresu content://…,
            // přes kterou jí dočasně zpřístupníme právě jeden soubor.
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", soubor)

            // Intent = zpráva systému "chci udělat tohle". ACTION_SEND znamená "poslat někam".
            // apply { … } = uvnitř závorek se pracuje přímo s právě vytvořeným objektem
            val zprava = Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, uri)
                clipData = ClipData.newRawUri(null, uri)              // náhled obrázku v nabídce
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)       // příjemce smí soubor přečíst
            }
            activity.startActivity(Intent.createChooser(zprava, null))
            call.resolve()                             // nabídka je otevřená; co uživatel vybere, se nedozvíme
        } catch (e: Exception) {
            call.reject(e.message ?: "neznámá chyba", e)
        }
    }

    // ----- Pomocné funkce -----

    /** JavaScript posílá jen text, proto obrázek přijde v base64 (bajty zapsané písmeny). */
    private fun prectiPng(call: PluginCall): ByteArray {
        val text = call.getString("data") ?: throw IOException("chybí data obrázku")
        return Base64.decode(text, Base64.DEFAULT)
    }

    /** Název souboru; cokoli kromě písmen, číslic, - a _ se nahradí, aby nešlo zapsat do jiné složky. */
    private fun prectiNazev(call: PluginCall): String {
        val nazev = call.getString("nazev") ?: "InkFrame"
        return nazev.replace(Regex("[^A-Za-z0-9_-]"), "_") + ".png"
    }

    /**
     * MediaStore = databáze obrázků, ze které čte galerie. Nejdřív se založí záznam,
     * pak se do něj zapíšou bajty. IS_PENDING = 1 ho do té doby před galerií skryje.
     */
    @RequiresApi(Build.VERSION_CODES.Q)
    private fun zapisDoGalerie(png: ByteArray, nazev: String) {
        val databaze = context.contentResolver
        val zaznam = ContentValues().apply {           // ContentValues = slovník sloupec → hodnota
            put(MediaStore.Images.Media.DISPLAY_NAME, nazev)
            put(MediaStore.Images.Media.MIME_TYPE, "image/png")
            put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/InkFrame")
            put(MediaStore.Images.Media.IS_PENDING, 1)
        }
        val uri = databaze.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, zaznam)
            ?: throw IOException("galerie nepřijala nový obrázek")
        try {
            // use { … } soubor po skončení vždy zavře, jako "with open(…)" v Pythonu
            val vystup = databaze.openOutputStream(uri) ?: throw IOException("obrázek nejde zapsat")
            vystup.use { it.write(png) }               // it = automatické jméno parametru, tady vystup
            zaznam.clear()
            zaznam.put(MediaStore.Images.Media.IS_PENDING, 0)
            databaze.update(uri, zaznam, null, null)
        } catch (e: Exception) {
            databaze.delete(uri, null, null)           // nenechat v galerii rozbitý záznam
            throw e
        }
    }

    /** Zapíše PNG do dočasné složky aplikace. Soubory starší než den přitom uklidí. */
    private fun pripravSoubor(png: ByteArray, nazev: String): File {
        val slozka = File(context.cacheDir, "sdilene")
        slozka.mkdirs()
        val vcera = System.currentTimeMillis() - 24 * 60 * 60 * 1000L
        // ?. = zavolej, jen když vlevo není null
        slozka.listFiles()?.filter { it.lastModified() < vcera }?.forEach { it.delete() }
        return File(slozka, nazev).apply { writeBytes(png) }
    }
}
