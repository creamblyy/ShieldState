<div align="center">

<img src="assets/banner.png" alt="Shield State" width="100%">

<br>

[![Modrinth](https://img.shields.io/badge/Modrinth-Shield%20State-000000?style=for-the-badge)](https://modrinth.com/mod/shield-state)
[![License](https://img.shields.io/badge/License-LGPL--3.0--or--later-000000?style=for-the-badge)](LICENSE)
[![Discord](https://img.shields.io/badge/Discord-Join%20Server-000000?style=for-the-badge)](https://discord.gg/mVmcVgmpV3)
[![Fabric](https://img.shields.io/badge/Fabric-1.21.1%20%E2%80%93%2026.2-000000?style=for-the-badge)](https://modrinth.com/mod/shield-state/versions?l=fabric)
[![Quilt](https://img.shields.io/badge/Quilt-1.21.1%20%E2%80%93%2026.2-000000?style=for-the-badge)](https://modrinth.com/mod/shield-state/versions?l=quilt)
[![NeoForge](https://img.shields.io/badge/NeoForge-1.21.1%20%E2%80%93%2026.2-000000?style=for-the-badge)](https://modrinth.com/mod/shield-state/versions?l=neoforge)

</div>

---

## what this mod does

colors held shields based on their state: green when ready, red when disabled with an axe, and fades smoothly back to green over the 5s cooldown. also adds a small bar under the crosshair for whoever youre looking at and a timer when your own shield gets broken.

<img src="assets/demo.gif" alt="Shield State demo" width="100%">

> **zero dependencies** - works 100% client side on **Fabric**, **Quilt**, and **NeoForge**. you dont need Fabric API or Cloth Config (`Cloth Config` is completely optional if you want the in-game settings screen).

## supported versions

| loader | versions | required | optional |
| :--- | :--- | :--- | :--- |
| **Fabric / Quilt** | `1.21.1`, `1.21.4`, `1.21.11`, `26.2` | **None** | [Cloth Config API](https://modrinth.com/mod/cloth-config), [Mod Menu](https://modrinth.com/mod/modmenu) |
| **NeoForge** | `1.21.1`, `1.21.4`, `1.21.11`, `26.2` | **None** | [Cloth Config API](https://modrinth.com/mod/cloth-config) |

## building from source

```bash
cd project-26
gradle clean build -Pmc=26.2

cd ../project-fabric
gradle clean build -Pmc=1.21.11

cd ../project-neoforge
gradle clean build -Pmc=26.2
```

## license

Copyright © 2026 **creamblyy**.

Licensed under **LGPL-3.0-or-later**. See [LICENSE](LICENSE).
