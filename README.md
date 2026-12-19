# DiscourseBoard

A read-only Minecraft Java Edition noticeboard for the [headless Discourse branch](https://github.com/ducks/discourse-headless/tree/headless). It fetches up to ten public topics every 30 seconds in the background. Each book page shows a title, author, reply count, excerpt and optional link. No Minecraft account linking, Discourse key or client mod is needed.

## Test status

Experimental. Paper 1.21.11 build 133 loaded and enabled the plugin on Java 21. The live test fetched ten topics and built the book pages. We also checked the category filter and a browser link against Discourse. Opening the book from a sign or command still needs verification in a Minecraft client.

For an in-game demo with screenshots, see [the Luanti noticeboard](https://github.com/ducks/discourse-luanti).

## Install on an existing Paper server

Run `mvn package` with Java 21 and Maven, then copy `target/discourse-minecraft-20261219.jar` to your server's `plugins/` directory. Start Paper once to generate `plugins/DiscourseBoard/config.yml`. Replace the local demo addresses with your forum URLs and restart Paper. The Minecraft server needs access to the headless API. Players need access to the public URL only if you enable browser links.

## Local demo

Run these commands in the project directory.

```sh
nix-shell
make live
make run
```

The Nix shell provides Java 21 and Maven. The live check requires a populated public forum at http://127.0.0.1:3063 or the origin specified by FORUM. Run `make test` for offline checks after dependencies have been downloaded.

The first run downloads and verifies Paper 1.21.11 build 133, stages the plugin under server/plugins and generates server/eula.txt. Review the [Minecraft EULA](https://www.minecraft.net/eula). If you agree, set eula=true in that file and run `make run` again. The local server uses 127.0.0.1:25565 with online authentication.

Connect with Minecraft Java Edition 1.21.11. For an optional client launcher, run `nix-shell --arg withLauncher true --run prismlauncher` in another terminal. Sign in with an account that owns the game and create a vanilla 1.21.11 instance.

Type `/forum` or right-click a sign with `[Forum]` on its first line. In the server console, `forum` prints the cached notice count.

## Configuration

Edit server/plugins/DiscourseBoard/config.yml after enabling the plugin and restart Paper. Set forum to the server-side origin, public-url to a Discourse URL accessible from player browsers, and category to a numeric category ID or zero for all. An empty public-url disables links. The default localhost link only works on the demo machine.

The plugin uses the anonymous 2026-08-31 JSON:API topic summaries endpoint. Anyone with discourse.read permission can see its results. The default grants this to all players. Use a forum whose anonymous content is safe to share with all players. A failed refresh clears the board.
