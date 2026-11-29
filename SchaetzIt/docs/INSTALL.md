# Installation

## APK auf dem Handy installieren

1. `deliverables/SchaetzIt-2.0.0-release.apk` auf das Gerät kopieren (USB, Cloud, Messenger).
2. Datei antippen. Android fragt beim ersten Mal, ob die App (z. B. „Dateien“) unbekannte Apps
   installieren darf → erlauben.
3. Installieren und öffnen. Mindestversion Android 8.0.

Per USB: `adb install -r deliverables/SchaetzIt-2.0.0-release.apk`

**Update von 1.0.0:** Die APK ist mit demselben Schlüssel signiert, ein Update über die alte
Version ist daher möglich. Ein laufendes Spiel aus 1.0.0 wird wegen des geänderten
Speicherformats verworfen (die App zeigt einen Hinweis); Einstellungen und Statistik werden
übernommen, sofern sie sich lesen lassen, sonst startet die App mit Standardwerten. Ein Update
mit echten 1.0.0-Daten wurde nicht getestet.

Prüfsumme kontrollieren: `sha256sum -c SchaetzIt-2.0.0-release.apk.sha256` (im Ordner `deliverables/`).

## Selbst bauen

1. JDK 17+ und Android SDK (Platform 35, Build-Tools) installieren.
2. `local.properties` mit `sdk.dir=/pfad/zum/sdk` anlegen.
3. Für eine signierte Release-APK: `keystore/release.jks` und `keystore/keystore.properties`
   (`storeFile`, `storePassword`, `keyAlias`, `keyPassword`) anlegen. Beides ist per
   `.gitignore` vom Repository ausgeschlossen. Ohne Keystore wird mit dem Debug-Schlüssel signiert.
4. `./gradlew :app:assembleRelease` → `app/build/outputs/apk/release/app-release.apk`.

## Online-Server

Siehe [SERVER_SETUP.md](SERVER_SETUP.md).
