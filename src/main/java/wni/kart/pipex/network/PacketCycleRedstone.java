package wni.kart.pipex.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import wni.kart.pipex.tile.TileEntityPipe;

public class PacketCycleRedstone implements IMessage {

    private BlockPos pos;
    private EnumFacing side;

    public PacketCycleRedstone() {}

    public PacketCycleRedstone(BlockPos pos, EnumFacing side) {
        this.pos = pos;
        this.side = side;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        this.pos = BlockPos.fromLong(buf.readLong());
        this.side = EnumFacing.byIndex(buf.readByte());
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeLong(this.pos.toLong());
        buf.writeByte(this.side.getIndex());
    }

    public static class Handler implements IMessageHandler<PacketCycleRedstone, IMessage> {
        @Override
        public IMessage onMessage(PacketCycleRedstone message, MessageContext ctx) {
            EntityPlayerMP player = ctx.getServerHandler().player;
            player.getServerWorld().addScheduledTask(() -> {
                World world = player.world;
                if (world.isBlockLoaded(message.pos) && player.getDistanceSq(message.pos) <= 64.0D) {
                    TileEntity te = world.getTileEntity(message.pos);
                    if (te instanceof TileEntityPipe) {
                        ((TileEntityPipe) te).cycleRedstoneMode(message.side);
                    }
                }
            });
            return null;
        }
    }
}
