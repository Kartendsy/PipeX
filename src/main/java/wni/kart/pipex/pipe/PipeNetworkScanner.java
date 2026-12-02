package wni.kart.pipex.pipe;

import net.minecraft.block.state.IBlockState;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import wni.kart.pipex.block.BlockPipe;
import wni.kart.pipex.tile.TileEntityPipe;

import java.util.*;

public class PipeNetworkScanner {

    public static class Destination {
        public final TileEntity tileEntity;
        public final EnumFacing targetFace;

        public Destination(TileEntity tileEntity, EnumFacing targetFace) {
            this.tileEntity = tileEntity;
            this.targetFace = targetFace;
        }
    }

    public static List<Destination> findDestinations(World world, BlockPos startPos, PipeType type, BlockPos ignoreSourcePos) {
        List<Destination> destinations = new ArrayList<>();
        Set<BlockPos> visited = new HashSet<>();
        Queue<BlockPos> queue = new LinkedList<>();

        visited.add(startPos);
        queue.add(startPos);

        int maxNodes = 256;
        while (!queue.isEmpty() && visited.size() <= maxNodes) {
            BlockPos currentPos = queue.poll();
            TileEntity currentTE = world.getTileEntity(currentPos);
            if (!(currentTE instanceof TileEntityPipe)) continue;
            TileEntityPipe currentPipe = (TileEntityPipe) currentTE;

            for (EnumFacing dir : EnumFacing.VALUES) {
                PipeSideMode mode = currentPipe.getSideMode(dir);
                BlockPos nextPos = currentPos.offset(dir);
                if (nextPos.equals(ignoreSourcePos)) continue;

                IBlockState nextState = world.getBlockState(nextPos);
                if (nextState.getBlock() instanceof BlockPipe
                        && ((BlockPipe) nextState.getBlock()).getPipeType() == type) {
                    if (visited.add(nextPos)) {
                        queue.add(nextPos);
                    }
                } else if (mode == PipeSideMode.CONNECTED) {
                    TileEntity targetTE = world.getTileEntity(nextPos);
                    if (type.canConnectTo(targetTE, dir)) {
                        destinations.add(new Destination(targetTE, dir.getOpposite()));
                    }
                }
            }
        }
        return destinations;
    }
}
