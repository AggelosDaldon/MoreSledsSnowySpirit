# More Sleds for Snowy Spirit
Forge 1.20.1, Snowy Spirit 1.20-3.0.12 and its Moonlight dependency. DTN is not required.
Original Expedition Sled model uses existing Snowy Spirit spruce and quilt textures by resource location, and the vanilla lantern model. No upstream assets are redistributed.
- Place the crafted Expedition Sled on clear terrain. Right-click as usual to board or attach a leashed compatible puller. Two players fit side-by-side.
- Apply up to two colored carpets from either side (separate colors). Sneak-right-click to open the 27-slot integrated chest.
- Night lantern uses full-bright rendering; it does not place light blocks or modify the world. Actual moving environmental illumination would require a compatible dynamic-light engine.
- Recipe: spruce stairs / lantern / spruce stairs; spruce sled / chest / spruce sled; three spruce planks.
- Caps the native Snowy Spirit puller stride on every sled (including animals using vanilla walk state), without imposing breed-specific poses.
- For DTN dogs install the optional DTNxSnowySpirit addon separately.
- Initial test build: static contracts and resource verification, not a live Minecraft integration test.
Run `python3 build.py` with JDK 17+ (build uses Java 17 production SRG names).
