# TODO – InkFrame

Soubor: `komiks_editor.html`

- [x] **1. Oprava písem**
  - Problém: po přepnutí stylu se znaky s háčky (ř, š, ě) a nápis GLITCH vykreslí náhradním písmem. Spraví to až další překreslení.
  - Příčina: `loadFont()` volá `document.fonts.load()` bez ukázky textu, takže nenačte sadu latin-ext. Na písma nálepek (Permanent Marker, Space Mono) se nečeká vůbec.
  - Návrh: předat do `load()` i text s českými znaky a před vykreslením počkat také na písma nálepek.
  - Hotovo, když: hned první vykreslení po přepnutí stylu má správná písma.

- [x] **2. Ukládání práce**
  - Problém: po obnovení stránky zmizí texty, fotky i nastavení.
  - Návrh: průběžně ukládat v prohlížeči (IndexedDB, protože fotky jsou na localStorage moc velké).
  - Hotovo, když: po obnovení stránky je komiks ve stejném stavu.

- [x] **3. Posun a přiblížení fotky**
  - Problém: funkce `cover()` ořezává fotku vždy na střed, takže může useknout hlavu.
  - Návrh: každému panelu přidat vlastní posun a přiblížení a použít je v `cover()`.
  - Hotovo, když: v každém panelu jde nastavit výřez fotky a panel zůstane celý zakrytý.

## Další rozvoj

- [x] **4. Dotykové ovládání** (navazuje na úkol 3)
  - Fotku posouvat jedním prstem a přibližovat dvěma.
  - Bublinu přetáhnout prstem.
  - Text upravit klepnutím přímo v panelu.
  - Vyzkoušeno na telefonu, včetně tlačítka „Přiblížit panel“.
  - Doplněno: volné přiblížení a posun celé stránky (dva prsty mimo vybranou fotku, tlačítka − a +, ruka ✋). Vyzkoušeno na telefonu.
  - Hotovo, když: na telefonu jde komiks upravit přímo v náhledu.

- [ ] **5. Projekty s více stránkami** (navazuje na úkol 2)
  - Seznam rozdělaných komiksů.
  - Přidání, smazání a řazení stránek.
  - Krok zpět a vpřed.
  - Export celého sešitu do PDF.
  - Hotovo, když: jde vytvořit, znovu otevřít a vyexportovat komiks s více stránkami.

- [ ] **6. Bohatší komiksová řeč**
  - Více bublin v jednom panelu.
  - Druhy bublin: běžná, myšlenková, křičící.
  - Ocásek, který jde namířit na postavu.
  - Zvuky jako „PRÁSK!“.
  - Vlastní text sprejového nápisu místo pevného „GLITCH“.
  - Stav: více bublin v panelu je naprogramováno a vyzkoušeno na telefonu. Druhy bublin, ocásek, zvuky a vlastní nápis ještě chybí.
  - Hotovo, když: v panelu může být několik různých bublin a každá jde upravit zvlášť.

- [x] **7. Sdílení jedním kliknutím**
  - Návrh: Web Share API (`navigator.share`), které otevře nabídku sdílení v telefonu. Potřebuje web s HTTPS.
  - Kde sdílení není podporované, nabídnout stažení PNG.
  - Stav: naprogramováno (v aplikaci přes Kotlin, v prohlížeči Web Share API) a vyzkoušeno na telefonu.
  - Hotovo, když: tlačítko Sdílet předá hotový obrázek jiné aplikaci, třeba Instagramu.

- [ ] **8. Chytré funkce**
  - Automatický výřez fotky podle obličeje.
  - Později: návrh popisků z fotek pomocí AI (nejspíš bude potřebovat internet a placenou službu).
  - Hotovo, když: po vložení fotky zůstane obličej v panelu vidět. Popisky pomocí AI rozhodnout zvlášť.

- [ ] **9. Rychlejší filtry přes WebGL**
  - Problém: filtry počítá procesor pixel po pixelu v JavaScriptu.
  - Návrh: přepsat je do shaderů, které počítá grafická karta. Současný výpočet nechat jako zálohu.
  - Hotovo, když: posuvníky filtrů reagují plynule i na telefonu a výsledek vypadá stejně jako dřív.

## Cesta na Google Play

Cíl: vydat aplikaci na Google Play a naučit se při tom vyrábět aplikace pro Android.
Postup: Capacitor (zabalí současný editor do aplikace) a části pro Android v Kotlinu.

**První verze obsahuje:** úkoly 1 (písma), 2 (ukládání), 3 (posun fotky), 4 (dotykové ovládání) a 7 (sdílení). Ostatní úkoly přijdou v aktualizacích.

- [x] **A. První spuštění**
  - Nainstalovat na počítač Android Studio.
  - Zabalit editor pomocí Capacitoru. Projekt je v `komiks-android/`, návod v `komiks-android/POSTUP.md`. Přeloženo a běží na telefonu.
  - Projít si, z čeho se projekt skládá.
  - Hotovo, když: editor běží jako aplikace na vlastním telefonu.

- [ ] **B. První vlastní Kotlin**
  - Uložení obrázku do galerie.
  - Tlačítko Sdílet (úkol 7; v aplikaci přes Kotlin místo Web Share API).
  - Stav: `ObrazekPlugin.kt` je hotový a vyzkoušený na telefonu, zbývá projít kód. Do galerie se ukládá od Androidu 10, na starších je jen Sdílet.
  - Hotovo, když: obojí funguje na telefonu a rozumím kódu, který to dělá.

- [x] **C. Dotažení aplikace**
  - Úkoly 1 až 4.
  - Ikona aplikace a chování tlačítka Zpět. Vyzkoušeno na telefonu.
  - Hotovo, když: na telefonu jde bez potíží vytvořit celý komiks.

- [ ] **D. Vydání**
  - [ ] Založit vývojářský účet (jednorázově 25 USD, Google ověřuje totožnost).
  - [ ] Sehnat aspoň 12 testerů. Začít už během vývoje.
  - [ ] Podepsat aplikaci a bezpečně zazálohovat podpisový klíč.
  - [ ] Připravit popis, obrázky do obchodu a zásady ochrany soukromí.
  - [ ] Uzavřené testování: aspoň 12 lidí přihlášených nepřetržitě 14 dní (platí pro nové osobní účty).
  - [ ] Požádat o zveřejnění. Posouzení trvá obvykle do 7 dnů.
  - Pravidla testování: https://support.google.com/googleplay/android-developer/answer/14151465?hl=en
  - Hotovo, když: aplikaci si může kdokoli stáhnout z Google Play.

- [ ] **E. Volitelně: nativní vzhled**
  - Přepsat obrazovky do Kotlinu a Jetpack Compose.
