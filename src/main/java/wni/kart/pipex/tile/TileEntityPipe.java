package wni.kart.pipex.tile;

import net.minecraft.block.state.IBlockState;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.play.server.SPacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ITickable;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.energy.CapabilityEnergy;
import net.minecraftforge.energy.IEnergyStorage;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.CapabilityFluidHandler;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.items.CapabilityItemHandler;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemHandlerHelper;
import net.minecraftforge.items.ItemStackHandler;
import wni.kart.pipex.block.BlockPipe;
import wni.kart.pipex.item.ItemPipeUpgrade;
import wni.kart.pipex.pipe.PipeNetworkScanner;
import wni.kart.pipex.pipe.PipeNetworkScanner.Destination;
import wni.kart.pipex.pipe.PipeSideMode;
import wni.kart.pipex.pipe.PipeType;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.Arrays;
import java.util.List;

public class TileEntityPipe extends TileEntity implements ITickable {

    private final PipeSideMode[] sideModes = new PipeSideMode[6];
    private final int[] redstoneModes = new int[6];
    private final ItemStackHandler[] upgradeSlots = new ItemStackHandler[6];
    private final ItemStackHandler[] filterSlots = new ItemStackHandler[6];

    private int tickCounter = 0;

    public TileEntityPipe() {
        Arrays.fill(sideModes, PipeSideMode.CONNECTED);
        Arrays.fill(redstoneModes, 0);

        for (int i = 0; i < 6; i++) {
            upgradeSlots[i] = new ItemStackHandler(1) {
                @Override
                public boolean isItemValid(int slot, @Nonnull ItemStack stack) {
                    return stack.getItem() instanceof ItemPipeUpgrade;
                }

                @Override
                protected void onContentsChanged(int slot) {
                    markDirty();
                }
            };

            filterSlots[i] = new ItemStackHandler(1) {
                @Override
                public boolean isItemValid(int slot, @Nonnull ItemStack stack) {
                    return !(stack.getItem() instanceof ItemPipeUpgrade);
                }

                @Override
                public int getSlotLimit(int slot) {
                    return 1;
                }

                @Override
                protected void onContentsChanged(int slot) {
                    markDirty();
                }
            };
        }
    }

    public PipeSideMode getSideMode(EnumFacing side) {
        return sideModes[side.getIndex()];
    }

    public void setSideMode(EnumFacing side, PipeSideMode mode) {
        sideModes[side.getIndex()] = mode;
        syncToClient();
    }

    public void cycleWrenchMode(EnumFacing side) {
        PipeSideMode current = getSideMode(side);
        setSideMode(side, (current == PipeSideMode.EXTRACT) ? PipeSideMode.CONNECTED : PipeSideMode.EXTRACT);
    }

    public int getRedstoneMode(EnumFacing side) {
        return redstoneModes[side.getIndex()];
    }

    public void setRedstoneMode(EnumFacing side, int mode) {
        redstoneModes[side.getIndex()] = mode % 4;
        syncToClient();
    }

    public void cycleRedstoneMode(EnumFacing side) {
        setRedstoneMode(side, (getRedstoneMode(side) + 1) % 4);
    }

    public ItemStackHandler getUpgradeHandler(EnumFacing side) {
        return upgradeSlots[side.getIndex()];
    }

    public ItemStackHandler getFilterHandler(EnumFacing side) {
        return filterSlots[side.getIndex()];
    }

    public ItemPipeUpgrade.Tier getUpgradeTier(EnumFacing side) {
        ItemStack stack = upgradeSlots[side.getIndex()].getStackInSlot(0);
        if (stack.getItem() instanceof ItemPipeUpgrade) {
            return ((ItemPipeUpgrade) stack.getItem()).getTier();
        }
        return ItemPipeUpgrade.Tier.NONE;
    }

    private boolean canOperateRedstone(EnumFacing side) {
        int mode = getRedstoneMode(side);
        if (mode == 3) return false;
        if (mode == 0) return true;

        boolean powered = world.isBlockPowered(pos);
        if (mode == 1) return powered;
        if (mode == 2) return !powered;
        return true;
    }

    private boolean matchesFilter(EnumFacing side, ItemStack candidate) {
        ItemStack filterItem = filterSlots[side.getIndex()].getStackInSlot(0);
        if (filterItem.isEmpty()) {
            return true;
        }
        return filterItem.isItemEqual(candidate);
    }

    @Override
    public void update() {
        if (world == null || world.isRemote) return;
        IBlockState state = world.getBlockState(pos);
        if (!(state.getBlock() instanceof BlockPipe)) return;

        PipeType type = ((BlockPipe) state.getBlock()).getPipeType();
        tickCounter++;

        for (EnumFacing side : EnumFacing.VALUES) {
            if (getSideMode(side) != PipeSideMode.EXTRACT) continue;
            if (!canOperateRedstone(side)) continue;

            ItemPipeUpgrade.Tier tier = getUpgradeTier(side);
            if (type == PipeType.ITEM && (tickCounter % tier.itemInterval != 0)) {
                continue;
            }

            BlockPos sourcePos = pos.offset(side);
            TileEntity sourceTE = world.getTileEntity(sourcePos);
            if (!type.canConnectTo(sourceTE, side)) continue;

            List<Destination> destinations = PipeNetworkScanner.findDestinations(world, pos, type, sourcePos);
            if (destinations.isEmpty()) continue;

            switch (type) {
                case ITEM:
                    transferItem(side, sourceTE, side.getOpposite(), destinations, tier.itemAmount);
                    break;
                case FLUID:
                    transferFluid(sourceTE, side.getOpposite(), destinations, tier.fluidRate);
                    break;
                case ENERGY:
                    transferEnergy(sourceTE, side.getOpposite(), destinations, tier.energyRate);
                    break;
            }
        }
    }

    private void transferItem(EnumFacing extractSide, TileEntity sourceTE, EnumFacing sourceFace, List<Destination> dests, int maxItems) {
        IItemHandler source = sourceTE.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, sourceFace);
        if (source == null) return;

        for (int slot = 0; slot < source.getSlots(); slot++) {
            ItemStack simulated = source.extractItem(slot, maxItems, true);
            if (simulated.isEmpty() || !matchesFilter(extractSide, simulated)) continue;

            for (Destination dest : dests) {
                IItemHandler target = dest.tileEntity.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, dest.targetFace);
                if (target == null) continue;

                ItemStack remainder = ItemHandlerHelper.insertItemStacked(target, simulated, false);
                int moved = simulated.getCount() - remainder.getCount();
                if (moved > 0) {
                    source.extractItem(slot, moved, false);
                    return;
                }
            }
        }
    }

    private void transferFluid(TileEntity sourceTE, EnumFacing sourceFace, List<Destination> dests, int maxMb) {
        IFluidHandler source = sourceTE.getCapability(CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY, sourceFace);
        if (source == null) return;

        FluidStack drained = source.drain(maxMb, false);
        if (drained == null || drained.amount <= 0) return;

        for (Destination dest : dests) {
            IFluidHandler target = dest.tileEntity.getCapability(CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY, dest.targetFace);
            if (target == null) continue;

            int filled = target.fill(drained, true);
            if (filled > 0) {
                source.drain(filled, true);
                return;
            }
        }
    }

    private void transferEnergy(TileEntity sourceTE, EnumFacing sourceFace, List<Destination> dests, int maxFe) {
        IEnergyStorage source = sourceTE.getCapability(CapabilityEnergy.ENERGY, sourceFace);
        if (source == null || !source.canExtract()) return;

        int available = source.extractEnergy(maxFe, true);
        if (available <= 0) return;

        for (Destination dest : dests) {
            IEnergyStorage target = dest.tileEntity.getCapability(CapabilityEnergy.ENERGY, dest.targetFace);
            if (target == null || !target.canReceive()) continue;

            int accepted = target.receiveEnergy(available, false);
            if (accepted > 0) {
                source.extractEnergy(accepted, false);
                available -= accepted;
                if (available <= 0) return;
            }
        }
    }

    private void syncToClient() {
        markDirty();
        if (world != null && !world.isRemote) {
            IBlockState state = world.getBlockState(pos);
            world.notifyBlockUpdate(pos, state, state, 3);
        }
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound compound) {
        super.writeToNBT(compound);
        for (int i = 0; i < 6; i++) {
            compound.setInteger("side_" + i, sideModes[i].ordinal());
            compound.setInteger("rs_" + i, redstoneModes[i]);
            compound.setTag("upg_" + i, upgradeSlots[i].serializeNBT());
            compound.setTag("flt_" + i, filterSlots[i].serializeNBT());
        }
        return compound;
    }

    @Override
    public void readFromNBT(NBTTagCompound compound) {
        super.readFromNBT(compound);
        for (int i = 0; i < 6; i++) {
            int ord = compound.getInteger("side_" + i);
            if (ord >= 0 && ord < PipeSideMode.values().length) {
                sideModes[i] = PipeSideMode.values()[ord];
            }
            redstoneModes[i] = compound.getInteger("rs_" + i);
            if (compound.hasKey("upg_" + i)) {
                upgradeSlots[i].deserializeNBT(compound.getCompoundTag("upg_" + i));
            }
            if (compound.hasKey("flt_" + i)) {
                filterSlots[i].deserializeNBT(compound.getCompoundTag("flt_" + i));
            }
        }
    }

    @Override
    public NBTTagCompound getUpdateTag() {
        return writeToNBT(new NBTTagCompound());
    }

    @Nullable
    @Override
    public SPacketUpdateTileEntity getUpdatePacket() {
        return new SPacketUpdateTileEntity(pos, 1, getUpdateTag());
    }

    @Override
    public void onDataPacket(NetworkManager net, SPacketUpdateTileEntity pkt) {
        readFromNBT(pkt.getNbtCompound());
        if (world != null) {
            world.markBlockRangeForRenderUpdate(pos, pos);
        }
    }
}
