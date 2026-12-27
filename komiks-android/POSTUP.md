# InkFrame jako aplikace pro Android

Návod vede od rozbalení archivu po běžící aplikaci na tvém telefonu (Linux).

## Co je v archivu

```
inkframe/
├── komiks_editor.html          ← editor; upravuj JEN tenhle soubor
└── komiks-android/
    ├── POSTUP.md               ← tento návod
    ├── package.json            ← seznam použitých balíčků a vlastní příkaz "priprav"
    ├── capacitor.config.json   ← název aplikace, ID a složka s webem
    ├── www/index.html          ← kopie editoru, přepisuje se automaticky
    └── android/                ← projekt pro Android Studio
```

**Jak to funguje:** Capacitor vytvoří běžnou aplikaci pro Android s jedinou obrazovkou. Na ní je
WebView, tedy prohlížeč bez adresního řádku, a v něm běží editor uložený přímo v aplikaci.
Internet nepotřebuje.

## 1. Co nainstalovat

1. **Android Studio** z <https://developer.android.com/studio>. Capacitor 9 chce verzi 2026.1.4 nebo novější.
   Rozbal ho a spusť `android-studio/bin/studio` (ve starších verzích `studio.sh`).
   Při prvním spuštění nech průvodce stáhnout Android SDK, tedy knihovny a nástroje pro překlad.
   Javu zvlášť neinstaluj, je součástí Android Studia.
2. **Node.js 24 nebo novější** z <https://nodejs.org/en/download>. Pohání nástroje Capacitoru, do telefonu se nedostane.
   Verzi vypíše `node --version`. V repozitáři distribuce bývá starší.

## 2. Příprava projektu

```bash
cd inkframe/komiks-android   # vstoupit do složky projektu
npm ci                     # stáhne balíčky přesně ve verzích z package-lock.json (něco jako pip install -r)
npm run priprav            # zkopíruje editor do www/ a odtud do projektu android/
```

`npm ci` stačí jednou. `npm run priprav` spusť **po každé změně** `komiks_editor.html`, jinak v telefonu
poběží stará verze. Co dělá, vidíš v `package.json` (`&&` = další příkaz jen když předchozí uspěl):

```
mkdir -p www && cp ../komiks_editor.html www/index.html && cap sync android
```

## 3. Příprava telefonu

Potřebuješ Android 8.0 nebo novější.

1. Nastavení → Informace o telefonu → 7× klepni na **Číslo sestavení**. Objeví se Možnosti pro vývojáře.
   (Názvy se u výrobců trochu liší.)
2. V Možnostech pro vývojáře zapni **Ladění USB**.
3. Linuxu povol přístup k telefonu. Na Ubuntu a Debianu:

   ```bash
   sudo apt-get install android-sdk-platform-tools-common   # pravidla udev = kdo smí k USB zařízení
   sudo usermod -aG plugdev $LOGNAME                         # přidá tě do skupiny plugdev
   ```

   Pak se odhlas a přihlas. Na jiné distribuci se balíček i skupina mohou jmenovat jinak.
4. Připoj telefon datovým kabelem a potvrď na něm dotaz na ladění z tohoto počítače.

Od Androidu 11 to jde i přes Wi-Fi: v Android Studiu Device Manager → Pair Devices Using Wi-Fi.

## 4. Spuštění

1. V Android Studiu zvol **Open** a vyber složku `inkframe/komiks-android/android` (ne tu nad ní).
2. Počkej, až dole doběhne **Gradle sync**. Gradle je překladový systém, obdoba make/CMake.
   Poprvé stahuje hodně dat a trvá to.
3. Nahoře vyber svůj telefon a klikni na zelený trojúhelník **Run**.

Když Android Studio nabídne povýšení AGP nebo Gradle, odmítni ho. Verze jsou sladěné s Capacitorem 9.

**Když něco nejde**

| Příznak | Co zkusit |
|---|---|
| Telefon není v seznamu | Krok 3 znovu, jiný kabel, `~/Android/Sdk/platform-tools/adb devices` |
| `unauthorized` u telefonu | Potvrdit dotaz na displeji telefonu |
| Chybí `:capacitor-android` | Nejdřív `npm ci`, pak File → Sync Project with Gradle Files |
| V telefonu je stará verze editoru | `npm run priprav` a znovu Run |
| Chyba uvnitř editoru | V Chromu na počítači otevřít `chrome://inspect`, vybrat aplikaci, Console |

## 5. Z čeho se projekt skládá

| Soubor v `android/` | K čemu je |
|---|---|
| `app/src/main/AndroidManifest.xml` | Popis aplikace pro systém: obrazovky, ikona, oprávnění |
| `app/src/main/java/…/MainActivity.java` | Kód hlavní obrazovky |
| `app/build.gradle` | Jak aplikaci přeložit, její ID a číslo verze |
| `variables.gradle` | Verze Androidu a knihoven |
| `app/src/main/res/` | Ikony, texty, barvy |

Ve `variables.gradle` je `minSdkVersion = 26` nejstarší podporovaný Android (8.0) a `targetSdkVersion = 37`
verze, pro kterou je aplikace dělaná. Google Play dnes u nových aplikací vyžaduje aspoň 36.

### MainActivity po řádcích

Soubor vygeneroval Capacitor v Javě. Ve kroku B ho můžeme převést na Kotlin.

```java
package cz.kirill.inkframe;                            // jmenný prostor, jako namespace v C++

import android.os.Bundle;                              // import = zpřístupní třídu z jiného balíku
import androidx.activity.EdgeToEdge;
import com.getcapacitor.BridgeActivity;

// extends = dědičnost, v C++ ": public BridgeActivity".
// BridgeActivity je hotová obrazovka Capacitoru: vytvoří WebView a načte do něj index.html.
public class MainActivity extends BridgeActivity {

    @Override                                          // přepisuje metodu předka, jako override v C++
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);            // napřed původní metoda, v C++ BridgeActivity::onCreate(…)
        EdgeToEdge.enable(this);                       // kreslit i pod stavový řádek
    }
}
```

`main()` tu není. Když klepneš na ikonu, Android sám vytvoří objekt `MainActivity` a zavolá `onCreate`.

## 6. Co ještě není hotové

- **Aplikaci zatím nikdo nepřeložil ani nespustil na telefonu.** Projekt vygeneroval oficiální nástroj Capacitoru,
  ale překlad potřebuje Android SDK, které při přípravě nebylo dostupné. První překlad proběhne u tebe.
- **Stáhnout PNG v aplikaci nejspíš nebude fungovat.** WebView neumí samo stahovat z `blob:` adres.
  Ukládání do galerie a sdílení je krok B, první vlastní Kotlin.
- **ID aplikace je `cz.kirill.inkframe`.** Po zveřejnění na Google Play ho už nejde změnit. Pokud sis dřív nainstaloval
  verzi s dočasným ID `cz.docasne.komikseditor`, bere ji Android jako jinou aplikaci: zůstane v telefonu vedle nové
  (můžeš ji odinstalovat) a komiks rozdělaný v ní se do InkFrame nepřenese.
- Komiks rozdělaný v prohlížeči na počítači se v aplikaci neobjeví, každá má vlastní úložiště.
