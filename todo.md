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

- [x] **5. Projekty s více stránkami** (navazuje na úkol 2)
  - Seznam rozdělaných komiksů.
  - Přidání, smazání a řazení stránek.
  - Krok zpět a vpřed.
  - Export celého sešitu do PDF.
  - Stav: všechno je hotové a vyzkoušené na telefonu.
  - Krok zpět platí do zavření aplikace nebo do otevření jiného komiksu.
  - Hotovo, když: jde vytvořit, znovu otevřít a vyexportovat komiks s více stránkami.

- [x] **6. Bohatší komiksová řeč**
  - Více bublin v jednom panelu.
  - Druhy bublin: běžná, myšlenková, křičící.
  - Ocásek, který jde namířit na postavu.
  - Zvuky jako „PRÁSK!“.
  - Vlastní text sprejového nápisu místo pevného „GLITCH“.
  - Stav: všechno je hotové a vyzkoušené na telefonu.
  - Hotovo, když: v panelu může být několik různých bublin a každá jde upravit zvlášť.

- [x] **7. Sdílení jedním kliknutím**
  - Návrh: Web Share API (`navigator.share`), které otevře nabídku sdílení v telefonu. Potřebuje web s HTTPS.
  - Kde sdílení není podporované, nabídnout stažení PNG.
  - Stav: naprogramováno (v aplikaci přes Kotlin, v prohlížeči Web Share API) a vyzkoušeno na telefonu.
  - Hotovo, když: tlačítko Sdílet předá hotový obrázek jiné aplikaci, třeba Instagramu.

- [ ] **8. Rychlejší filtry přes WebGL**
  - Problém: filtry počítá procesor pixel po pixelu v JavaScriptu.
  - Návrh: přepsat je do shaderů, které počítá grafická karta. Současný výpočet nechat jako zálohu.
  - Stav: naprogramováno a porovnáno s původním výpočtem v počítači. Zbývá vyzkoušet plynulost na telefonu.
  - Hotovo, když: posuvníky filtrů reagují plynule i na telefonu a výsledek vypadá stejně jako dřív.