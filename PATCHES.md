# Änderungen gegenüber Upstream

Dieser Fork (`ShortByte/Ledger`) basiert auf [QuiltServerTools/Ledger](https://github.com/QuiltServerTools/Ledger).
Stand: 2027-01-02, Basis ist upstream `1.3.25` (`dd947aa`). Der 26.4-Port von upstream `1.3.26` (`2731c48`) ist nicht gemergt, weil der Fork einen eigenen hat. Nur der Eimer-Fix daraus wurde übernommen.

## Übersicht

| Typ     | Änderung                                              | Commit    |
|---------|-------------------------------------------------------|-----------|
| Fix     | Rüstungsständer-Ausrüstung wird beim Abbauen geloggt  | `1bcaf2b` |
| Fix     | Item-Drops beim Spielertod werden geloggt             | `0544eec` |
| Feature | Rollback-Button `[R]` in Such- und Inspect-Ergebnissen | `2589e43` |
| Feature | `[R]` nur sichtbar mit Rollback-Permission            | `959ce8c` |
| Feature | Neue Aktion `item-despawn`                            | `0e2053e` |
| Feature | Extra-Permission für Rollback von `item-despawn`      | `edbd457` |
| Fix     | Despawn-Permission auch beim Einzel-Rollback prüfen   | `784223b` |
| Feature | Neue Aktion `item-break`                              | `b55b929` |
| Fix     | `[R]` bei Despawns nur mit Despawn-Permission         | `c9bf2ea` |
| Feature | Neue Aktion `item-rename` (Amboss), inzwischen `item-change` | `027cba5` |
| Fix     | Stone aus Lava, die in Wasser fließt, wird geloggt     | `35330d2` |
| Fix     | Hebel/Knopf nicht mehr dem falschen Spieler zugeordnet | `a7cf6c9` |
| Feature | Von Windkugeln umgeschaltete Blöcke werden geloggt    | `4f36449` |
| Feature | Neue Aktionen `entity-leash` / `entity-unleash` (Leinen an Zäunen) | `1c6663c` |
| Feature | Neue Aktionen `player-hit` / `totem-pop` (PvP)       | `86102f4` |
| Feature | Neue Aktion `item-destroy` (Feuer, Lava, Kaktus, …)  | `8dff630` |
| Fix     | Von Wasser/Lava weggespülte Blöcke werden geloggt     | `4833e11` |
| Feature | `item-rename` → `item-change` (Amboss, Zaubertisch, Schmiedetisch, Schleifstein, Webstuhl) | `8758ee1` |
| Feature | `entity-leash` / `entity-unleash` auch für Leinen an Entities (z. B. Happy Ghast) | `0f69767` |
| Feature | Ins Void gefallene Items als `item-destroy` | `f804376` |
| Fix     | Tab-Vorschläge hinter `source:` funktionieren wieder (26.4) | `c04e840` |
| Fix     | Eimer im Dispenser loggt nur, was sich wirklich geändert hat | `22d4c96` |
| Fix     | Absturz beim Schließen eines Containers nach Komponenten-Änderung | `ae8e73a` |
| Fix     | Aktionen von Spielern, die noch nicht in der Datenbank stehen | `1526334` |

## Bugfixes

### Rüstungsständer verliert beim Rollback seine Ausrüstung

`ArmorStand#brokenByAnything` wirft die Ausrüstung ab und leert alle Slots, **bevor** `kill` aufgerufen wird.
Ledger hat erst beim `kill` geloggt und deshalb einen leeren Rüstungsständer gespeichert. Ein Rollback brachte dann nur einen leeren Ständer zurück.

- Das Loggen passiert jetzt am Anfang von `brokenByAnything`, solange die Ausrüstung noch dran ist.
- Ein Flag verhindert, dass der folgende `kill`-Aufruf denselben Ständer noch einmal loggt.
- Wird der Ständer ohne Abbauen getötet (Creative, Schaden, der Unverwundbarkeit umgeht), loggen ihn weiter die bisherigen Hooks.

Dateien: `mixin/entities/ArmorStandMixin.java`

### Item-Drops beim Tod wurden nicht geloggt

`Inventory#dropAll` und `EntityEquipment#dropAll` erzeugen die Drops direkt über `Level#addFreshEntity` statt über `Player#drop`.
Deshalb hat sie der bestehende Drop-Hook nie gesehen. Beide Methoden werden jetzt abgefangen, und die Items werden als normales `item-drop` geloggt (inklusive Rüstung und Offhand).

Dateien: `mixin/InventoryMixin.java`, `mixin/EntityEquipmentMixin.java`, `ledger.mixins.json`

### Stone aus Lava, die in Wasser fließt, wurde nicht geloggt

Fließt Wasser an Lava heran, entsteht Cobblestone oder Obsidian. Das läuft über `LiquidBlock#shouldSpreadLiquid` und wurde schon geloggt.
Fließt dagegen Lava von oben in Wasser, entsteht Stone über `LavaFluid#spreadTo`, und das wurde nicht geloggt.
Jetzt erscheint es genauso wie Cobblestone als Block-Platzierung mit der Quelle `@fluid`.

Dateien: `mixin/blocks/LavaFluidMixin.java`, `ledger.mixins.json`

### Von Wasser/Lava weggespülte Blöcke wurden nicht geloggt

Fließt Wasser oder Lava in einen Block, den es ersetzen kann (Redstone, Fackeln, Schienen, Blumen, …), zerstört es ihn über `FlowingFluid#spreadTo`.
Das wurde bisher nicht geloggt. Jetzt erscheint es als Block-Abbau mit der Quelle `@fluid` und lässt sich zurückrollen.
Fluid-Blöcke, die nur durch einen höheren Pegel ersetzt werden, werden übersprungen. Der alte, nie registrierte Stub in `FlowingFluidMixin` wurde ersetzt.

Dateien: `mixin/blocks/FlowingFluidMixin.java`, `ledger.mixins.json`

### Hebel und Knöpfe wurden dem falschen Spieler zugeordnet

Die Mixins für Hebel und Knöpfe merken sich beim Benutzen den Spieler, haben ihn aber nie zurückgesetzt.
Da sich alle Hebel (bzw. alle Knöpfe) eine Block-Instanz teilen, wurde jedes spätere Umlegen ohne Spieler (z. B. durch eine Windkugel)
dem Spieler zugeschrieben, der zuletzt irgendeinen Hebel oder Knopf benutzt hatte. Der Spieler wird jetzt nach dem Benutzen zurückgesetzt.

Dateien: `mixin/blocks/LeverBlockMixin.java`, `mixin/blocks/ButtonBlockMixin.java`

### Keine Tab-Vorschläge hinter `source:`

Seit 26.4 bekommen Befehlsvorschläge einen `SuggestionContext` statt eines `CommandSourceStack`. `SourceParameter` hat für die Online-Spieler
noch auf den alten Typ zugegriffen, was mit einer `ClassCastException` fehlschlug. Alle Suchparameter nutzen jetzt den neuen Typ, der unsichere Cast ist weg.

Dateien: `SearchParamArgument.kt`, `commands/parameters/*Parameter.kt`

### Eimer im Dispenser loggte falsche Änderungen

Leerte ein Dispenser einen wassergefüllten Block (z. B. eine Treppe), wurde der ganze Block als abgebaut geloggt. Auch fehlgeschlagene Versuche
(z. B. an fließendem Wasser) wurden geloggt. Jetzt wird der Block vor und nach dem Aufnehmen verglichen: Die Treppe erscheint als `block-change`,
Fehlversuche gar nicht. Übernommen aus upstream `2731c48` (#407).

Dateien: `mixin/BucketDispenserBehaviorMixin.java`

### Absturz beim Schließen eines Containers

Verändert ein Mod eine Item-Komponente direkt im Objekt, ändert sich der Hash des Schlüssels in `changedStacks`. Beim Schließen wurde der Eintrag
dann nicht mehr gefunden und der Server stürzte ab. Jetzt wird direkt über die Einträge iteriert. Portiert aus upstream-PR #408.

Dateien: `mixin/AbstractContainerMenuMixin.java`

### Aktionen von Spielern, die noch nicht in der Datenbank stehen

Fehlte der Spieler beim Schreiben einer Aktion noch in der Datenbank (z. B. beim Leeren der Warteschlange während des Herunterfahrens), sollte er
nur mit seiner UUID angelegt werden. Das schlug fehl, weil `player_name` Pflicht ist. Jetzt wird er mit Namen angelegt. Ohne Namen heißt er
`unknown_` plus die ersten 8 Zeichen der UUID, zu lange Namen werden auf 16 Zeichen gekürzt. Basiert auf upstream-PR #390.

Dateien: `DatabaseManager.kt`, `Tables.kt`

## Features

### Rollback-Button pro Eintrag

Jede Ergebniszeile aus `/ledger search` und dem Inspect-Modus bekommt ein anklickbares `[R]`, das genau diese eine Aktion zurückrollt.

- Der Button erscheint nur bei Einträgen aus der Datenbank, die noch nicht zurückgerollt sind.
- Nur wer `ledger.commands.rollback` hat, sieht den Button (`959ce8c`).
- Der Klick wird serverseitig als Custom-Click-Event verarbeitet (`ServerCommonPacketListenerImplMixin`).
- Da die Aktions-ID vom Client kommt, wird `ledger.commands.rollback` beim Klick erneut geprüft.
- Ein zweiter Klick auf eine schon zurückgerollte Zeile gibt die Meldung „That entry was already rolled back or no longer exists“ aus.

Dateien: `AbstractActionType.kt`, `RollbackCommand.kt` (`rollbackSingle`), `DatabaseManager.kt` (`selectRollbackById`), `MessageUtils.kt`, `ServerCommonPacketListenerImplMixin.java`

### Neue Aktion `item-despawn`

Items, die ihre Lebensdauer erreichen und despawnen, werden als `item-despawn` mit der Quelle `@despawn` geloggt.

- **Rollback:** Das Item wird mit zurückgesetztem Alter neu gespawnt, damit es nicht im nächsten Tick wieder verschwindet.
- **Restore:** Das Item wird wieder entfernt.

Dateien: `ItemDespawnActionType.kt`, `ItemDespawnCallback.kt`, `mixin/entities/ItemEntityMixin.java`, `ItemPickUpActionType.kt` (`getRespawnTag`), `Sources.kt`, `ActionRegistry.kt`, `ActionFactory.kt`

### Permission für Despawn-Rollbacks

Rollbacks von `item-despawn` brauchen zusätzlich die Permission **`ledger.commands.rollback.item-despawn`** (Standard: Permission-Level 4).

Ohne diese Permission gilt:
- Despawns sind bei `/ledger rollback` und `/ledger preview` automatisch ausgeschlossen.
- Wer ausdrücklich nach `action:item-despawn` sucht, bekommt eine Fehlermeldung.
- Bei Despawn-Einträgen fehlt der `[R]`-Button (`c9bf2ea`). Ein Klick darauf würde ohnehin abgelehnt (Fix `784223b`).

Dateien: `ItemDespawnActionType.kt` (`canRollback`, `restrictRollback`), `RollbackCommand.kt`, `PreviewCommand.kt`, `docs/commands/rollback.md`

### Neue Aktion `item-destroy`

Items, die durch Schaden zerstört werden (Feuer, Lava, Kaktus, Explosionen, Blitz …), werden als `item-destroy` geloggt.
Bisher wurde das gar nicht geloggt, nur das Despawnen.

- **Quelle:** Der Schadenstyp (z. B. `@lava`, `@inFire`, `@onFire`, `@cactus`, `@explosion`) oder der Verursacher – ein Spieler (z. B. selbst gezündetes TNT) bzw. der Entity-Typ (z. B. `@creeper`). Gleiche Logik wie bei `entity-killed`.
- **Container-Items** (Shulker-Kisten, Bündel) werden ohne Inhalt geloggt, weil der Inhalt beim Zerstören als eigene Items herausfällt.
- **Rollback:** Das Item wird mit voller Haltbarkeit (Health 5) und ohne Brand neu gespawnt. Liegt dort noch Lava oder Feuer, wird es erneut zerstört (und erneut geloggt) – dann zuerst die Lava/das Feuer zurücksetzen.
- **Restore:** Das Item wird wieder entfernt.
- **Void** (`f804376`): Items, die ins Void fallen, werden ebenfalls als `item-destroy` geloggt, mit der Quelle `@outOfWorld`.
  Beim Rollback wird das Item nicht an derselben Stelle gespawnt (es würde sofort wieder fallen), sondern auf dem höchsten Block derselben x/z-Spalte.
  Gibt es in der Spalte keinen Block (z. B. neben der End-Insel), schlägt der Rollback für diesen Eintrag fehl.

Dateien: `ItemDestroyActionType.kt`, `ItemDestroyCallback.kt`, `mixin/entities/ItemEntityMixin.java` (`onBelowWorld`), `EntityCallbackListener.kt`, `ActionRegistry.kt`, `ActionFactory.kt`

### Neue Aktion `item-break`

Wenn bei einem Spieler ein Werkzeug, eine Waffe oder getragene Rüstung kaputtgeht (Haltbarkeit aufgebraucht), wird das als `item-break` geloggt. Mobs werden nicht erfasst.

- **Rollback:** Das Item wird mit 1 Haltbarkeit an der Stelle gedroppt, an der es kaputtging.
- **Restore:** Das Item wird wieder entfernt.

Dateien: `ItemBreakActionType.kt`, `ItemBreakCallback.kt`, `mixin/ItemStackMixin.java`, `PlayerEventListener.kt`, `ActionRegistry.kt`, `ActionFactory.kt`

### Neue Aktion `item-change` (ersetzt `item-rename`)

Verändert ein Spieler ein Item an einem Arbeitsblock und nimmt das Ergebnis heraus, wird das als `item-change` geloggt, an der Position des Blocks:

- **Amboss:** Umbenennen, Reparieren, Verzaubern mit Büchern, Kombinieren
- **Zaubertisch:** Verzaubern (auch Buch → verzaubertes Buch)
- **Schmiedetisch:** Netherite-Upgrade, Rüstungsbesätze
- **Schleifstein:** Entzaubern, Reparieren
- **Webstuhl:** Bannermuster

In der Ausgabe steht, was sich geändert hat, z. B.
`@Spieler changed 1 Netherite Sword (Diamond Sword → Netherite Sword, "Diamond Sword" → "Excalibur", +Sharpness V, -Mending, repaired 120)`.
Erkannt werden Item-Typ, Name, Verzauberungen (auch gespeicherte in Büchern), Reparatur, Besatz und Bannermuster. Beim Hovern sieht man das neue Item.

- Geloggt wird nur, wenn sich das Item tatsächlich verändert hat.
- Die Aktion ist nur ein Protokolleintrag: Rollback und Restore sind nicht möglich, weil das Item inzwischen überall sein kann. Es gibt daher auch keinen `[R]`-Button.
  Bei einem Flächen-Rollback erscheint sie wie `entity-mount` als „Failed to rollback item-change“.
- **Migration:** Beim Serverstart wird die Action-ID `item-rename` in der Datenbank zu `item-change` umbenannt. Alte Einträge bleiben so sichtbar und erscheinen bei `action:item-change`.
- Die Klassen heißen `ItemModify*`, weil `ItemChangeActionType` upstream schon die Basisklasse von `item-insert`/`item-remove` ist.

Dateien: `ItemModifyActionType.kt`, `ItemModifyCallback.kt`, `mixin/AnvilMenuMixin.java`, `mixin/EnchantmentMenuMixin.java`, `mixin/SmithingMenuMixin.java`, `mixin/GrindstoneResultSlotMixin.java`, `mixin/LoomResultSlotMixin.java`, `PlayerEventListener.kt`, `ActionRegistry.kt`, `ActionFactory.kt`, `DatabaseManager.kt`, Sprachdateien

### Von Windkugeln umgeschaltete Blöcke

Windkugeln öffnen und schließen Türen, Falltüren und Zauntore, legen Hebel um, drücken Knöpfe und pusten Kerzen aus.
Bisher wurde das gar nicht, ohne Spieler oder (Hebel/Knopf) mit dem falschen Spieler geloggt.

- Jeder Explosionstreffer, der einen Block im selben Typ, aber anderem Zustand zurücklässt, wird als `block-change` geloggt.
- Quelle ist der Entity-Typ der Windkugel (`@wind_charge`, bei Breezes `@breeze_wind_charge`), Spieler ist der Werfer.
- Zerstörte Blöcke (TNT, Creeper) bleiben wie bisher `block-break`.
- Die Falltür- und Kerzen-Hooks überspringen diese Treffer, damit nichts doppelt geloggt wird.
- Rollback setzt den Block auf den vorherigen Zustand zurück.

Dateien: `mixin/ServerExplosionMixin.java`, `utility/ExplosionHitTracker.kt`, `mixin/blocks/TrapDoorBlockMixin.java`, `mixin/blocks/CandleBlockMixin.java`

### Neue Aktionen `entity-leash` und `entity-unleash`

Wird ein Tier mit einer Leine an einen Zaun gebunden, wird das als `entity-leash` geloggt, beim Abnehmen als `entity-unleash`.
Die Position ist die des Zauns, z. B. `@Spieler tied up Cow at x y z` bzw. `@Spieler untied Cow at x y z`.

Erfasst werden:
- Leine in der Hand auf den Zaun anwenden (alle geführten Tiere werden angebunden)
- Auf den Knoten klicken (angebundene Tiere an die Hand nehmen bzw. geführte Tiere anbinden)
- Mit einer Leine auf ein angebundenes Tier klicken (vom Zaun an die Hand nehmen)
- Leinen mit der Schere durchschneiden
- Knoten kaputthauen: Spieler ist der, der ihn zerstört. Fällt der Zaun weg, steht die Quelle `@broke` ohne Spieler da.

**Leinen an Entities** (`0f69767`): Seit 1.21.6 kann man Tiere auch an andere Entities binden, z. B. an einen Happy Ghast.
Das wird jetzt genauso geloggt, nur mit der Position des Halters statt des Zauns. In der Ausgabe steht der Halter dabei,
z. B. `@Spieler tied up Cow to Happy Ghast at x y z` bzw. `untied Cow from Happy Ghast`. Erfasst werden dieselben Fälle wie beim Zaun:
Anbinden (alle geführten Tiere), vom Halter an die Hand nehmen und Leinen mit der Schere durchschneiden.
Führt nur ein Spieler das Tier an der Hand, wird weiterhin nichts geloggt. Ältere Einträge haben keinen Halter gespeichert und zeigen ihn deshalb nicht an.

Nicht erfasst: Leinen, die reißen, weil das Tier zu weit vom Zaun oder Halter weggezogen wird oder der Halter stirbt.
Wie `entity-mount` sind beide Aktionen nur Protokolleinträge, ohne Rollback und ohne `[R]`-Button.

Dateien: `LeashActionType.kt`, `EntityLeashActionType.kt`, `EntityUnleashActionType.kt`, `EntityLeashCallback.kt`, `utility/LeashTracker.kt`, `mixin/LeadItemMixin.java`,
`mixin/entities/EntityLeashMixin.java`, `mixin/entities/LeashFenceKnotEntityMixin.java`, `ActionFactory.kt`, `ActionRegistry.kt`, `PlayerEventListener.kt`

### Neue Aktionen `player-hit` und `totem-pop`

**`player-hit`:** Jeder Treffer eines Spielers auf einen anderen Spieler, direkt oder per Projektil (Pfeil, Trident …).
Treffer von Mobs oder auf Mobs werden nicht geloggt.
Beispiel: `@Angreifer hit Opfer at x y z`. Beim Hovern über den Namen des Opfers erscheinen:
- die UUID des Opfers
- der tatsächlich verlorene Schaden (Leben + Absorption, nach Rüstung und Verzauberungen)
- die Waffe
- ggf. das Projektil

**`totem-pop`:** Ein Totem der Unsterblichkeit rettet einen Spieler.
Beispiel: `@Angreifer popped the totem of Opfer at x y z`.
Die Quelle ist der angreifende Spieler, sonst der Mob-Typ (`@zombie`) oder die Schadensart (`@fall`, `@lava` …).

Beide Aktionen sind nur Protokolleinträge, ohne Rollback und ohne `[R]`-Button.
Das Opfer wird nur mit Name und UUID gespeichert, nicht mit seinen kompletten Spielerdaten (Inventar usw.).
Deshalb lässt es sich nicht über `object:` filtern. Suche stattdessen mit `action:player-hit` plus `source:<Angreifer>` oder `range:`.

Dateien: `PlayerTargetActionType.kt`, `PlayerHitActionType.kt`, `TotemPopActionType.kt`, `PlayerHitCallback.kt`, `TotemPopCallback.kt`,
`mixin/entities/LivingEntityMixin.java`, `ActionFactory.kt`, `ActionRegistry.kt`, `PlayerEventListener.kt`

## Minecraft 26.4

Version `1.3.26` läuft auf Minecraft 26.4 (`~26.4`, also auch 26.4.x). 26.3 wird von dieser Version nicht mehr unterstützt.

- **Abhängigkeiten:** Fabric API `0.169.3+26.4`, Fabric Loader `>=0.20.1`, Loom `1.20`, Gradle `9.9.4`, fabric-permissions-api `0.7.2`.
- **Befehle:** `SharedSuggestionProvider` gibt es nicht mehr. Die Vorschläge laufen jetzt über `SuggestionContext`, auch die Spielernamen kommen von dort.
  `DimensionArgument` liefert einen `ResourceKey<Level>` statt eines `Identifier`.
- **Befehls-Permissions:** Brigadier nimmt in `requires` nur noch Vanillas `PermissionProviderCheck` oder Fabrics `PermissionPredicates` an.
  `Permissions.require` aus fabric-permissions-api wird beim Registrieren abgelehnt und der Server startet nicht. Neuer Helper `requirePermission` (`commands/CommandPermissions.kt`)
  verpackt die bisherige Prüfung in `PermissionPredicates.custom`. Die Permission-Namen bleiben gleich, LuckPerms greift weiter über fabric-permissions-api.
- **Befehls-Argumente:** Registrierte Argumente müssen Vanilla-Typen sein (`StringArgument`, `IntegerArgument` statt Brigadiers `StringArgumentType`/`IntegerArgumentType`).
  Eigene Vorschläge laufen über `SuggestionProviders.serverOnly`.
- **Eimer im Dispenser:** Dispenser-Verhalten ist jetzt datengetrieben. Der Mixin hängt an `FillBucketDispenseBehavior` statt an der anonymen Klasse `DispenseItemBehavior$4`.
- **Rüstungsständer:** `kill` nimmt jetzt eine `DamageSource` statt einer `Entity`. Die Injection-Ziele wurden angepasst.
- **Schafe färben:** Passiert jetzt in `Sheep#mobInteract` statt in `DyeItem#interactLivingEntity`. `DyeItemMixin` ist weg, die Hooks stecken in `SheepMixin`.
- **Lesepult und Kupfergolem:** `Level#playSound` hat keine Lautstärke/Tonhöhe mehr. Die Injection-Ziele wurden angepasst.
- **server-translations-api:** Für 26.4 gibt es noch kein Release. Gebündelt ist weiter `3.2.0+26.3`, auf dem Testserver ohne Fehler.
- **Getestet** auf einem 26.4-Dev-Server: Start ohne Fehler/Warnungen, `ledger status`, `search` und `rollback` funktionieren, Block-, Fill- und Fluid-Logging greifen.

Dateien: `libs.versions.toml`, `gradle.properties`, `gradle-wrapper.properties`, `fabric.mod.json`, `commands/parameters/*Parameter.kt`, `commands/CommandPermissions.kt`, `commands/subcommands/*Command.kt`, `SearchParamArgument.kt`, `LedgerCommand.kt`,
`EntityChangeActionType.kt`, `mixin/BucketDispenserBehaviorMixin.java`, `mixin/entities/ArmorStandMixin.java`,
`mixin/entities/SheepMixin.java`, `mixin/entities/CopperGolemMixin.java`, `mixin/blocks/lectern/LecternBlockMixin.java`, `ledger.mixins.json`

## Sonstiges

- **Sprachdateien:** Neue Texte in `en_us.json` und `de_de.json` (Button, Fehlermeldungen, Aktionsnamen „despawned“, „wore out“, „renamed“, „tied up“, „untied“, „hit“ und „popped the totem of“ sowie Hover-Texte für Schaden/Waffe/Projektil).
- **Doku:** `docs/actions.md` listet jetzt `item-pick-up`, `item-drop`, `item-despawn`, `item-break`, `item-change`, `entity-leash`, `entity-unleash`, `player-hit` und `totem-pop`.
- **Formatierung:** `PageCommand.kt` und `MessageUtils.kt` haben nachgestellte Kommas durch detekt-Autocorrect. Das ist keine funktionale Änderung.

## Neue Permissions

| Permission                              | Standard | Wofür                                    |
|-----------------------------------------|----------|------------------------------------------|
| `ledger.commands.rollback.item-despawn` | Level 4  | Rollback von despawnten Items            |

Der `[R]`-Button nutzt die vorhandene Permission `ledger.commands.rollback`. Ohne sie wird er gar nicht angezeigt.
