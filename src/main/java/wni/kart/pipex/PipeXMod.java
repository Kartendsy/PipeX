package wni.kart.pipex;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.network.IGuiHandler;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import net.minecraftforge.fml.relauncher.Side;
import wni.kart.pipex.gui.ContainerPipeExtract;
import wni.kart.pipex.gui.GuiPipeExtract;
import wni.kart.pipex.gui.PacketCycleRedstone;
import wni.kart.pipex.tile.TileEntityPipe;

import javax.annotation.Nullable;

@Mod(modid = PipeXMod.MODID, name = PipeXMod.NAME, version = PipeXMod.VERSION)
public class PipeXMod implements IGuiHandler {

    public static final String MODID = "@{MOD_ID}";
    public static final String NAME = "@{MOD_NAME}";
    public static final String VERSION = "@{VERSION}";

    @Mod.Instance(MODID)
    public static PipeXMod instance;

    public static final SimpleNetworkWrapper NETWORK = NetworkRegistry.INSTANCE.newSimpleChannel(MODID);

    public static final CreativeTabs TAB = new CreativeTabs(MODID) {
        @Override
        public ItemStack createIcon() {
            return new ItemStack(PipeXRegistry.ITEM_PIPE);
        }
    };

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        NETWORK.registerMessage(PacketCycleRedstone.Handler.class, PacketCycleRedstone.class, 0, Side.SERVER);
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        NetworkRegistry.INSTANCE.registerGuiHandler(instance, this);
    }

    @Nullable
    @Override
    public Object getServerGuiElement(int ID, EntityPlayer player, World world, int x, int y, int z) {
        TileEntity te = world.getTileEntity(new BlockPos(x, y, z));
        if (te instanceof TileEntityPipe) {
            return new ContainerPipeExtract(player.inventory, (TileEntityPipe) te, EnumFacing.byIndex(ID));
        }
        return null;
    }

    @Nullable
    @Override
    public Object getClientGuiElement(int ID, EntityPlayer player, World world, int x, int y, int z) {
        TileEntity te = world.getTileEntity(new BlockPos(x, y, z));
        if (te instanceof TileEntityPipe) {
            return new GuiPipeExtract(player.inventory, (TileEntityPipe) te, EnumFacing.byIndex(ID));
        }
        return null;
    }
}
