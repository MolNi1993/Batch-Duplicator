<p align="center">
  <img src="docs/icon.png" width="112" alt="App-Symbol von Batch Duplicator">
</p>

<h1 align="center">Batch Duplicator</h1>

<p align="center">
  <b>Ordner und Dateien auf einmal in viele Zielordner kopieren – offline.</b><br>
  Mehrere Ziele · Ordner per Häkchen · Kopieren im Hintergrund · 11 Sprachen
</p>

<p align="center">
  <a href="LICENSE"><img alt="Lizenz: Apache-2.0" src="https://img.shields.io/badge/License-Apache--2.0-blue"></a>
  <img alt="Android 7.0+" src="https://img.shields.io/badge/Android-7.0%2B-3DDC84">
  <a href="../../releases/latest"><img alt="Version 4.0" src="https://img.shields.io/badge/Version-4.0-success"></a>
  <img alt="Keine Internet-Berechtigung" src="https://img.shields.io/badge/Internet-not%20required-lightgrey">
</p>

<p align="center">
  <a href="README.md">English</a> ·
  <a href="README.fr.md">Français</a> ·
  <b>Deutsch</b> ·
  <a href="README.ru.md">Русский</a> ·
  <a href="README.zh.md">中文</a> ·
  <a href="README.hi.md">हिन्दी</a>
</p>

---

Batch Duplicator kopiert ganze Ordner (mit allen Unterordnern) und einzelne Dateien **in einem Durchgang in beliebig viele Zielordner**. Die App nutzt das Storage Access Framework von Android und funktioniert daher mit internem Speicher, SD-Karten, USB-Sticks und Dokumentanbietern – ohne die weitreichende Berechtigung „alle Dateien“. Auf dem Handy heißt die App **Duplicator**.

**Download:** Die APK liegt auf der [Releases-Seite](../../releases/latest). Benötigt Android 7.0 oder neuer.

## Bildschirmfotos

<p align="center">
  <img src="docs/screenshots/de/1_language.png" width="250" alt="Erster Start: Sprache wählen">
  <img src="docs/screenshots/de/2_main.png" width="250" alt="Kopieren in zwei Ziele">
  <img src="docs/screenshots/de/3_settings.png" width="250" alt="Einstellungen: Sprache und Protokoll">
</p>

## Funktionen

- **Ordner per Häkchen statt einzeln auswählen** – einmal einen Basisordner freigeben, dann beliebig viele Ordner auf beliebigen Ebenen markieren („Öffnen“, „Eine Ebene höher“, „Alle hier“, „Keine“). Ein markierter Unterordner wird für sich kopiert, nicht der ganze Basisordner.
- **Viele Ziele in einem Durchgang** – alles wird in jedes Ziel kopiert. „Alle hier“ übernimmt alle Unterordner eines Ordners mit einem Tipp als Ziele.
- **Namenskonflikte:** überschreiben, überspringen oder umbenennen (beide behalten).
- **Fortschritt** mit Prozent, vergangener Zeit und geschätzter Restzeit – in der App und in der Benachrichtigung.
- **Arbeitet im Hintergrund weiter** als Vordergrund-Dienst. Beendet Android 15+ den Lauf an seiner 6-Stunden-Grenze, endet er sauber; mit „Überspringen“ neu starten, um fortzusetzen.
- **11 Sprachen:** Englisch, Deutsch, Mandarin-Chinesisch, Hindi, Spanisch, Französisch, Arabisch, Bengali, Portugiesisch, Russisch, Urdu (von rechts nach links unterstützt). Beim ersten Start gewählt, in den Einstellungen änderbar.
- **Debug-Protokoll (.txt):** in den ersten 24 Stunden nach der Installation aktiv, danach in der ersten Minute nach jedem Start. In den Einstellungen: sofort protokollieren, Minuten nach jedem Start einstellen (1–525600) oder dauerhaft protokollieren. Anzeigen, teilen, speichern oder löschen über das Menü – nichts wird verschickt.
- Knöpfe **Zurücksetzen** und **App beenden** immer unten sichtbar.
- Keine Internet-Berechtigung, keine Werbung, kein Tracking, keine Cloud-Sicherung der App-Daten.

## Bedienung

1. **Ordner auswählen** antippen und einen Basisordner freigeben; die zu kopierenden Ordner markieren (oder **Dateien hinzufügen**).
2. **Zielordner auswählen** antippen, Zugriff erlauben und ein oder mehrere Ziele markieren.
3. Optionen wählen (Unterordner, Namenskonflikte) und **Kopieren starten** antippen.

## Aus dem Quellcode bauen

Voraussetzungen: Android Studio oder JDK 17+ mit dem Android SDK (Plattform 35).

```bash
./gradlew assembleRelease        # Windows: gradlew.bat assembleRelease
./gradlew testReleaseUnitTest
```

Ohne weitere Einrichtung wird der Release-Build mit dem lokalen Debug-Schlüssel signiert. Für einen eigenen Schlüssel im Projektordner `signing.properties` anlegen (von git ignoriert) mit `storeFile`, `storePassword`, `keyAlias` und `keyPassword`.

Die Oberflächentexte werden aus `tools/strings_data.py` erzeugt (`python3 tools/gen_strings.py app/src/main/res`).

## Technische Details

Kotlin, Views + Material 3, minSdk 24 (Android 7.0), targetSdk 35. 20 automatische Tests (JUnit + Robolectric).

## Lizenz

Apache License 2.0 – siehe [LICENSE](LICENSE).
