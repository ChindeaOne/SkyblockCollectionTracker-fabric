## 2.8.3

## What's New
- Added an in-game FAQ, accessible via `/sct faq`.
- Added an option to show a chat message when a mining consumable expires.
- Added an option to hide `Time Left` on rotating perk overlays.
- Added `Mining Islands Only`, `Show Uptime` and `Show Total Blocks` options to the block efficiency config.
- Added an option under `Misc` to control how long chat messages are considered for ability fallback detection.
---
## Improvements
- Simplified more config descriptions.
- Added a SHA-256 check before queuing automatic updates.
  - Note: The downloaded jar’s hash from Modrinth is compared with the hash from GitHub. If they don’t match, the update won’t proceed. 
- Reduced jar size by about 9%.
- Prioritized collection tracking for block efficiency, when enabled.
- Redesigned and improved block efficiency calculations.
- Improved ability fallback detection in some cases.
---
## Bug Fixes
- Fixed rotating perks chat messages not rendering when the perk display is disabled but `disableChatMessage` is enabled.
- Fixed block efficiency percentage colors.
---

## 2.8.2

## What's New
- Added a block efficiency tracker based on POM's and Surveyor's designs.
- Added support for the new copper collection.
- Added MelonKingDe's RiftWeight. (#45)
---
## Improvements
- Added an option to show a title when entering a Mineshaft with Maniac Slayer or Corpse Looter commissions active.
- Ability titles can now be shown independently of the overlay.
- Organized commands in pages.
- Changed toggleable commands from `/sct config <name>` to `/sct toggle <name>`.
- Renamed `Gold Mine` to `Golemforge`.
- Mining consumables now pause when you're outside Skyblock.
- Reduced the farming weight leaderboard limit to the top 1000.
---
## Bug Fixes
- Fixed rotating perks timers not updating after leaving and rejoining Skyblock until the next buff.
- Fixed being unable to multi-track non-collection items and gemstones.
- Fixed GUI editing using the wrong mouse buttons in 26.3. (#46)
- Fixed cobblestone stairs and slabs not being mapped as tungsten.
- Fixed the current Minecraft version's support status not being checked on join.
- Fixed rotating perks not updating across all loadouts.
---

## 2.8.1

## Improvements
- Adjusted ability chat fallbacks.
- Removed Minecraft 26.1 support.
---
## Bug Fixes
- Fixed rotating perks not updating for all HotM/HotF loadouts.
- Fixed game crash when opening the config screen. (#44)
- Fixed game crash from profile mannequin not having assigned an entity id.
- Fixed mining consumables' time not updating when opening the active effects menu with only one page available.
---

## 2.8.0

## What's New
- Added support for Minecraft 26.3.
- Added a config option to compact chat messages from Mineshaft Mayhem when entering a Mineshaft.
- Added Coleweight and Farming Weight profile fetching, with detailed weight breakdown screens accessible via `/sct cw profile` and `/sct fw profile`.
- Added a new config option for sending the timer/stopwatch times in party chat. (#36)
- Implemented a new milestone system for collections and skills, featuring separate overlays and chat, title, and sound notifications upon completion. (#32)
- Added support for the Fiesta Flask consumable.
- Added support for timber stat in the Foraging Stats Overlay.
- Added an option to include wiped profiles in leaderboards. (#30)
- Added support for displaying the previous leaderboard position for collections and skills. (#29)
---
## Improvements
- Removed the `Extra Stats` draggable list config, making the stats permanently visible when enabled.
- Updated tracking overlays and summaries to display compacted collection tiers and Bazaar pricing for session collection and profit totals and rates.
- Added pause status to trackers.
- Mining consumables now update their remaining time when opening the Active Effects menu.
- Split rift collection tracking into inventory state tracking and item pickup event handling.
- Refactored HotM and HotF related logic (perks, abilities) under a new loadout system.
- MSB duration now gets recalculated when switching items, as per latest Skyblock update.
- Redesigned the ability cooldown/duration tracking as an independent system, with chat messages as fallback.
- Improved all config descriptions.
- Changed Sky Mall and Beekeeper name colors and shortened ability display names.
- Reworked mining deployable tracking, expiration and range checks.
- Improved mining consumable use detection.
- Reduced the frequency of stat parsing.
- Removed AFK detection from skill tracking.
- Added an option to cycle through multi-tracking stats when opening chat.
- Added colored outlines to the skill tracker overlay and when tracking gemstones.
- Added a `Last updated` line to collection multi-tracking.
- Added a new custom screen for setting custom leaderboard positions via `/sct leaderboard`.
- Removed customGoalAmount/customGoalPosition logic and commands.
- Made most commands unavailable outside Skyblock.
- Merged collection and skill tracking commands and added tracker type to the stop/pause/resume/restart commands.
- Shortened rotating perks' buff names.
- Implemented rate decay for collection tracking and summaries. (#35)
- Optimized heatmap rendering and added support for mineshafts.
- Removed the original ability formatting and made Coleweight's formatting the default.
- Improved overlay rendering.
- Removed the automatic disabling of overlays that require tab data when tab data is unavailable.
- Added a "Too low" rank indicator for players outside the leaderboard.
- Improved CotM/CotF, professional and strong arm level detection from the HotM/HotF menus.
- Renamed Powder Pumpkin to Powder Pie.
- Made all API requests asynchronous to avoid blocking the main thread.
- Implemented automatic config saving and backup logic.
- Added commands to directly toggle most toggleable settings.
- Added a config option to display foraging stats only on Foraging Islands.
- Updated max skill levels for hunting and foraging for skill tracking.
- Improved Sky Mall/Lottery/Beekeeper detection and updates from chat messages and added support for updating their states directly from the HotM/HotF menus.
---
## Bug Fixes
- Fixed some collections having a low cap. (#43)
- Fixed abilities not updating after resetting and reselecting the HotM/HotF trees. (#41)
- Fixed prefix gradient affecting other mods' chroma. (#42)
- Fixed magmafish and lotus having reversed silver/gold recipes.
- Fixed mining fortune label not updating properly.
- Fixed the Precision Mining box not rendering on some tungsten blocks while in a mineshaft.
- Fixed the pause, resume and stop commands not working when API server is down.
- Fixed status code 429 being treated as unreachable server.
- Fixed an issue where the top 1k Coleweight and Farming Weight leaderboards were always requested.
- Fixed pickaxe cooldown reduction not being applied after rejoining.
- Fixed the server status timer preventing client shutdown. (#40)
- Fixed Coleweight top leaderboard parsing for the new API response.
- Fixed party chat messages displaying color codes. (#39)
- Fixed displaying the wrong previous player when passing another player. (#38)
- Fixed `Extra Stats` only appearing when opening the chat.
- Fixed clearing the collection leaderboard when stopping skill tracking.
- Fixed perk unlocked message being sent when resetting HotM/HotF.
- Fixed skill tracking not displaying the previous leaderboard player and custom leaderboard position.
- Fixed Sky Mall/Lottery/Beekeeper times always showing "Soon" until the next update in some cases.
- Fixed collections not being colored in summaries.
- Fixed gemstones not being trackable via `/sct track gemstone` and enabled multi-tracking for individual gemstones.
- Fixed cooldown reduction from Sky Mall persisting after changing loadouts.
- Fixed pickaxe cooldown attribute level not updating after non-maxed attribute level up.
- Fixed custom amount goal showing next leaderboard entry. (#28)
- Fixed mod messages called from wrong thread causing Render system error and disconnection issues.
---