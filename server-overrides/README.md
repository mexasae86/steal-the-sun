# Server overrides

Files here are copied over the server's files on deploy, after the pack is installed. Use it for values that differ between clients and the dedicated server, for example `server.properties` or a server-only config value.

Mirror the server's folder layout: `server-overrides/config/<file>` replaces `config/<file>` on the server.

Never put secrets (RCON passwords, tokens) here. The repo is public.
