package openmods.network.rpc.targets;

import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

import openmods.container.ContainerBase;
import openmods.network.rpc.IRpcTarget;
import openmods.utils.WorldUtils;

public class TileEntityRpcTarget implements IRpcTarget {

    private TileEntity te;

    public TileEntityRpcTarget() {}

    public TileEntityRpcTarget(TileEntity te) {
        this.te = te;
    }

    @Override
    public Object getTarget() {
        return te;
    }

    @Override
    public void writeToStream(DataOutput output) throws IOException {
        // The server uses the open GUI's owner
        if (te.getWorldObj().isRemote) {
            return;
        }
        output.writeInt(te.getWorldObj().provider.dimensionId);
        output.writeInt(te.xCoord);
        output.writeInt(te.yCoord);
        output.writeInt(te.zCoord);
    }

    @Override
    public void readFromStreamStream(EntityPlayer player, DataInput input) throws IOException {
        if (player.worldObj.isRemote) {
            int worldId = input.readInt();
            int x = input.readInt();
            int y = input.readInt();
            int z = input.readInt();

            World world = WorldUtils.getWorld(worldId);
            te = world.getTileEntity(x, y, z);
            return;
        }

        // Clients can only call the tile whose GUI they have open
        Object owner = ContainerBase.getUsedOwner(player);
        if (owner instanceof TileEntity) {
            TileEntity tile = (TileEntity) owner;
            World world = player.worldObj;
            if (tile.getWorldObj() == world && world.blockExists(tile.xCoord, tile.yCoord, tile.zCoord)
                    && world.getTileEntity(tile.xCoord, tile.yCoord, tile.zCoord) == tile) {
                te = tile;
            }
        }
    }

    @Override
    public void afterCall() {}

}
