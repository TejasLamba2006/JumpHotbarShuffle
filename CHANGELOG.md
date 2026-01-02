# Changelog

All notable changes to JumpHotbarShuffle will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.0.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [1.0.0] - 2025-01-XX

### Added

- Initial release of JumpHotbarShuffle
- **Shuffle Modes:**
  - HOTBAR - Shuffle only hotbar slots (0-8)
  - INVENTORY - Shuffle entire inventory (0-35)
  - BOTH - Shuffle all slots together
- **Jump Detection:**
  - Accurate jump detection via movement monitoring
  - Configurable minimum Y velocity threshold
  - Ground state tracking to prevent false triggers
- **Trigger Options:**
  - Regular jump triggers
  - Wind charge launch triggers (1.21+)
  - Optional riptide trident triggers
  - Optional bounce triggers (slime/bed)
- **Protection System:**
  - Protect armor slots
  - Protect off-hand slot
  - Protect currently held item (optional)
  - Configurable protected items list
- **Visual Effects:**
  - Customizable shuffle sound
  - Customizable particles
  - Title display on enable
  - Broadcast toggle messages
- **Commands:**
  - `/jumphotbarshuffle` (aliases: `/jhs`, `/jumpshuffle`, `/hotbarshuffle`)
  - Subcommands: toggle, start, stop, mode, status, reload
- **Permissions:**
  - `jumphotbarshuffle.admin` - Full command access
  - `jumphotbarshuffle.use` - Be affected by shuffle
  - `jumphotbarshuffle.bypass` - Bypass shuffle effect
- **Configuration:**
  - Per-world enable/disable
  - Cooldown system to prevent spam
  - Default enabled state setting
- Updated for Minecraft 1.21+
- MIT License
