# JumpHotbarShuffle

Every time you jump, your hotbar or inventory gets shuffled.

## About

Simple concept: jump, and your items move around. That sword you were holding? Could be anywhere now. Makes combat chaotic and adds a challenge to normal gameplay.

## Features

- Three shuffle modes:
  - HOTBAR - Only shuffles the 9 hotbar slots
  - INVENTORY - Shuffles the main inventory (not hotbar)
  - BOTH - Shuffles everything together
- Protection system for important items
- Cooldown to prevent spam shuffling
- Wind charge and riptide jump detection
- Per-player enable/disable
- World restrictions

## Commands

| Command | Description |
|---------|-------------|
| `/jhs toggle` | Toggle shuffle on/off |
| `/jhs mode <mode>` | Change shuffle mode |
| `/jhs status` | View current settings |
| `/jhs reload` | Reload config |

## Modes Explained

**HOTBAR** - Your 9 hotbar slots get rearranged. Quick and disorienting in combat.

**INVENTORY** - Main inventory shuffles, hotbar stays the same. Less chaotic for combat but makes organizing impossible.

**BOTH** - Everything moves. Items can jump between hotbar and inventory. Maximum chaos.

## Configuration

- Choose default shuffle mode
- Set cooldown between shuffles
- Protect specific items from shuffling (configurable)
- Restrict to certain worlds
- Customize sound and visual effects

## Permissions

| Permission | Description |
|------------|-------------|
| `jumphotbarshuffle.use` | Can use the shuffle feature |
| `jumphotbarshuffle.admin` | Admin commands |
| `jumphotbarshuffle.bypass` | Immune to shuffling |

## Support

Discord: <https://discord.gg/7fQPG4Grwt>

## Requirements

- Minecraft 1.21+
- Paper or Spigot
- Java 21+

## License

MIT License
