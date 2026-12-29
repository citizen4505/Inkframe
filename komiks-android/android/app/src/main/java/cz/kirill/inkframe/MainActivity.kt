package cz.kirill.inkframe

import android.os.Bundle
import androidx.activity.addCallback
import androidx.activity.enableEdgeToEdge
import com.getcapacitor.BridgeActivity

// Dvojtečka = dědičnost, jako v C++. BridgeActivity je hotová obrazovka Capacitoru s WebView.
class MainActivity : BridgeActivity() {

    // Bundle? = "Bundle nebo null". Bez otazníku Kotlin null vůbec nepřipustí.
    override fun onCreate(savedInstanceState: Bundle?) {
        // Plugin se musí přihlásit dřív, než původní onCreate vytvoří WebView a načte editor
        registerPlugin(ObrazekPlugin::class.java)
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()                             // kreslit i pod stavový řádek
        nastavZpet()
    }

    /** Tlačítko (nebo gesto) Zpět: nejdřív ho nabídne editoru, a teprve když nemá co zavřít, opustí aplikaci. */
    private fun nastavZpet() {
        // Blok { … } je funkce, kterou Android zavolá při každém Zpět (jako lambda v C++ nebo Pythonu)
        onBackPressedDispatcher.addCallback(this) {
            // Spustí v editoru funkci zpet(). Odpověď přijde později jako text, proto další blok.
            bridge.webView.evaluateJavascript("typeof zpet === 'function' && zpet()") { odpoved ->
                if (odpoved != "true") {
                    isEnabled = false                  // vypnout sebe, jinak bychom volali sami sebe dokola
                    onBackPressedDispatcher.onBackPressed()   // běžné chování systému
                    isEnabled = true                   // po návratu do aplikace zase fungovat
                }
            }
        }
    }
}
