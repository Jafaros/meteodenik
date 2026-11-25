# Lekce 11 v MeteoDeníku

Ověřeno na dostupném emulátoru Medium Phone s API 37. Města přidaná pouze názvem
nemají souřadnice a dál se zobrazují bez teploty.

## Cvičení 11.1

- [Network Inspector](11.1-network-inspector.jpg) zachytil při jedné obnově tři odpovědi HTTP 200. Pro Zlín ukázal 313 B a 80 ms, pro Brno 312 B a 29 ms a pro Uherské Hradiště 311 B a 30 ms.
- [Seznam](11.1-seznam.png) zobrazuje teplotu a stav počasí u všech tří měst. [Detail Brna](11.1-detail.png) přidává vlhkost, vítr a čas měření.
- [Logcat z ověření seznamu a detailu](11.1-logcat.txt) obsahuje úplné URL. Před otevřením detailu i po něm byly zaznamenány přesně tři požadavky, protože seznam i detail používají stejnou pětiminutovou paměťovou cache.
