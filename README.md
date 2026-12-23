# More Sleds for Snowy Spirit

Forge 1.20.1, Snowy Spirit 1.20-3.0.12 and Moonlight. DTN is not required.

## Nordic sleds (0.2.0)
Two original Blockbench models with their own UV atlases replace the Expedition design:
- **Nordic Passenger Sled:** two tandem seats, front driver and rear passenger.
- **Nordic Cargo Sled:** two side-by-side seats, driver on the left, and a 54-slot integrated rear trunk with opening lid.
- Both have two independently colored carpet blankets, hanging lanterns that appear lit at night, two puller lanes and separate reins. Apply carpet to a seat; sneak-right-click with shears to remove its blanket.
- Hitch a compatible leashed dog as usual; with a second compatible owned dog on a lead, click again to hitch it. Two pullers retain the uphill acceleration assist. The native puller cadence fix applies to all Snowy Spirit sleds.
- Sneak-right-click the Cargo Sled to open the trunk.
- The night lantern is emissive in the render; it does not place light blocks or illuminate nearby terrain on its own.
- The old Expedition registry ID and cargo/blanket NBT are retained for the Nordic Cargo Sled to preserve existing worlds. Back up saves before upgrading.

Recipes:
- Passenger: spruce stairs / lantern / spruce stairs; spruce sled / spruce planks / spruce sled; three spruce planks.
- Cargo: spruce stairs / lantern / spruce stairs; spruce sled / chest / spruce sled; spruce planks / chest / spruce planks.

Run `python3 build.py` with JDK 17+ (production SRG signatures). The original supplied model assets are baked with `tools/import_nordic.py`; see its help docstring. `python3 tools/render_preview.py` (Pillow + NumPy) generates inventory sprites and visual previews using the actual baked geometry and atlases.

Build and resources are statically checked. Live Forge multiplayer and animation behavior still require in-game testing.
