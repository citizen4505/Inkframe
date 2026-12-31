package cz.kirill.inkframe

import android.content.ClipData
import android.content.ContentValues
import android.content.Intent
import android.net.Uri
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
import java.io.OutputStream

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
            val png = prectiData(call)
            zapisDoGalerie(png, prectiNazev(call, "png"))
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
            val png = prectiData(call)
            val soubor = File(slozkaSdileni(), prectiNazev(call, "png"))
            soubor.writeBytes(png)
            otevriSdileni(soubor, "image/png")
            call.resolve()                             // nabídka je otevřená; co uživatel vybere, se nedozvíme
        } catch (e: Exception) {
            call.reject(e.message ?: "neznámá chyba", e)
        }
    }

    // ----- PDF s celým komiksem -----
    // PDF může mít desítky MB, proto ho editor posílá po kouscích a tady se skládá do dočasného souboru.
    // Teprve hotový soubor se uloží nebo sdílí.

    /** Přidá jeden kousek PDF na konec dočasného souboru. První kousek začne soubor znovu od nuly. */
    @PluginMethod
    fun castPdf(call: PluginCall) {
        try {
            val kousek = prectiData(call)
            val soubor = File(slozkaSdileni(), prectiNazev(call, "pdf"))
            // writeBytes soubor přepíše, appendBytes připíše na konec (jako režimy "wb" a "ab" v Pythonu)
            if (call.getBoolean("prvni", false) == true) soubor.writeBytes(kousek) else soubor.appendBytes(kousek)
            call.resolve()
        } catch (e: Exception) {
            call.reject(e.message ?: "neznámá chyba", e)
        }
    }

    /** Zkopíruje hotové PDF do Stažené soubory/InkFrame. Galerie umí jen obrázky a videa. */
    @PluginMethod
    fun ulozitPdf(call: PluginCall) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            call.reject("Ukládání PDF funguje až od Androidu 10")
            return
        }
        try {
            zapisDoStazenych(hotovePdf(call))
            call.resolve()
        } catch (e: Exception) {
            call.reject(e.message ?: "neznámá chyba", e)
        }
    }

    /** Otevře nabídku sdílení s hotovým PDF. */
    @PluginMethod
    fun sdiletPdf(call: PluginCall) {
        try {
            otevriSdileni(hotovePdf(call), "application/pdf")
            call.resolve()
        } catch (e: Exception) {
            call.reject(e.message ?: "neznámá chyba", e)
        }
    }

    // ----- Pomocné funkce -----

    /** Nabídne soubor ostatním aplikacím. typ = druh obsahu (MIME), podle něj systém vybere, kdo ho umí přijmout. */
    private fun otevriSdileni(soubor: File, typ: String) {
        // Jiná aplikace do našich souborů nesmí. FileProvider vyrobí adresu content://…,
        // přes kterou jí dočasně zpřístupníme právě jeden soubor.
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", soubor)

        // Intent = zpráva systému "chci udělat tohle". ACTION_SEND znamená "poslat někam".
        // apply { … } = uvnitř závorek se pracuje přímo s právě vytvořeným objektem
        val zprava = Intent(Intent.ACTION_SEND).apply {
            type = typ
            putExtra(Intent.EXTRA_STREAM, uri)
            clipData = ClipData.newRawUri(null, uri)              // náhled v nabídce
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)       // příjemce smí soubor přečíst
        }
        activity.startActivity(Intent.createChooser(zprava, null))
    }

    /** JavaScript posílá jen text, proto soubor přijde v base64 (bajty zapsané písmeny). */
    private fun prectiData(call: PluginCall): ByteArray {
        val text = call.getString("data") ?: throw IOException("chybí data souboru")
        return Base64.decode(text, Base64.DEFAULT)
    }

    /** Název souboru; cokoli kromě písmen, číslic, - a _ se nahradí, aby nešlo zapsat do jiné složky. */
    private fun prectiNazev(call: PluginCall, pripona: String): String {
        val nazev = call.getString("nazev") ?: "InkFrame"
        return nazev.replace(Regex("[^A-Za-z0-9_-]"), "_") + "." + pripona
    }

    /**
     * Zapíše PNG tam, odkud čte galerie.
     *
     * Složené závorky na konci volání jsou lambda (nepojmenovaná funkce). Když je lambda posledním
     * parametrem, píše se v Kotlinu až za kulatou závorku. it = její jediný parametr, tady otevřený soubor.
     */
    @RequiresApi(Build.VERSION_CODES.Q)
    private fun zapisDoGalerie(png: ByteArray, nazev: String) {
        zapisDoMediaStore(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, Environment.DIRECTORY_PICTURES, "image/png", nazev) {
            it.write(png)
        }
    }

    /** Totéž pro PDF ve Stažených souborech. Kopíruje se po částech, takže se celé PDF nemusí vejít do paměti. */
    @RequiresApi(Build.VERSION_CODES.Q)
    private fun zapisDoStazenych(pdf: File) {
        zapisDoMediaStore(MediaStore.Downloads.EXTERNAL_CONTENT_URI, Environment.DIRECTORY_DOWNLOADS, "application/pdf", pdf.name) { vystup ->
            pdf.inputStream().use { vstup -> vstup.copyTo(vystup) }
        }
    }

    /**
     * MediaStore = databáze souborů, které vidí i ostatní aplikace. Nejdřív se založí záznam,
     * pak se do něj zapíšou bajty. IS_PENDING = 1 ho do té doby před ostatními skryje.
     *
     * Typ (OutputStream) -> Unit znamená "funkce, která dostane OutputStream a nic nevrací",
     * jako std::function<void(OutputStream&)> v C++.
     */
    @RequiresApi(Build.VERSION_CODES.Q)
    private fun zapisDoMediaStore(sbirka: Uri, slozka: String, typ: String, nazev: String, zapis: (OutputStream) -> Unit) {
        val databaze = context.contentResolver
        val zaznam = ContentValues().apply {           // ContentValues = slovník sloupec → hodnota
            put(MediaStore.MediaColumns.DISPLAY_NAME, nazev)
            put(MediaStore.MediaColumns.MIME_TYPE, typ)
            put(MediaStore.MediaColumns.RELATIVE_PATH, "$slozka/InkFrame")
            put(MediaStore.MediaColumns.IS_PENDING, 1)
        }
        val uri = databaze.insert(sbirka, zaznam)
            ?: throw IOException("úložiště nepřijalo nový soubor")
        try {
            // use { … } soubor po skončení vždy zavře, jako "with open(…)" v Pythonu
            val vystup = databaze.openOutputStream(uri) ?: throw IOException("soubor nejde zapsat")
            vystup.use { zapis(it) }                   // co se zapíše, určí předaná funkce
            zaznam.clear()
            zaznam.put(MediaStore.MediaColumns.IS_PENDING, 0)
            databaze.update(uri, zaznam, null, null)
        } catch (e: Exception) {
            databaze.delete(uri, null, null)           // nenechat po sobě rozbitý záznam
            throw e
        }
    }

    /** Dočasná složka aplikace pro sdílené soubory. Starší než den přitom uklidí. */
    private fun slozkaSdileni(): File {
        val slozka = File(context.cacheDir, "sdilene")
        slozka.mkdirs()
        val vcera = System.currentTimeMillis() - 24 * 60 * 60 * 1000L
        // ?. = zavolej, jen když vlevo není null
        slozka.listFiles()?.filter { it.lastModified() < vcera }?.forEach { it.delete() }
        return slozka
    }

    /** Najde PDF, které editor předtím poslal přes castPdf. */
    private fun hotovePdf(call: PluginCall): File {
        val soubor = File(slozkaSdileni(), prectiNazev(call, "pdf"))
        if (!soubor.exists()) throw IOException("PDF se nepodařilo připravit")
        return soubor
    }
}
