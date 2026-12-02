package wni.kart.pipex.item;

import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.world.World;
import wni.kart.pipex.PipeXMod;
import wni.kart.pipex.block.BlockPipe;
import wni.kart.pipex.tile.TileEntityPipe;

public class ItemWrench extends Item {

    public ItemWrench() {
        setRegistryName(PipeXMod.MODID, "wrench");
        setTranslationKey(PipeXMod.MODID + ".wrench");
        setCreativeTab(PipeXMod.TAB);
        setMaxStackSize(1);
    }

    @Override
    public EnumActionResult onItemUse(EntityPlayer player, World world, BlockPos pos, EnumHand hand,
                                      EnumFacing facing, float hitX, float hitY, float hitZ) {
        IBlockState state = world.getBlockState(pos);
        if (!(state.getBlock() instanceof BlockPipe)) {
            return EnumActionResult.PASS;
        }

        if (world.isRemote) {
            return EnumActionResult.SUCCESS;
        }

        BlockPipe pipeBlock = (BlockPipe) state.getBlock();
        TileEntity te = world.getTileEntity(pos);

        if (player.isSneaking()) {
            pipeBlock.dropBlockAsItem(world, pos, state, 0);
            world.setBlockToAir(pos);
            return EnumActionResult.SUCCESS;
        }

        if (te instanceof TileEntityPipe) {
            Vec3d hitVec = new Vec3d(pos.getX() + hitX, pos.getY() + hitY, pos.getZ() + hitZ);
            EnumFacing targetSide = pipeBlock.getHitSide(hitVec, pos);
            if (targetSide == null) {
                targetSide = facing;
            }

            TileEntityPipe pipeTE = (TileEntityPipe) te;
            pipeTE.cycleWrenchMode(targetSide);

            player.sendStatusMessage(
                new TextComponentString(targetSide.getName().toUpperCase() + ": " + pipeTE.getSideMode(targetSide).getName().toUpperCase()),
                true
            );
        }

        return EnumActionResult.SUCCESS;
    }
}
