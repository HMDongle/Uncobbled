<p align="center"><img src="src/main/resources/assets/uncobbled/icon.png" width="128" alt=""></p>
<h1 align="center">Uncobbled</h1>
<p align="center">Smooth, detailed Pokémon for Cobblemon.</p>
<p align="center"><b><a href="../../releases/latest">Download the latest version</a></b></p>

Uncobbled replaces Cobblemon's blocky Pokémon with smooth 3D models that move fluidly from one pose to the next and look right with shaders.

- **Every generation.** More than a thousand Pokémon, including regional forms, Mega Evolutions and Gigantamax.
- **Luminous and Exalted.** Both get their own glowing colours, made to match the Callisto server.
- **Callisto's own looks.** 282 costumes, colours and Mega Evolutions that only exist on the Callisto server, from Pride Bibarel to Mario Pikachu.
- **Alpha eyes.** Alpha Pokémon have glowing red eyes with small flames that stream back when they move.
- **Exalted effects.** Small, lifelike things drift around every Exalted Pokémon to suit its type, such as leaves, flames or snowflakes. All 94 legendary and mythical Pokémon have an effect of their own: flowers open around Xerneas, and a moon waxes and wanes above Lunala.
- **Switch any time.** Press **F10** to change between the new models and Cobblemon's own.
- **Menus too.** The PC, your party and plushies show the same models, and they appear instantly.
- **Made for shaders.** Pokémon get proper light and shadows with Iris shader packs.

## Installing

1. Install [Fabric](https://fabricmc.net/use/installer/) for Minecraft **1.21.1**.
2. Put these in your `mods` folder: [Cobblemon](https://modrinth.com/mod/cobblemon) 1.8.2 or 1.8.4, [Fabric API](https://modrinth.com/mod/fabric-api), [Fabric Language Kotlin](https://modrinth.com/mod/fabric-language-kotlin) and [Architectury API](https://modrinth.com/mod/architectury-api).
3. Download Uncobbled from the [latest release](../../releases/latest) and put it there as well.

The download is about 1.9 GB because it contains every model. It only changes what you see, so it works on any server without the server needing it. [Sodium](https://modrinth.com/mod/sodium) is recommended and makes it noticeably faster with shaders.

Remove *Generations Core*, *Generations Models Port* and *Callisto Models Fix* first. Uncobbled replaces them.

## Settings

The key for switching models is under *Options > Controls > Key Binds > Uncobbled*.

`config/uncobbled.json` appears after the first start:

| Setting | What it does |
| --- | --- |
| `newModels` | The new models. The key changes this as well |
| `alphaEyes` | The glowing, burning red eyes of Alpha Pokémon |
| `exaltedParticles` | The effects around Exalted Pokémon |
| `exaltedAmount` | How strong the effects are, for example `0.5` for half |

## Building it yourself

You need Java 21 and Python 3. Download `uncobbled-base.jar` from the release named in the `BASE` file into `build`, then:

```
python tools/libs.py libs
python tools/build.py --version 1.1.0 --base build/uncobbled-base.jar --libs libs
```

To publish an update, describe it in `CHANGELOG.md` and raise the number in `VERSION`. The rest happens by itself.

## Credits and licence

The models, animations and model renderer come from [Generations-Core](https://github.com/GenerationsMod/Generations-Core) by the Generations team, and `uncobbled-base.jar` contains them. The looks that only exist on Callisto were designed by the [Callisto](https://callistomc.com) team. Their smooth versions were made from those designs. Uncobbled is by HoldMyDongle and, like Generations-Core, is shared under the [GNU GPL v3](LICENSE).

Uncobbled is a free fan project. It is not made or endorsed by Nintendo, Game Freak, The Pokémon Company, Mojang, the Cobblemon team or the Callisto server. Pokémon and its characters belong to their owners.
