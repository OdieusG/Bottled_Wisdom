# OdieCraft

A Minecraft mod for Paper, Fabric and NeoForge (Minecraft 1.21.1 to latest). On a server, players don't need to install anything. The Fabric and NeoForge builds can also be installed on the client for single-player worlds. It is a collection of gameplay features, added over time.

## Features

- XP storage is registered with a shared configuration, but gameplay behavior is not implemented yet.

## Configuration

Fabric and NeoForge create `config/odiecraft.toml`. Paper creates `plugins/OdieCraft/config.toml`.
Operators can change a value with `/odiecraft set <section.key> <value>` and reload the file with
`/odiecraft reload`. Changes apply immediately; invalid values are rejected without replacing the
current configuration.
