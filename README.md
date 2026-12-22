# More Sleds for Snowy Spirit
Forge 1.20.1, Snowy Spirit 1.20-3.0.12 and its Moonlight dependency. DTN is not required.
Original Expedition Sled model uses existing Snowy Spirit spruce and quilt textures by resource location, distinct vanilla block textures, and the actual hanging vanilla lantern model. No upstream assets are redistributed.
- Place the crafted Expedition Sled on clear terrain. Right-click as usual to board or attach a leashed compatible puller. Lead a second compatible owned dog and right-click again to hitch it; two players and two pullers can ride together. Driver is on the left.
- Apply up to two colored carpets from either side (separate colors). Sneak-right-click to open the 54-slot integrated chest.
- Night lantern uses full-bright rendering; it does not place light blocks or modify the world. Actual moving environmental illumination would require a compatible dynamic-light engine.
- Recipe: spruce stairs / lantern / spruce stairs; spruce sled / chest / spruce sled; spruce planks with a second chest in the middle.
- Caps the native Snowy Spirit puller stride on every sled (including animals using vanilla walk state), without imposing breed-specific poses.
- For DTN dogs install the optional DTNxSnowySpirit addon separately.
- Test build: static contracts and resource verification, not a live Minecraft integration test.
Run `python3 build.py` with JDK 17+ (build uses Java 17 production SRG names).

## 0.1.1
- Longer, lower body; black metal runners and struts, distinct tiling wood/metal/fabric materials, two finished rear chests under a canvas roof, suspended lantern, and original inventory sprite.
- 54-slot storage (old 27 slots preserved), lower seat positions, reduced downhill visual pitch (34% of native; uphill unchanged).
- Two pullers in parallel lanes, with separate ropes and capped uphill acceleration assist (up to 42%, only forward drive). The primary remains Snowy Spirit’s native puller for collision/slope calculations.
- Visual geometry preview: run `python3 build.py --mesh` then `python3 tools/render_preview.py` (Pillow + NumPy). Preview colors are illustrative, not a game screenshot.
- Verify both pullers across uneven slopes and with multiplayer/server reload in-game; no Forge runtime was available here.
