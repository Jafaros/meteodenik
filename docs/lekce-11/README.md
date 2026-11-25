# Lekce 11 v MeteoDeníku

Ověřeno na dostupném emulátoru Medium Phone s API 37. Města přidaná pouze názvem
nemají souřadnice a dál se zobrazují bez teploty.

## Cvičení 11.1

- [Network Inspector](11.1-network-inspector.jpg) zachytil při jedné obnově tři odpovědi HTTP 200. Pro Zlín ukázal 313 B a 80 ms, pro Brno 312 B a 29 ms a pro Uherské Hradiště 311 B a 30 ms.
- [Seznam](11.1-seznam.png) zobrazuje teplotu a stav počasí u všech tří měst. [Detail Brna](11.1-detail.png) přidává vlhkost, vítr a čas měření.
- [Logcat z ověření seznamu a detailu](11.1-logcat.txt) obsahuje úplné URL. Před otevřením detailu i po něm byly zaznamenány přesně tři požadavky, protože seznam i detail používají stejnou pětiminutovou paměťovou cache.

## Cvičení 11.2

| Pokus | Snímek | Logcat |
| --- | --- | --- |
| Letadlový režim po načtení všech tří teplot | [Hláška a zachované teploty](11.2-bez-pripojeni.png) | [BEZ_PRIPOJENI](11.2-bez-pripojeni-logcat.txt) |
| Dočasná cesta `v1/neexistuje` | [Server odmítl požadavek](11.2-http-404.png) | [CHYBA_POZADAVKU, HTTP 404](11.2-http-404-logcat.txt) |
| Dočasný název povinného pole `temp` místo `temperature_2m` | [Odpověď se nepodařilo přečíst](11.2-neplatna-odpoved.png) | [NEPLATNA_ODPOVED](11.2-neplatna-odpoved-logcat.txt) |
| Zapnutí sítě a klepnutí na „Try again“ | [Teploty bez chybové hlášky](11.2-po-opakovani.png) | [Tři nové odpovědi HTTP 200](11.2-po-opakovani-logcat.txt) |

[Lineární indikátor](11.2-nacitani.png) je zachycen během opakování požadavku
s dočasným zpožděním v repository. Testovací cesta, přejmenované pole i zpoždění
byly po měření vráceny.

Při letadlovém režimu si Android ještě pamatoval IP adresu služby a ohlásil
`ConnectException`. Repository ověřuje dostupnost sítě až po selhání spojení.
HTTP 404 má vlastní hlášku, protože server byl dosažitelný a odpověděl.
[Network Inspector](11.2-network-inspector.jpg) zachytil požadavek bez odpovědi
a tři úspěšné odpovědi HTTP 200 po obnovení připojení.
