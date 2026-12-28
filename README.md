# Bottled Wisdom

A Minecraft mod for Paper, Fabric, NeoForge and Forge (Minecraft 1.21.1 to latest). On a server, players don't need to install anything. The Fabric, NeoForge and Forge builds can also be installed on the client for single-player worlds. It is a collection of gameplay features, added over time.

## Features

- **XP storage:** containers keep XP. Furnaces, smokers and blast furnaces hold their smelting XP; chests, barrels, hoppers, shulker boxes, dispensers and other containers (including chest minecarts and chest boats) soak up XP orbs nearby. Sneak right-click a container with a glass bottle to fill a drinkable Bottle o' Enchanting with the exact amount (drink it to get the XP back), or with an empty hand to see how much it holds. Breaking a container drops its XP, explosions drop part of it, hoppers pass XP along and dispensers with glass bottles fill them.
- Sneaking and looking at a container shows its stored XP above the hotbar.
- Two filled bottles combine into one in an anvil (1 level by default), as long as the total fits in one bottle.
- Operators can check or set a block's XP with `/bottledwisdom xp <x y z> [set <amount>]` or an entity's with `/bottledwisdom xp entity <target> [set <amount>]`.

## Configuration

Fabric, NeoForge and Forge create `config/bottledwisdom.toml`. Paper creates `plugins/BottledWisdom/config.toml`.
Operators can change a value with `/bottledwisdom set <section.key> <value>` and reload the file with
`/bottledwisdom reload`. Changes apply immediately; invalid values are rejected without replacing the
current configuration.

## Downloads

Every jar is attached to the [GitHub releases](https://github.com/OdieusG/Bottled_Wisdom/releases). Pick the one for your server type and Minecraft version; each jar's name says both. Each release also has a zip per server type (`bottledwisdom-paper-0.1.0.zip` and so on) and `bottledwisdom-all-0.1.0.zip` with every jar, each with a readme saying which jar fits which version.

| Jar | Server type | Minecraft |
|---|---|---|
| `bottledwisdom-paper-0.1.0+1.21.1-26.4.1.jar` | Paper | 1.21.1 to 26.4.1 |
| `bottledwisdom-fabric-0.1.0+1.21.1.jar` | Fabric | 1.21.1 |
| `bottledwisdom-fabric-0.1.0+1.21.2-1.21.4.jar` | Fabric | 1.21.2 to 1.21.4 |
| `bottledwisdom-fabric-0.1.0+1.21.5-1.21.8.jar` | Fabric | 1.21.5 to 1.21.8 |
| `bottledwisdom-fabric-0.1.0+1.21.9-1.21.10.jar` | Fabric | 1.21.9 to 1.21.10 |
| `bottledwisdom-fabric-0.1.0+1.21.11.jar` | Fabric | 1.21.11 |
| `bottledwisdom-fabric-0.1.0+26.1-26.1.2.jar` | Fabric | 26.1 to 26.1.2 |
| `bottledwisdom-fabric-0.1.0+26.2.jar` | Fabric | 26.2 |
| `bottledwisdom-fabric-0.1.0+26.3.jar` | Fabric | 26.3 |
| `bottledwisdom-fabric-0.1.0+26.4-26.4.1.jar` | Fabric | 26.4 to 26.4.1 |
| `bottledwisdom-neoforge-0.1.0+1.21.1.jar` | NeoForge | 1.21.1 |
| `bottledwisdom-neoforge-0.1.0+1.21.2-1.21.4.jar` | NeoForge | 1.21.2 to 1.21.4 |
| `bottledwisdom-neoforge-0.1.0+1.21.5-1.21.8.jar` | NeoForge | 1.21.5 to 1.21.8 |
| `bottledwisdom-neoforge-0.1.0+1.21.9-1.21.10.jar` | NeoForge | 1.21.9 to 1.21.10 |
| `bottledwisdom-neoforge-0.1.0+1.21.11.jar` | NeoForge | 1.21.11 |
| `bottledwisdom-neoforge-0.1.0+26.1-26.1.2.jar` | NeoForge | 26.1 to 26.1.2 |
| `bottledwisdom-neoforge-0.1.0+26.2.jar` | NeoForge | 26.2 |
| `bottledwisdom-neoforge-0.1.0+26.3.jar` | NeoForge | 26.3 |
| `bottledwisdom-neoforge-0.1.0+26.4-26.4.1.jar` | NeoForge | 26.4 to 26.4.1 |
| `bottledwisdom-forge-0.1.0+1.21.1.jar` | Forge | 1.21.1 |
| `bottledwisdom-forge-0.1.0+1.21.2-1.21.4.jar` | Forge | 1.21.2 to 1.21.4 |
| `bottledwisdom-forge-0.1.0+1.21.5.jar` | Forge | 1.21.5 |
| `bottledwisdom-forge-0.1.0+1.21.6-1.21.8.jar` | Forge | 1.21.6 to 1.21.8 |
| `bottledwisdom-forge-0.1.0+1.21.9-1.21.10.jar` | Forge | 1.21.9 to 1.21.10 |
| `bottledwisdom-forge-0.1.0+1.21.11.jar` | Forge | 1.21.11 |
| `bottledwisdom-forge-0.1.0+26.1-26.1.2.jar` | Forge | 26.1 to 26.1.2 |
| `bottledwisdom-forge-0.1.0+26.2.jar` | Forge | 26.2 |
| `bottledwisdom-forge-0.1.0+26.3.jar` | Forge | 26.3 |
| `bottledwisdom-forge-0.1.0+26.4-26.4.1.jar` | Forge | 26.4 to 26.4.1 |

- **Paper:** put the jar in the server's `plugins` folder.
- **Fabric:** put the jar in `mods`, together with Fabric API for the same Minecraft version. Needs Fabric Loader 0.20.1 or newer.
- **NeoForge:** put the jar in `mods`.
- **Forge:** put the jar in `mods`.

Players don't install anything. Minecraft 1.21.x servers run on Java 21; 26.x servers need Java 25.

## Building

`./gradlew release` builds every jar into `build/release`.

Publishing a release on GitHub runs the **Release jars** workflow, which builds every jar and attaches it to that release. It can also be run by hand from the Actions tab for an existing release tag.
