package cz.kirill.inkframe

import android.os.Bundle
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
    }
}
