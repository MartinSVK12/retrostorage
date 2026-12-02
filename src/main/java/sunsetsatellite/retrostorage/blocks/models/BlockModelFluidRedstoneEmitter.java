package sunsetsatellite.retrostorage.blocks.models;

import net.minecraft.client.render.block.model.BlockModelStandard;
import net.minecraft.client.render.texture.stitcher.IconCoordinate;
import net.minecraft.client.render.texture.stitcher.TextureRegistry;
import net.minecraft.core.block.Block;
import net.minecraft.core.util.helper.Side;
import net.minecraft.core.world.WorldSource;
import net.minecraft.core.world.pos.TilePosc;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import sunsetsatellite.retrostorage.blocks.BlockLogicFluidRedstoneEmitter;
import sunsetsatellite.retrostorage.blocks.BlockLogicRedstoneEmitter;
import sunsetsatellite.retrostorage.tiles.TileEntityFluidRedstoneEmitter;
import sunsetsatellite.retrostorage.tiles.TileEntityRedstoneEmitter;

public class BlockModelFluidRedstoneEmitter extends BlockModelStandard<BlockLogicFluidRedstoneEmitter> {

    public IconCoordinate emitterInactive = TextureRegistry.getTexture("retrostorage:block/fluid_redstone_emitter_off");
    public IconCoordinate emitterActive = TextureRegistry.getTexture("retrostorage:block/fluid_redstone_emitter_on");

    public IconCoordinate emitterInactiveFront = TextureRegistry.getTexture("retrostorage:block/fluid_redstone_emitter_off_front");
    public IconCoordinate emitterActiveFront = TextureRegistry.getTexture("retrostorage:block/fluid_redstone_emitter_on_front");

    public BlockModelFluidRedstoneEmitter(Block block) {
        super(block);
    }

	@Override
	public @Nullable IconCoordinate getBlockTexture(@NotNull WorldSource source, @NotNull TilePosc tilePos, @NotNull Side side) {
		TileEntityFluidRedstoneEmitter tile = (TileEntityFluidRedstoneEmitter) source.getTileEntity(tilePos);
		if (tile != null && tile.isActive) {
			if(side.id == tile.getBlockMeta()) return emitterActiveFront;
			return emitterActive;
		} else if(tile != null && side.id == tile.getBlockMeta()) return emitterInactiveFront;
		return emitterInactive;
	}

    @Override
    public IconCoordinate getBlockTextureFromSideAndMetadata(Side side, int data) {
		if(side.id == data) return emitterActiveFront;
        return emitterActive;
    }
}
