# Installation

## APK auf dem Handy installieren

1. `deliverables/SchaetzIt-3.0.0/SchaetzIt-3.0.0-release.apk` auf das Gerät kopieren (USB, Cloud, Messenger).
2. Datei antippen. Android fragt beim ersten Mal, ob die App (z. B. „Dateien“) unbekannte Apps
   installieren darf → erlauben.
3. Installieren und öffnen. Mindestversion Android 8.0.

Per USB: `adb install -r deliverables/SchaetzIt-3.0.0/SchaetzIt-3.0.0-release.apk`

**Update von 1.0.0 oder 2.0.0:** Die APK ist mit demselben Schlüssel signiert, ein Update über die alte
Version ist daher möglich. Ein laufendes Spiel aus einer älteren Version wird verworfen, weil die
Fragen-Datenbank neu aufgebaut wurde (die App zeigt einen Hinweis). Die Einstellung „Animationen
reduzieren“ aus 2.0.0 wird zur Stufe „Reduziert“. Einstellungen und Statistik werden
übernommen, sofern sie sich lesen lassen, sonst startet die App mit Standardwerten. Ein Update
mit echten 1.0.0-Daten wurde nicht getestet.

Prüfsumme kontrollieren: `sha256sum -c SchaetzIt-3.0.0-release.apk.sha256` (im Ordner `deliverables/SchaetzIt-3.0.0/`).

Online spielen geht nur, wenn App und Server dieselbe Protokollversion haben (3.0.0: Protokoll 3);
den Server also ebenfalls aktualisieren.

## Selbst bauen

1. JDK 17+ und Android SDK (Platform 35, Build-Tools) installieren.
2. `local.properties` mit `sdk.dir=/pfad/zum/sdk` anlegen.
3. Für eine signierte Release-APK: `keystore/release.jks` und `keystore/keystore.properties`
   (`storeFile`, `storePassword`, `keyAlias`, `keyPassword`) anlegen. Beides ist per
   `.gitignore` vom Repository ausgeschlossen. Ohne Keystore wird mit dem Debug-Schlüssel signiert.
4. `./gradlew :app:assembleRelease` → `app/build/outputs/apk/release/app-release.apk`.

## Online-Server

Siehe [SERVER_SETUP.md](SERVER_SETUP.md).
