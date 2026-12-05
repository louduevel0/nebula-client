# Nebula UI / UX

Die Oberfläche arbeitet direkt mit `ModuleManager` und den registrierten Settings.
Neue Module erscheinen automatisch in Kategorien und Suche. Es gibt keine zweite
Modul-Liste oder getrennte UI-Werte.

## Ablauf

```mermaid
flowchart LR
    A[Right Shift / Nebula im Menü / nebula ui] --> B[Module durchsuchen]
    B --> C[Kategorie / Suche / Nur aktive]
    C --> D[Modul auswählen]
    D --> E[Ein- oder ausschalten]
    D --> F[Einstellungen ändern]
    D --> G[Taste oder Maustaste belegen]
    F --> H{Wert gültig?}
    H -->|Ja| I[Übernehmen und speichern]
    H -->|Nein| J[Fehler zeigen, Eingabe behalten]
    J --> F
    E --> I
    G --> I
    I --> D
    D --> K[Esc zur Übersicht / Zurück zum Spiel]
```

## Ansichten und Zustände

| Zustand | Verhalten |
|---|---|
| Breites Fenster, niedrigerer Zoom | Kategorien, Liste und Inspektor nebeneinander |
| Hoher Zoom / schmales Fenster | Kategorien und Liste; Modul öffnet separaten Inspektor |
| Keine Treffer | Leere Liste mit Aktion „Filter zurücksetzen“ |
| Aktive Filter | Suche wirkt innerhalb der gewählten Kategorie bzw. aktiver Module |
| Zahlenentwurf | Erst mit Enter, OK oder gültiger Navigation übernehmen |
| Ungültige Zahl, NaN oder Infinity | Fehlermeldung; vorheriger Wert bleibt gültig; Navigation wartet auf Korrektur |
| Zahl außerhalb der Grenzen | Vorhandenes Setting begrenzt den Wert; kanonischer Wert wird angezeigt |
| Taste wird erfasst | Nächste Taste/Maustaste wird zugewiesen; Esc bricht ab; Entf/Backspace löst |
| Nebula-Tastenkonflikt | Konflikt nennen und weitere Eingabe erlauben |
| Standards | Bestätigungsdialog; Abbrechen verändert keine Settings |
| Speicherfehler | Sichtbare Meldung; beim Schließen bleibt das Menü offen, bis ein erneuter Schreibversuch gelingt |

## Lesbarkeit und Bewegung

Der zusätzliche UI-Zoom startet bei 175 %. Die Bedienung verwendet dieselbe
Koordinatentransformation wie die Darstellung, einschließlich Klick, Drag,
Textauswahl, Mausrad und vergrößerten Tooltips. Auf kleinen Fenstern begrenzt
die UI den Maßstab auf eine nutzbare Zeichenfläche von mindestens 320 × 240
Minecraft-GUI-Pixeln. Der tatsächliche Prozentwert steht im Kopfbereich.

Die Plus-/Minus-Tasten ändern den Maßstab, FX aktiviert bzw. deaktiviert
Hintergrundbewegung, Eintritt, Inhaltsübergänge, Hover- und Schalteranimationen.
Zeitbasierte Interpolation hält das Verhalten auch bei schwankender Bildrate
konsistent. Die Inhalte bleiben bei ausgeschalteten Animationen sofort sichtbar.

## Technische Einbindung

- `NebulaUi`: Fabric-Keybinding, Menü-Buttons und Tastatur-Einstieg in Titel-/Pausenmenü.
- `NebulaScreen`: Filter, responsive Anordnung, Editorentwürfe, Seitenwechsel, Speichern und Rücknavigation.
- `NebulaButton` / `NebulaTextField`: native fokussierbare Widgets mit eigenem Erscheinungsbild und skalierten Tooltips.
- `UiMotion`: zeitbasierte Interpolation, Farbverläufe und Berücksichtigung der FX-Einstellung.
- `ConfigManager`: bestehendes JSON, ergänzt um `uiScale`, `uiAnimations` und `modules.*.keyBind`.

Das Menü pausiert eine lokale Einzelspielerwelt wie ein normaler Minecraft-Screen.
In Mehrspielerwelten läuft der Server weiter. Modul-Keybinds werden in geöffneten
Screens/Chat konsumiert, ohne Module beim Tippen umzuschalten.

## Prüfen

```bash
./gradlew build
./gradlew runClient
```

1. Aus Hauptmenü, Pausenmenü, per Right Shift und per `/nebula ui` bzw. `.ui` öffnen.
2. Kategorien, Suche, leere Treffer, Filter-Reset, aktive Module und Mausrad prüfen.
3. Boolean, Enum und Zahl ändern. Dezimalkomma, Bereichsbegrenzung und ungültige
   Eingaben ausprobieren; anschließend Config und Neustart kontrollieren.
4. Tastatur und Maus binden, Konflikt provozieren, Esc abbrechen, Entf lösen.
5. Reset bestätigen/abbrechen; Aktivierung und Tastenbelegung müssen erhalten bleiben.
6. Zoom ändern, Fenster verkleinern, numerische Texteingabe und Mausauswahl prüfen.
7. FX ausschalten; Bewegungen müssen sofort stoppen und nach Neustart ausgeschaltet bleiben.
8. Mit Tab und Enter bedienen; Esc muss ohne Verlust gültiger Werte zurückführen.

Es werden keine neuen externen GUI-Bibliotheken oder Bilddateien benötigt.

## Verifizierter Stand (05.12.2026)

`./gradlew build` erfolgreich. Im gestarteten Fabric-Client wurden Suche und
leere Treffer, Kategorien, numerische und boolesche Settings, Moduswechsel,
Dezimalkomma, Bereichsbegrenzung, NaN-Abweisung, Tastatur-/Mausbelegung,
Konflikterkennung, Entbinden, Reset mit Bestätigung/Abbruch und Neustart geprüft.
Die gespeicherten Werte wurden zusätzlich direkt im JSON kontrolliert.

Vergrößerung und Klickflächen wurden bei 1500 × 920 sowie 640 × 480 Pixeln
geprüft. Zwei zeitversetzte Aufnahmen mit ausgeschaltetem FX waren pixelgleich;
mit eingeschaltetem FX unterschieden sich die Aufnahmen. Screenshots und ein
12-Sekunden-Clip wurden aus dem tatsächlich gestarteten Client aufgenommen.
Ein Live-Mehrspielertest der neuen Oberfläche wurde nicht durchgeführt.
