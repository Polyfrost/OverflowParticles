# Changelog

All notable changes to this project are documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

### Changed

- Raised the minimum Fabric Loader version to 0.19.5
- Improved compatibility with other mods that change the same particle and entity code
- Improved the performance of blend modes
- Improved the performance of drawing particles on 1.21.1
- Shield Size, Hit Particles On, Fade Start, and the Mode of block particles are grayed out while the switches they belong to are off

### Fixed

- Fixed the game getting stuck on the loading screen and turning off resource packs with VulkanMod on 1.21.1
- Fixed Custom Color, Size, Ignore Lighting on Particles, and the colors of the Invert blend mode not working with Sodium on 1.21.1
- Fixed Particle Shield not hiding shriek and vibration particles
- Fixed Always Show Critical and Always Show Sharpness showing twice as many particles as they should
- Fixed Always Show Critical and Always Show Sharpness ignoring OverflowAnimations' fake attacks for players who had an old setting turned on
- Fixed particles with Fade turned on fading faster at higher frame rates
- Fixed Particle Shield not hiding most particles with AsyncParticles' GPU acceleration
- Fixed Cloud particles having no settings on 1.21.1 and newer, and duplicate particle warnings in the log
- Fixed the last drawn particle on 1.8.9 and 1.21.1 and the last attacker keeping a world in memory after leaving it

## [1.3.0] - 2026-12-20

### Added

- Added blend modes for particles
- Added a live preview

### Changed

- Hide My Potion Particles also hides effect particles the server sends around you
- Clarified settings text
- Updated to OneConfig 1.12.1

### Fixed

- Fixed particles fading from the beginning when Fade Start is 1

## [1.2.11] - 2026-12-18

### Changed

- Particle settings are now shared between 1.8.9 and newer versions, and 1.8.9 settings are moved over automatically

### Fixed

- Fixed settings saved by another Minecraft version showing up as untitled particles

## [1.2.10] - 2026-12-09

### Added

- Added support for Minecraft 26.4

### Changed

- Updated to OneConfig 1.11.2

## [1.2.9] - 2026-12-08

### Changed

- Improved particle rendering performance
- Updated to OneConfig 1.11.0

### Removed

- Dropped support for Minecraft 1.21.4–1.21.10

### Fixed

- Fixed a possible crash when rendering particles on several threads with Polydium

## [1.2.8] - 2026-11-29

### Fixed

- Fixed multiplied particles scattering around their spawn point

## [1.2.7] - 2026-11-21

### Added

- Added poof particles to 1.21.1+
- Added a Skip Undamageable mode to the invulnerability check

### Changed

- Unsupported particles are now hidden (e.g. 1.21.1+ particles on 1.8.9)
- Improved invulnerability check

### Fixed

- Fixed firework particles on 1.8.9

## [1.2.6] - 2026-11-17

### Changed

- Updated to OneConfig 1.8.0

## [1.2.5] - 2026-10-30

### Added

- Added Particle Shield, which removes particles near your eyes
- Added a mod icon

## [1.2.4] - 2026-10-17

### Changed

- Clean view is now on by default

## [1.2.3] - 2026-10-11

### Added

- Added support for Minecraft 1.8.9
- Added support for mod toggles

### Changed

- Improved FPS by removing per-particle registry and config lookups from particle fading and custom colors
- Updated to OneConfig 1.4.0

## [1.2.1] - 2026-09-29

### Changed

- Improved FPS via config caching
- Updated to OneConfig 1.2.8

## [1.2.0] - 2026-09-15

### Added

- Added support for Minecraft 26.3

### Changed

- Updated to OneConfig 1.2.0

## [1.1.6] - 2026-09-10

### Changed

- Updated to OneConfig 1.1.16

### Fixed

- Fixed custom size not working on certain particles such as Critical and Sharpness

## [1.1.5] - 2026-08-04

### Changed

- Static particle color is now turned off automatically for old configs

## [1.1.4] - 2026-08-04

### Fixed

- Fixed config not saving

## [1.1.3] - 2026-07-25

### Removed

- Removed the Max Particle Limit option

### Fixed

- Fixed freezing with Particle Core

## [1.1.2] - 2026-07-24

### Changed

- Updated to OneConfig 1.0.6

### Fixed

- All versions: Fixed arrow crit particles being multiplied twice
- All versions: Fixed death poof multiplier looking bad
- 1.21.1: Fixed emitter effects (e.g. mob effect clouds & totem popping) being multiplied twice
- 1.21.1–1.21.8: Fixed custom particle colors not working
- 1.21.4–1.21.8: Fixed hiding of disabled particles being flaky
- 1.21.4–1.21.8: Fixed particle fade-out not working

## [1.1.1] - 2026-07-24

### Added

- Added an icon to the OneConfig mod card

### Changed

- Fade and static particle color are now off by default, matching vanilla
- Updated to OneConfig 1.0.0

## [1.1.0] - 2026-07-16

### Added

- Initial release for 1.21.1–26.2

### Changed

- Critical and Sharpness settings are now pinned to the top and expanded by default

### Removed

- Dropped support for Minecraft 1.8.9 Forge

## [1.0.2] - 2024-07-24

### Changed

- Updated the OneConfig wrapper

### Fixed

- Fixed the multiplier option
- Fixed rabbit jump particles not counting as block particles

## [1.0.1] - 2024-06-24

### Fixed

- Fixed disabled block break particles not being migrated from Patcher

## [1.0.0] - 2024-06-24

### Added

- Initial release
