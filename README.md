# Crystal Limit (Fabric, Minecraft 26.3)

Auf jedem Obsidian-Block koennen insgesamt nur **2 End-Kristalle** platziert werden
(auch nachdem sie zerstoert wurden). Danach erscheint in der Actionbar eine Meldung und
der Kristall wird nicht gesetzt. Wird der Obsidian abgebaut/zerstoert und neu gesetzt,
zaehlt er wieder als neuer Block mit 2 Kristallen. Bedrock ist nicht betroffen.

Der Zaehlerstand liegt im Weltordner in `crystal_limit.json`.

## Bauen

Voraussetzungen: JDK 25, Gradle 9.6.0 (oder der Wrapper aus dem Fabric-Example-Mod).

    gradle wrapper --gradle-version 9.6.0   # einmalig, falls kein Wrapper vorhanden
    ./gradlew build

Die fertige Mod liegt danach in `build/libs/crystal-limit-1.0.0.jar`.
Installation: JAR in den `mods`-Ordner, dazu Fabric Loader 0.19.5+ und Fabric API 0.162.0+26.3.
Bei Multiplayer reicht die Mod auf dem Server (Clients brauchen sie nicht zwingend).

## Anpassen

Limit: `CrystalLimitData.LIMIT` in `src/main/java/de/crystallimit/CrystalLimitData.java`.
