package sunsetsatellite.retrostorage.tiles;


import com.mojang.nbt.tags.CompoundTag;
import net.minecraft.core.block.Block;
import net.minecraft.core.block.entity.TileEntity;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.world.ICarriable;
import net.minecraft.core.world.ICarrySource;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePosc;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import sunsetsatellite.catalyst.core.util.Direction;
import sunsetsatellite.catalyst.core.util.mixin.interfaces.ITileEntityInit;
import sunsetsatellite.catalyst.core.util.network.Network;
import sunsetsatellite.catalyst.core.util.network.NetworkComponentTile;
import sunsetsatellite.catalyst.core.util.network.NetworkManager;
import sunsetsatellite.catalyst.core.util.network.NetworkType;
import sunsetsatellite.catalyst.core.util.vector.Vec3i;
import sunsetsatellite.retrostorage.api.INetworkController;

import java.util.HashMap;
import java.util.List;

public abstract class TileEntityNetworkDevice extends TileEntity implements NetworkComponentTile, ITileEntityInit, ICarrySource {

    public Network network;

    @Override
    public void init(Block<?> block) {
        networkChanged(NetworkManager.getNet(worldObj,getPosition()));
        setInitialized();
    }

    @Override
    public void tick() {
        networkChanged(NetworkManager.getNet(worldObj,getPosition()));
        if (worldObj != null && worldObj.isClientSide) return;
        super.tick();
    }

    @Override
    public NetworkType getType() {
        return NetworkType.RES_NETWORK;
    }

    @Override
    public Vec3i getPosition() {
        return new Vec3i(tilePos);
    }

    @Override
    public boolean isConnected(Direction direction) {
        return direction.getTileEntity(worldObj,this) instanceof TileEntityNetworkDevice;
    }

    @Override
    public void networkChanged(Network network) {
        this.network = network;
    }

    @Override
    public void removedFromNetwork(Network network) {
        this.network = null;
    }

    public INetworkController getController() {
        if(network != null) {
            INetworkController controller = network.findFirst(getPosition(), INetworkController.class);
            if(controller != null) {
                return controller.isActive() ? controller : null;
            }
        }
        return null;
    }

    public <T extends TileEntity> T getConnectedTileEntity(List<Class<?>> allowedTileList) {
        TileEntity tile = Direction.getDirectionFromSide(getBlockMeta()).getTileEntity(worldObj, this);
		if (tile != null && allowedTileList.stream().anyMatch((T) -> T.isAssignableFrom(tile.getClass()))) {
			return (T) tile;
		}
        return null;
    }

    public <T extends TileEntity> T getConnectedTileEntity(Class<T> allowedTile) {

        for (Direction dir : Direction.values()) {
            TileEntity tile = dir.getTileEntity(worldObj, this);
            if (tile != null) {
                if (allowedTile.isAssignableFrom(tile.getClass())) {
                    return allowedTile.cast(tile);
                }
            }
        }

        return null;
    }

    @Override
    public String toString() {
        return this.getClass().getSimpleName() + " " + getPosition();
    }

    public boolean stillValid(Player entityplayer) {
        if (worldObj.getTileEntity(tilePos) != this) {
            return false;
        }
        return entityplayer.distanceToSqr((double) tilePos.x + 0.5D, (double) tilePos.y + 0.5D, (double) tilePos.z + 0.5D) <= 64D;
    }

	@Override
	public void writeAdditionalData(@NotNull CompoundTag compoundTag) {

	}

	@Override
	public void readAdditionalData(@NotNull CompoundTag compoundTag) {

	}

	@Override
	public @NotNull ICarriable pickup(@NotNull World world, @NotNull Entity entity, @NotNull TilePosc tilePosc) {
		return super.pickup(world, entity, tilePosc);
	}
}
