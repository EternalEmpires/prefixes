# Prefixes

Prefixes displays each player's role prefix — donor rank, staff rank, whatever [permissions](https://github.com/eternalempires/permissions) roles a server defines — above their head and in the tab list on [Eternal Empires](https://eternalempires.net).

## What it does

Prefixes reads a player's role from Permissions and renders it as a nametag above their head, keeping it in sync as things change: `PlayerRespawnListener` and `PlayerTeleportListener` re-apply the nametag when a player's world or position changes, `PlayerGameModeChangeListener` and `PlayerDeathListener` handle the edge cases where a nametag needs to be hidden or refreshed (e.g. spectator mode), and `PlayerListListener` formats the same prefix into the tab list using a configurable format string.

There's no separate data model here — Prefixes is a thin rendering layer on top of the role data [permissions](https://github.com/eternalempires/permissions) already tracks, which is why it depends on Permissions rather than having its own API module.

## Modules

This is a single-module plugin — there's no `api` or `common` module, since Prefixes doesn't expose anything for other plugins to depend on. Everything lives in `paper`.

## Requirements

Java 21, Paper 1.20 or newer, and [permissions](https://github.com/eternalempires/permissions) installed and loaded before Prefixes.

## Building

```bash
./gradlew build
```

To get a plugin jar, build the `paper` module's shadow jar:

```bash
./gradlew paper:shadowJar
```

The resulting jar is written to `paper/build/libs/`.

## Configuration

On first run, `formats.yml` is generated under `plugins/prefixes/`:

```yaml
formats:
  player-list: "{prefix} {player}"
```

`{prefix}` and `{player}` are substituted with the player's role prefix and name respectively.

## License

See [LICENSE](LICENSE).

## Contributing

See [CONTRIBUTING.md](CONTRIBUTING.md).
