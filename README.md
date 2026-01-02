# JumpHotbarShuffle

Every jump shuffles your hotbar! A chaotic and hilarious plugin that randomizes your inventory slots whenever you jump. Perfect for challenge runs, mini-games, or just causing pure mayhem.

## ✨ Features

### 🎲 Multiple Shuffle Modes
- **HOTBAR** - Only shuffles your 9 hotbar slots
- **INVENTORY** - Shuffles your entire inventory
- **BOTH** - Complete chaos across all slots

### ⚡ Smart Jump Detection
- Detects actual jumps (not falls or climbing)
- Configurable minimum jump velocity
- Support for wind charges (1.21+)
- Optional riptide trident triggers
- Bounce detection (slime blocks, beds)

### 🛡️ Protection System
- Protect specific items from shuffling
- Keep armor and off-hand safe
- Optionally protect currently held item
- Prevent totem shuffling during combat

### 🎨 Visual Feedback
- Customizable sounds and particles
- Title announcement when enabled
- Broadcast toggle events
- Cooldown to prevent spam

## 📥 Installation

1. Download `JumpHotbarShuffle.jar`
2. Place in your `plugins` folder
3. Restart your server
4. Use `/jhs start` to enable!

## 🎯 Quick Start

```
/jhs start        - Enable the shuffle chaos
/jhs stop         - Disable shuffling
/jhs mode HOTBAR  - Change shuffle mode
```

## 📋 Commands

| Command | Description | Permission |
|---------|-------------|------------|
| `/jhs toggle` | Toggle shuffle on/off | `jumphotbarshuffle.admin` |
| `/jhs start` | Enable shuffling | `jumphotbarshuffle.admin` |
| `/jhs stop` | Disable shuffling | `jumphotbarshuffle.admin` |
| `/jhs mode <mode>` | Set shuffle mode | `jumphotbarshuffle.admin` |
| `/jhs status` | Show current status | `jumphotbarshuffle.admin` |
| `/jhs reload` | Reload configuration | `jumphotbarshuffle.admin` |

**Aliases:** `/jhs`, `/jumpshuffle`, `/hotbarshuffle`

## 🔑 Permissions

| Permission | Description | Default |
|------------|-------------|---------|
| `jumphotbarshuffle.admin` | Access to all commands | OP |
| `jumphotbarshuffle.use` | Be affected by shuffle | Everyone |
| `jumphotbarshuffle.bypass` | Bypass shuffle effect | OP |

## ⚙️ Configuration

### Shuffle Modes
```yaml
# HOTBAR - Only hotbar (slots 0-8)
# INVENTORY - All inventory (slots 0-35)
# BOTH - Everything together
shuffle-mode: HOTBAR
```

### Protection
```yaml
protection:
  protect-armor: true          # Don't touch armor
  protect-offhand: true        # Don't touch off-hand
  protect-held-item: false     # Protect current slot
  protected-items:             # Never shuffle these
    - TOTEM_OF_UNDYING
    - ENDER_PEARL
```

### Triggers
```yaml
triggers:
  on-jump: true           # Regular jumps
  on-wind-charge: true    # Wind charge launches (1.21+)
  on-riptide: false       # Riptide trident
  on-bounce: false        # Slime/bed bounce
```

### Effects
```yaml
shuffle:
  sound:
    enabled: true
    type: ENTITY_SHULKER_TELEPORT
  particles:
    enabled: true
    type: ENCHANT
  cooldown: 5  # Ticks between shuffles
```

## 🎮 Game Modes

### Challenge Mode
Enable during speedruns or survival challenges for extra difficulty:
- Can't rely on muscle memory
- Quick-select becomes a gamble
- Combat is unpredictable

### Party Games
Perfect for mini-games:
- Randomized combat advantages
- Tool-finding chaos
- Laughs guaranteed

### Content Creation
Great for streaming/videos:
- High entertainment value
- Unexpected moments
- Viewer engagement

## 🔌 Technical Details

The plugin detects jumps by:
1. Monitoring player movement
2. Checking ground state transitions
3. Verifying Y velocity meets threshold
4. Applying configurable cooldowns

Shuffle algorithm:
- Collects all non-protected slots
- Extracts items from slots
- Randomly redistributes items
- Preserves item data integrity

## 🤝 Support

- **Discord:** [Join our Discord](https://discord.gg/7fQPG4Grwt)
- **Issues:** Report bugs on GitHub

## 📜 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

---

Made with ❤️ by TejasLamba2006
