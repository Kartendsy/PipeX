package wni.kart.pipex;

import net.minecraft.block.Block;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.registry.GameRegistry;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import wni.kart.pipex.block.BlockPipe;
import wni.kart.pipex.item.ItemPipeUpgrade;
import wni.kart.pipex.item.ItemWrench;
import wni.kart.pipex.pipe.PipeType;
import wni.kart.pipex.tile.TileEntityPipe;

@Mod.EventBusSubscriber(modid = PipeXMod.MODID)
public class PipeXRegistry {

    public static final BlockPipe ITEM_PIPE   = new BlockPipe(PipeType.ITEM);
    public static final BlockPipe FLUID_PIPE  = new BlockPipe(PipeType.FLUID);
    public static final BlockPipe ENERGY_PIPE = new BlockPipe(PipeType.ENERGY);

    public static final ItemWrench WRENCH = new ItemWrench();
    public static final ItemPipeUpgrade UPGRADE_BASIC    = new ItemPipeUpgrade("upgrade_basic", ItemPipeUpgrade.Tier.BASIC);
    public static final ItemPipeUpgrade UPGRADE_IMPROVED = new ItemPipeUpgrade("upgrade_improved", ItemPipeUpgrade.Tier.IMPROVED);
    public static final ItemPipeUpgrade UPGRADE_ADVANCED = new ItemPipeUpgrade("upgrade_advanced", ItemPipeUpgrade.Tier.ADVANCED);

    @SubscribeEvent
    public static void registerBlocks(RegistryEvent.Register<Block> event) {
        event.getRegistry().registerAll(ITEM_PIPE, FLUID_PIPE, ENERGY_PIPE);
        GameRegistry.registerTileEntity(TileEntityPipe.class, new ResourceLocation(PipeXMod.MODID, "pipe_te"));
    }

    @SubscribeEvent
    public static void registerItems(RegistryEvent.Register<Item> event) {
        event.getRegistry().registerAll(
            itemBlock(ITEM_PIPE),
            itemBlock(FLUID_PIPE),
            itemBlock(ENERGY_PIPE),
            WRENCH,
            UPGRADE_BASIC,
            UPGRADE_IMPROVED,
            UPGRADE_ADVANCED
        );
    }

    @SideOnly(Side.CLIENT)
    @SubscribeEvent
    public static void registerModels(ModelRegistryEvent event) {
        registerModel(Item.getItemFromBlock(ITEM_PIPE));
        registerModel(Item.getItemFromBlock(FLUID_PIPE));
        registerModel(Item.getItemFromBlock(ENERGY_PIPE));
        registerModel(WRENCH);
        registerModel(UPGRADE_BASIC);
        registerModel(UPGRADE_IMPROVED);
        registerModel(UPGRADE_ADVANCED);
    }

    private static Item itemBlock(Block block) {
        return new ItemBlock(block).setRegistryName(block.getRegistryName());
    }

    @SideOnly(Side.CLIENT)
    private static void registerModel(Item item) {
        if (item.getRegistryName() != null) {
            ModelLoader.setCustomModelResourceLocation(item, 0, new ModelResourceLocation(item.getRegistryName(), "inventory"));
        }
    }
}
