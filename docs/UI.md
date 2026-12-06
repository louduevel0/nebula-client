# Nebula ClickGUI / UX

Die Übersicht verwendet frei verschiebbare Kategorie-Fenster mit kurzen
Modulzeilen, angelehnt an das [Fensterprinzip der Wurst ClickGUI](https://wurst.wiki/clickgui).
Gestaltung und Implementierung stammen aus diesem Projekt; es werden keine
Wurst-Assets oder Wurst-Quelltexte übernommen.

## Ablauf

```mermaid
flowchart LR
    A[In einer Welt oder auf einem Server] --> B[Rechts-Shift / Rechts-Strg]
    B --> C[Kategorie-Fenster über dem Spiel]
    C --> D[Linksklick: Modul umschalten]
    C --> E[Rechtsklick oder Pfeil: Einstellungen]
    E --> F[Wert ändern / Taste belegen / Standards]
    F --> G[Automatisch speichern]
    G --> E
    E -->|Esc| C
    C -->|Esc oder Menütaste| A
```

Zusätzliche Einstiege: Nebula-Button im Haupt-/Pausenmenü sowie `/nebula ui`
und `.ui`. Die beiden Keybindings sind unabhängig in Minecraft konfigurierbar.
Tastenzustand und gepufferte Keybind-Ereignisse werden gemeinsam geprüft.
Eine Flankenerkennung verhindert sofortiges Wiederöffnen beim Schließen.
Die Eingabe funktioniert über denselben Client-Pfad in Einzelspieler und
Mehrspieler; sie sendet keine Server-Kommandos und benötigt keine Serverrechte.

## Übersicht

| Aktion | Ergebnis |
|---|---|
| Linksklick auf Modulzeile | Modul direkt ein-/ausschalten; aktive Zeilen farbig |
| Rechtsklick / `>` | Fokussierte Einstellungsansicht genau dieses Moduls |
| Titel ziehen | Kategorie verschieben und nach vorne holen |
| Rechtsklick auf Titel / − / + | Kategorie ein-/ausklappen |
| Mausrad über Kategorie | Nur dieses Fenster scrollen |
| Suche / Strg+F | Nach Namen, Beschreibung oder Kategorie filtern |
| Nur aktive | Inaktive Module in allen Fenstern ausblenden |
| Layout | Alle Fenster wieder im Raster anordnen und aufklappen |
| Esc / Menütaste | Zur vorherigen Ansicht bzw. direkt zurück ins Spiel |

Fensterpositionen und eingeklappte Kategorien werden im JSON gespeichert.
Bei kleinen Fenstern werden die Kategorien auf mehrere Zeilen verteilt und
bei Bedarf mit einem eigenen Scrollbereich versehen. Überlappende Fenster
werden nach ihrer Reihenfolge gezeichnet; das vorderste Fenster erhält den Klick.
Die Welt bleibt sichtbar und läuft weiter. Auch die Einstellungsansicht pausiert
keine Einzelspielerwelt. Chats, Inventare und andere Screens werden nicht durch
einen im Hintergrund abgefragten Shortcut verdrängt.

## Einstellungen

Booleans bleiben Schalter, Enum-/Moduswerte Auswahl-Buttons und Zahlen
Textfelder mit Enter/OK. Dezimalkommas sind erlaubt, Grenzwerte werden
begrenzt; ungültige Zahlen einschließlich NaN/Infinity bleiben zur Korrektur
stehen und blockieren Navigation. Die Rücksetzen-Abfrage betrifft nur Settings,
nicht Aktivierung oder Tastenbelegung.

Die Tasten-Erfassung unterstützt Tastatur und Maus. Esc bricht ab,
Entf/Backspace löst die Belegung. Konflikte mit beiden Menütasten sowie anderen
Nebula-Modulen werden angezeigt. Übernommene Werte werden sofort gespeichert;
bei einem Schreibfehler bleibt eine sichtbare Rückmeldung stehen.

Die Übersicht und die Einstellungsansicht starten bei 125 % zusätzlichem Zoom.
Plus/Minus ändern den gemeinsamen Maßstab. Die alte `uiScale`-Eigenschaft
bleibt für bestehende Configs lesbar; die neue Oberfläche nutzt
`clickGuiScale`. `uiWindows` speichert pro Kategorie `x`, `y` und `collapsed`.
FX schaltet dezente Hover-/Schalteranimationen um; dekorative bewegte Blöcke
stehen der Spielsicht nicht mehr im Weg. Tastaturfokus und skalierte Tooltips
bleiben verfügbar.

## Technische Einbindung

- `NebulaUi`: beide Öffnen-Tasten, Flankenerkennung, Menü-Einstiege und Commands.
- `NebulaClickScreen`: Kategorie-Fenster, Dragging, Z-Reihenfolge, Suche und Scrollbereiche.
- `NebulaScreen`: fokussierter Modul-Inspektor mit bestehenden validierten Editoren.
- `NebulaButton`, `NebulaTextField`, `NebulaTooltips`: native fokussierbare Widgets und skalierte Hilfetexte.
- `ConfigManager`, `UiWindowConfig`: abwärtskompatibles JSON für Module und Fensterzustand.

## Prüfungen

```bash
./gradlew build
./gradlew runClient
```

Im gestarteten Client mit einer lokalen Testwelt wurden Öffnen/Schließen per
Rechts-Shift und Rechts-Strg, `/nebula ui`, `.ui`, Verhalten bei offenem Chat,
Rechtsklick zum Inspektor, Rücknavigation, Verschieben und Ein-/Ausklappen
geprüft. Verschobene Positionen wurden zusätzlich direkt im JSON kontrolliert.
Der Build einschließlich Remap-Jar ist erfolgreich. Im abschließenden Build
wurden alle fünf Kategorien nebeneinander und drei FullBright-Settings
gleichzeitig dargestellt; Zahlenänderung, Modul-Toggle und wiederhergestellte
Fensterzustände wurden zusätzlich im JSON geprüft. Die Screenshots stammen
aus der laufenden Testwelt.

Ein zusätzlicher zweiter Entwicklungsclient hat die lokale LAN-Welt erreicht,
konnte sich jedoch wegen „Ungültige Sitzung“ nicht anmelden. Der authentifizierte
Mehrspieler-Test bleibt daher unbestätigt; es wurden keine Login-Daten angefragt
oder Authentifizierungsregeln verändert.
