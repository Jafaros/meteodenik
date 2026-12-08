# Ověření cvičení 9.1 a 9.2

## 9.1 – Načtení historie

Po stisku **Načti historii** se zobrazil indikátor a tlačítko se vypnulo. Během načítání šel seznam posunout z Brna až k posledním městům. Po dokončení se zobrazilo sedm hodnot a tlačítko bylo znovu dostupné.

- [Posunutý seznam během načítání](9.1-nacitani.png)
- [Sedm hodnot po načtení](9.1-vysledek.png)
- [Logcat](9.1-vlakna.txt) – ViewModel běžel na `main`, začátek i konec práce zdroje na `DefaultDispatcher-worker-3`.

## 9.2 – Periodická aktualizace historie

Po stisku **Naplánovat historii** worker pro Brno načetl sedm dnů. Stav v aplikaci se změnil na `RUNNING` a po dokončení zpět na `ENQUEUED`, protože úloha čeká na další periodu.

- [Task Details](9.2-inspector.png) – `HistorieWorker`, značka `meteo`, periodická úloha ve stavu `Enqueued`, podmínky aktivní sítě a dostatečně nabité baterie.
- [RUNNING](9.2-running.png) a [ENQUEUED](9.2-enqueued.png) v aplikaci.
- [Logcat a JobScheduler](9.2-worker.txt) – zahájení, úspěšný výsledek se sedmi dny a podmínky naplánované úlohy.
