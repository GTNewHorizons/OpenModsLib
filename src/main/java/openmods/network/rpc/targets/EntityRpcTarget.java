package openmods.network.rpc.targets;

import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;

import openmods.container.ContainerBase;
import openmods.network.rpc.IRpcTarget;
import openmods.utils.WorldUtils;

public class EntityRpcTarget implements IRpcTarget {

    private Entity entity;

    public EntityRpcTarget() {}

    public EntityRpcTarget(Entity entity) {
        this.entity = entity;
    }

    @Override
    public Object getTarget() {
        return entity;
    }

    @Override
    public void writeToStream(DataOutput output) throws IOException {
        // The server uses the open GUI's owner
        if (entity.worldObj.isRemote) {
            return;
        }
        output.writeInt(entity.worldObj.provider.dimensionId);
        output.writeInt(entity.getEntityId());
    }

    @Override
    public void readFromStreamStream(EntityPlayer player, DataInput input) throws IOException {
        if (player.worldObj.isRemote) {
            int worldId = input.readInt();
            int entityId = input.readInt();

            World world = WorldUtils.getWorld(worldId);
            entity = world.getEntityByID(entityId);
            return;
        }

        // Clients can only call the entity whose GUI they have open
        Object owner = ContainerBase.getUsedOwner(player);
        if (owner instanceof Entity) {
            Entity target = (Entity) owner;
            if (target.worldObj == player.worldObj && !target.isDead) {
                entity = target;
            }
        }
    }

    @Override
    public void afterCall() {}
}
