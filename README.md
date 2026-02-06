# DontSpawn

<div align="center">

![Minecraft Version](https://img.shields.io/badge/minecraft-1.21.1-green.svg)
![Platform](https://img.shields.io/badge/platform-Paper-blue.svg)
![License](https://img.shields.io/badge/license-MIT-orange.svg)
[![Issues](https://img.shields.io/github/issues/zHolyWhite/DontSpawn)](https://github.com/zHolyWhite/DontSpawn/issues)
[![Modrinth](https://img.shields.io/badge/modrinth-download-1bd96a.svg)](https://modrinth.com/plugin/dontspawn)

**Advanced spawn control plugin for Paper servers**

[Features](#features) • [Installation](#installation) • [Commands](#commands) • [Configuration](#configuration) • [Permissions](#permissions) • [Building](#building-from-source)

</div>

---

## Overview

DontSpawn is a lightweight Paper plugin designed for granular control over entity spawning behavior. The plugin enables administrators to create rules that block spawns globally or based on specific contexts including world, biome, region, or spawn reason. Features include a visual region editor with particle borders and persistent JSON-based storage.

### Key Benefits

- **Performance-optimized**: Priority-based rule checking system (region → biome → world → global)
- **Visual region tools**: Interactive wand-based selection with customizable particle borders
- **Persistent storage**: Automatic JSON serialization with concurrent-safe data structures
- **Flexible rule scoping**: From server-wide bans to region-specific restrictions
- **Spawn reason filtering**: Independent control over spawner, natural, breeding, and other spawn types

---

## Features

### Spawn Control System
- Multiple rule scopes: Global, World, Biome, Region, Spawn Reason
- Priority-based evaluation: Most specific rule takes precedence
- Entity type validation with tab-completion support
- Real-time rule updates without server restart
- Automatic persistence to JSON storage

### Region Management
- Visual wand-based region selection (left-click/right-click)
- Customizable particle border rendering (93+ particle types)
- Per-player visualization (borders only visible to viewing player)
- Complete CRUD operations: create, read, update, delete, teleport
- Automatic coordinate normalization and validation

### Technical Implementation
- JSON-based storage: `regions.json` and `rules.json`
- Auto-save system: Every 5 minutes plus on shutdown
- Thread-safe: ConcurrentHashMap for all shared data structures
- Debug logging: Configurable detailed logging for troubleshooting
- API version: 1.21 (Paper API)

---

## Installation

### Requirements
- **Server**: Paper 1.21.1 or compatible fork (Purpur, Pufferfish)
- **Java**: 21 or higher

### Installation Steps
1. Download the latest `.jar` from [Modrinth](https://modrinth.com/plugin/dontspawn) or [GitHub Releases](https://github.com/zHolyWhite/DontSpawn/releases)
2. Place the file in your server's `plugins/` directory
3. Restart or reload the server
4. Verify installation with `/dt info`

---

## Commands

All commands use the base `/dontspawn` with aliases `/dt` and `/ds`

### Spawn Rule Management
```bash
/dt disable <scope> <entity> [value]   # Block entity spawning
/dt enable <scope> <entity> [value]    # Allow entity spawning
/dt list                               # Display all active rules
/dt info                               # Show plugin information
/dt reload                             # Reload configuration files
