# 011 – Image to App – nápady na rozšíření

Základ (podle cvičení): tlačítko „Vybrat obrázek“ otevře galerii přes
`ActivityResultContracts.GetContent()` a vybraný obrázek se zobrazí v `ImageView`.
Žádná oprávnění v manifestu nejsou potřeba.

## Co mi navrhla AI (+ moje nápady)

- otáčení obrázku o 90°
- filtry (černobílý, sépie, inverze barev)
- ořez obrázku
- sdílení do jiné aplikace
- přidání textu / popisku do obrázku
- zobrazení informací o souboru (název, velikost, rozměry)
- uložení upravené verze zpět do galerie
- výběr více obrázků najednou a jejich zobrazení v mřížce
- vyfocení obrázku rovnou fotoaparátem
- nastavení obrázku jako tapety
- *(moje)* zachovat obrázek i po otočení telefonu – v základní verzi zmizí

## Co jsem udělala

- **otáčení** doleva / doprava (`Matrix.postRotate`)
- **černobílý filtr** – přepínací tlačítko, `ColorMatrix.setSaturation(0f)`
- **info o obrázku** – název souboru, rozměry v px, velikost a MIME typ
- **sdílení** upraveného obrázku přes `FileProvider` a `Intent.ACTION_SEND`
- obrázek (i s otočením a filtrem) **zůstane po otočení displeje**
- velké fotky se při načítání zmenší, aby appka nežrala zbytečně paměť

## Tip na testování v emulátoru

Když v emulátoru nejsou fotky, stačí přetáhnout `.jpg`/`.png` z počítače
do okna emulátoru – uloží se do Downloads.
