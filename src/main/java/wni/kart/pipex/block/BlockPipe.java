package wni.kart.pipex.block;

import net.minecraft.block.Block;
import net.minecraft.block.ITileEntityProvider;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import wni.kart.pipex.PipeXMod;
import wni.kart.pipex.item.ItemWrench;
import wni.kart.pipex.pipe.PipeSideMode;
import wni.kart.pipex.pipe.PipeType;
import wni.kart.pipex.tile.TileEntityPipe;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

public class BlockPipe extends Block implements ITileEntityProvider {

    public static final PropertyEnum<PipeSideMode> NORTH = PropertyEnum.create("north", PipeSideMode.class);
    public static final PropertyEnum<PipeSideMode> SOUTH = PropertyEnum.create("south", PipeSideMode.class);
    public static final PropertyEnum<PipeSideMode> EAST  = PropertyEnum.create("east", PipeSideMode.class);
    public static final PropertyEnum<PipeSideMode> WEST  = PropertyEnum.create("west", PipeSideMode.class);
    public static final PropertyEnum<PipeSideMode> UP    = PropertyEnum.create("up", PipeSideMode.class);
    public static final PropertyEnum<PipeSideMode> DOWN  = PropertyEnum.create("down", PipeSideMode.class);

    private static final AxisAlignedBB CORE_AABB  = new AxisAlignedBB(6/16D, 6/16D, 6/16D, 10/16D, 10/16D, 10/16D);
    private static final AxisAlignedBB NORTH_AABB = new AxisAlignedBB(6/16D, 6/16D, 0/16D, 10/16D, 10/16D, 6/16D);
    private static final AxisAlignedBB SOUTH_AABB = new AxisAlignedBB(6/16D, 6/16D, 10/16D, 10/16D, 10/16D, 16/16D);
    private static final AxisAlignedBB WEST_AABB  = new AxisAlignedBB(0/16D, 6/16D, 6/16D, 6/16D, 10/16D, 10/16D);
    private static final AxisAlignedBB EAST_AABB  = new AxisAlignedBB(10/16D, 6/16D, 6/16D, 16/16D, 10/16D, 10/16D);
    private static final AxisAlignedBB DOWN_AABB  = new AxisAlignedBB(6/16D, 0/16D, 6/16D, 10/16D, 6/16D, 10/16D);
    private static final AxisAlignedBB UP_AABB    = new AxisAlignedBB(6/16D, 10/16D, 6/16D, 10/16D, 16/16D, 10/16D);

    private final PipeType pipeType;

    public BlockPipe(PipeType pipeType) {
        super(Material.IRON);
        this.pipeType = pipeType;
        setRegistryName(PipeXMod.MODID, pipeType.getRegistryName());
        setTranslationKey(PipeXMod.MODID + "." + pipeType.getRegistryName());
        setCreativeTab(PipeXMod.TAB);
        setHardness(1.5F);
        setDefaultState(this.blockState.getBaseState()
            .withProperty(NORTH, PipeSideMode.NONE)
            .withProperty(SOUTH, PipeSideMode.NONE)
            .withProperty(EAST, PipeSideMode.NONE)
            .withProperty(WEST, PipeSideMode.NONE)
            .withProperty(UP, PipeSideMode.NONE)
            .withProperty(DOWN, PipeSideMode.NONE));
    }

    public PipeType getPipeType() {
        return pipeType;
    }

    @Nullable
    @Override
    public TileEntity createNewTileEntity(World worldIn, int meta) {
        return new TileEntityPipe();
    }

    @Override
    protected BlockStateContainer createBlockState() {
        return new BlockStateContainer(this, NORTH, SOUTH, EAST, WEST, UP, DOWN);
    }

    @Override
    public int getMetaFromState(IBlockState state) {
        return 0;
    }

    @Override
    @SuppressWarnings("deprecation")
    public IBlockState getActualState(IBlockState state, IBlockAccess world, BlockPos pos) {
        return state
            .withProperty(NORTH, resolveVisualMode(world, pos, EnumFacing.NORTH))
            .withProperty(SOUTH, resolveVisualMode(world, pos, EnumFacing.SOUTH))
            .withProperty(EAST,  resolveVisualMode(world, pos, EnumFacing.EAST))
            .withProperty(WEST,  resolveVisualMode(world, pos, EnumFacing.WEST))
            .withProperty(UP,    resolveVisualMode(world, pos, EnumFacing.UP))
            .withProperty(DOWN,  resolveVisualMode(world, pos, EnumFacing.DOWN));
    }

    private PipeSideMode resolveVisualMode(IBlockAccess world, BlockPos pos, EnumFacing side) {
        BlockPos neighborPos = pos.offset(side);
        IBlockState neighborState = world.getBlockState(neighborPos);

        if (neighborState.getBlock() instanceof BlockPipe
                && ((BlockPipe) neighborState.getBlock()).getPipeType() == this.pipeType) {
            return PipeSideMode.CONNECTED;
        }

        TileEntity neighborTE = world.getTileEntity(neighborPos);
        if (this.pipeType.canConnectTo(neighborTE, side)) {
            TileEntity te = world.getTileEntity(pos);
            PipeSideMode storedMode = (te instanceof TileEntityPipe)
                    ? ((TileEntityPipe) te).getSideMode(side)
                    : PipeSideMode.CONNECTED;
            return (storedMode == PipeSideMode.EXTRACT) ? PipeSideMode.EXTRACT : PipeSideMode.CONNECTED;
        }

        return PipeSideMode.NONE;
    }

    @Override
    public boolean onBlockActivated(World world, BlockPos pos, IBlockState state, EntityPlayer player,
                                    EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ) {
        if (player.getHeldItem(hand).getItem() instanceof ItemWrench) {
            return false;
        }

        TileEntity te = world.getTileEntity(pos);
        if (!(te instanceof TileEntityPipe)) return false;

        Vec3d hitVec = new Vec3d(pos.getX() + hitX, pos.getY() + hitY, pos.getZ() + hitZ);
        EnumFacing targetSide = getHitSide(hitVec, pos);
        if (targetSide == null) targetSide = facing;

        if (((TileEntityPipe) te).getSideMode(targetSide) == PipeSideMode.EXTRACT) {
            if (!world.isRemote) {
                player.openGui(PipeXMod.instance, targetSide.getIndex(), world, pos.getX(), pos.getY(), pos.getZ());
            }
            return true;
        }
        return false;
    }

    @Override
    public void breakBlock(World world, BlockPos pos, IBlockState state) {
        TileEntity te = world.getTileEntity(pos);
        if (te instanceof TileEntityPipe) {
            TileEntityPipe pipe = (TileEntityPipe) te;
            for (EnumFacing side : EnumFacing.VALUES) {
                ItemStack upg = pipe.getUpgradeHandler(side).getStackInSlot(0);
                if (!upg.isEmpty()) spawnAsEntity(world, pos, upg);
                ItemStack flt = pipe.getFilterHandler(side).getStackInSlot(0);
                if (!flt.isEmpty()) spawnAsEntity(world, pos, flt);
            }
        }
        super.breakBlock(world, pos, state);
    }

    public EnumFacing getHitSide(Vec3d hitVec, BlockPos pos) {
        double x = hitVec.x - pos.getX();
        double y = hitVec.y - pos.getY();
        double z = hitVec.z - pos.getZ();

        if (z < 6/16D)  return EnumFacing.NORTH;
        if (z > 10/16D) return EnumFacing.SOUTH;
        if (x < 6/16D)  return EnumFacing.WEST;
        if (x > 10/16D) return EnumFacing.EAST;
        if (y < 6/16D)  return EnumFacing.DOWN;
        if (y > 10/16D) return EnumFacing.UP;
        return null;
    }

    private static void addBox(BlockPos pos, AxisAlignedBB entityBox, List<AxisAlignedBB> collidingBoxes, AxisAlignedBB box) {
        AxisAlignedBB shifted = box.offset(pos);
        if (entityBox.intersects(shifted)) {
            collidingBoxes.add(shifted);
        }
    }

    @Override
    @SuppressWarnings("deprecation")
    public void addCollisionBoxToList(IBlockState state, World world, BlockPos pos, AxisAlignedBB entityBox,
                                      List<AxisAlignedBB> collidingBoxes, @Nullable Entity entity, boolean isActualState) {
        IBlockState actual = getActualState(state, world, pos);
        addBox(pos, entityBox, collidingBoxes, CORE_AABB);
        if (actual.getValue(NORTH) != PipeSideMode.NONE) addBox(pos, entityBox, collidingBoxes, NORTH_AABB);
        if (actual.getValue(SOUTH) != PipeSideMode.NONE) addBox(pos, entityBox, collidingBoxes, SOUTH_AABB);
        if (actual.getValue(WEST)  != PipeSideMode.NONE) addBox(pos, entityBox, collidingBoxes, WEST_AABB);
        if (actual.getValue(EAST)  != PipeSideMode.NONE) addBox(pos, entityBox, collidingBoxes, EAST_AABB);
        if (actual.getValue(DOWN)  != PipeSideMode.NONE) addBox(pos, entityBox, collidingBoxes, DOWN_AABB);
        if (actual.getValue(UP)    != PipeSideMode.NONE) addBox(pos, entityBox, collidingBoxes, UP_AABB);
    }

    @Nullable
    @Override
    @SuppressWarnings("deprecation")
    public RayTraceResult collisionRayTrace(IBlockState state, World world, BlockPos pos, Vec3d start, Vec3d end) {
        IBlockState actual = getActualState(state, world, pos);
        List<AxisAlignedBB> boxes = new ArrayList<>();
        boxes.add(CORE_AABB);
        if (actual.getValue(NORTH) != PipeSideMode.NONE) boxes.add(NORTH_AABB);
        if (actual.getValue(SOUTH) != PipeSideMode.NONE) boxes.add(SOUTH_AABB);
        if (actual.getValue(WEST)  != PipeSideMode.NONE) boxes.add(WEST_AABB);
        if (actual.getValue(EAST)  != PipeSideMode.NONE) boxes.add(EAST_AABB);
        if (actual.getValue(DOWN)  != PipeSideMode.NONE) boxes.add(DOWN_AABB);
        if (actual.getValue(UP)    != PipeSideMode.NONE) boxes.add(UP_AABB);

        RayTraceResult closest = null;
        double closestDist = Double.MAX_VALUE;
        for (AxisAlignedBB box : boxes) {
            RayTraceResult hit = rayTrace(pos, start, end, box);
            if (hit != null) {
                double dist = hit.hitVec.squareDistanceTo(start);
                if (dist < closestDist) {
                    closestDist = dist;
                    closest = hit;
                }
            }
        }
        return closest;
    }

    @Override
    @SuppressWarnings("deprecation")
    public boolean isOpaqueCube(IBlockState state) { return false; }

    @Override
    @SuppressWarnings("deprecation")
    public boolean isFullCube(IBlockState state) { return false; }
}
