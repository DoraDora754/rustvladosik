# Rust Arsenal (Forge 1.12.2)

Survival-shooter style weapons (AK, Thompson, MP5, bolt action) with 3D models, human arms in first person,
recoil, ADS, ALT free look, weapon inspect (N), muzzle effects, custom sounds and a 3D metal armor set.

| Key | Action |
|-----|--------|
| LMB | fire |
| RMB | aim (bolt rifle uses its scope) |
| R | reload |
| ALT | free look |
| N | inspect weapon |

Items are in the creative tab **Rust Arsenal**. Ammo: `rustmod:ammo_rifle` (AK, bolt), `rustmod:ammo_pistol` (Thompson, MP5).

## Build on GitHub (no local setup)
1. Create an empty repository on github.com.
2. Upload **the contents of this folder** (the files must be in the repository root: `build.gradle`, `src/`, `.github/`).
   With git:
   ```
   git init
   git add .
   git commit -m "init"
   git branch -M main
   git remote add origin https://github.com/<you>/<repo>.git
   git push -u origin main
   ```
3. Open the **Actions** tab. The `build` workflow runs on every push. Download the jar from the run page, section *Artifacts*.
4. For a Release: `git tag v1.0.0 && git push origin v1.0.0` - the jar is attached to the Release.

## Build locally
JDK 8 + Gradle 4.10.3: `gradle build` (the jar appears in `build/libs`), or `gradle genIntellijRuns` / `gradle runClient` to test.

## Assets
Models (`models/item/*.obj`), textures, armor textures and sounds in `src/main/resources/assets/rustmod/` are original
files made for this mod. To replace a weapon model keep the same file name and the same orientation
(+X = muzzle, +Y = up, grip at the model centre); tune hand positions in `GunView.java`.
