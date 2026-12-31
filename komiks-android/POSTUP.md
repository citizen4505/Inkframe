# InkFrame jako aplikace pro Android

Návod vede od stažení projektu z GitHubu po běžící aplikaci na tvém telefonu (Linux).

## Co je v repozitáři

```
Inkframe/
├── komiks_editor.html          ← editor; upravuj JEN tenhle soubor
└── komiks-android/
    ├── POSTUP.md               ← tento návod
    ├── package.json            ← seznam použitých balíčků a vlastní příkaz "priprav"
    ├── capacitor.config.json   ← název aplikace, ID a složka s webem
    ├── www/index.html          ← kopie editoru, vytvoří ji až `npm run priprav`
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
3. **Git**, který stahuje projekt a hlídá jeho verze. Na Ubuntu a Debianu: `sudo apt-get install git`.

## 2. Příprava projektu

```bash
git clone https://github.com/citizen4505/Inkframe.git   # stáhne projekt i s historií do nové složky Inkframe
cd Inkframe/komiks-android # vstoupit do složky projektu (Linux rozlišuje velká a malá písmena)
npm ci                     # stáhne balíčky přesně ve verzích z package-lock.json (něco jako pip install -r)
npm run priprav            # zkopíruje editor do www/ a odtud do projektu android/
```

Repozitář je soukromý, takže se Git může zeptat na přihlášení. Místo hesla chce osobní přístupový token
(GitHub → Settings → Developer settings → Personal access tokens), heslo k účtu nepřijme.

`git clone` spusť jen poprvé. Novější verzi pak stáhneš příkazem `git pull` ve složce `Inkframe`
a po něm znovu spustíš `npm run priprav`.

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

1. V Android Studiu zvol **Open** a vyber složku `Inkframe/komiks-android/android` (ne tu nad ní).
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
| `resource … not found`, i když soubor existuje | Build → Clean Project a znovu Run |
| Chyba uvnitř editoru | V Chromu na počítači otevřít `chrome://inspect`, vybrat aplikaci, Console |

## 5. Z čeho se projekt skládá

| Soubor v `android/` | K čemu je |
|---|---|
| `app/src/main/AndroidManifest.xml` | Popis aplikace pro systém: obrazovky, ikona, oprávnění |
| `app/src/main/java/…/MainActivity.kt` | Kód hlavní obrazovky |
| `app/src/main/java/…/ObrazekPlugin.kt` | Ukládání do galerie, ukládání PDF a sdílení |
| `app/build.gradle` | Jak aplikaci přeložit, její ID a číslo verze |
| `variables.gradle` | Verze Androidu a knihoven |
| `app/src/main/res/` | Ikony, texty, barvy |
| `app/src/main/res/drawable/ic_launcher_*.xml` | Ikona aplikace: popředí a pozadí zvlášť, telefon je složí a ořízne |

Ve `variables.gradle` je `minSdkVersion = 26` nejstarší podporovaný Android (8.0) a `targetSdkVersion = 37`
verze, pro kterou je aplikace dělaná.

### Jak čteme Kotlin

Oba soubory jsou okomentované řádek po řádku. Složka se jmenuje `java`, ale soubory `.kt` do ní patří taky
a Android Gradle Plugin 9 je překládá sám, bez dalšího nastavení. Pár věcí proti C++ a Pythonu:

| Kotlin | Význam | Podobné |
|---|---|---|
| `val x = 5` / `var x = 5` | nejde / jde znovu přiřadit | `const auto` / `auto` v C++ |
| `class A : B()` | dědičnost | `class A : public B` v C++ |
| `override fun f(x: Int): String` | přepsaná metoda, typ se píše za jméno | `def f(x: int) -> str` v Pythonu |
| `String?` | text nebo `null`; bez `?` null být nesmí | `std::optional` v C++ |
| `a?.b()` | zavolej, jen když `a` není null | |
| `a ?: b` | `a`, a když je null, tak `b` | |
| `soubor.use { … }` | po skončení vždy zavře | `with open(…)` v Pythonu |

`main()` tu není. Když klepneš na ikonu, Android sám vytvoří objekt `MainActivity` a zavolá `onCreate`.

### Cesta obrázku z editoru do galerie

1. Klepneš na **Uložit**. V `komiks_editor.html` funkce `exportuj` vyrobí PNG a `naText` ho převede na text (base64).
2. `android.ulozit({ data, nazev })` předá text přes Capacitor do Kotlinu.
3. `ObrazekPlugin.ulozit` z textu udělá zase bajty a přes MediaStore je zapíše do Obrázky/InkFrame.
4. `call.resolve()` splní Promise v JavaScriptu a editor napíše „Uloženo do galerie“.

**Sdílet** jde stejně, jen se PNG zapíše do dočasné složky aplikace a systém dostane `Intent` s adresou souboru.
Do galerie se ukládá od Androidu 10. Na Androidu 8 a 9 by bylo potřeba zvláštní oprávnění, proto je tam jen Sdílet.

### Cesta komiksu do PDF

1. Klepneš na **Uložit PDF**. Funkce `vyrobPdf` postupně načte každou stránku, nakreslí ji a převede na JPEG.
2. `slozPdf` z obrázků poskládá PDF bez knihovny. Komentáře u ní vysvětlují, z čeho se PDF skládá.
3. `posliPdf` pošle PDF do Kotlinu po kouscích o velikosti 1 MB a `ObrazekPlugin.castPdf` je připisuje do dočasného souboru.
   Celý sešit v jediném textu by mohl telefonu dojít na paměť.
4. `ulozitPdf` hotový soubor zkopíruje do Stažené soubory/InkFrame (od Androidu 10), `sdiletPdf` ho nabídne jiné aplikaci.

## 6. Co ještě není hotové

- **ID aplikace je `cz.kirill.inkframe`.** Neměň ho: aplikaci s jiným ID bere Android jako jinou. Pokud sis dřív nainstaloval
  verzi s dočasným ID `cz.docasne.komikseditor`, platí to i pro ni: zůstane v telefonu vedle nové
  (můžeš ji odinstalovat) a komiks rozdělaný v ní se do InkFrame nepřenese.
- Komiks rozdělaný v prohlížeči na počítači se v aplikaci neobjeví, každá má vlastní úložiště.
