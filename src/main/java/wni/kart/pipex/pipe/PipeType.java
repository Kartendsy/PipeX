package wni.kart.pipex.pipe;

import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.energy.CapabilityEnergy;
import net.minecraftforge.fluids.capability.CapabilityFluidHandler;
import net.minecraftforge.items.CapabilityItemHandler;

public enum PipeType {
    ITEM("item_pipe", CapabilityItemHandler.ITEM_HANDLER_CAPABILITY),
    FLUID("fluid_pipe", CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY),
    ENERGY("energy_pipe", CapabilityEnergy.ENERGY);

    private final String registryName;
    private final Capability<?> capability;

    PipeType(String registryName, Capability<?> capability) {
        this.registryName = registryName;
        this.capability = capability;
    }

    public String getRegistryName() {
        return registryName;
    }

    public Capability<?> getCapability() {
        return capability;
    }

    public boolean canConnectTo(TileEntity te, EnumFacing side) {
        return te != null && te.hasCapability(this.capability, side.getOpposite());
    }
}
