package wni.kart.pipex.item;

import net.minecraft.item.Item;
import wni.kart.pipex.PipeXMod;

public class ItemPipeUpgrade extends Item {

    public enum Tier {
        NONE(0, 10, 2, 50, 250),
        BASIC(1, 5, 4, 200, 1000),
        IMPROVED(2, 2, 16, 1000, 8000),
        ADVANCED(3, 1, 64, 4000, 32000);

        public final int level;
        public final int itemInterval;
        public final int itemAmount;
        public final int fluidRate;
        public final int energyRate;

        Tier(int level, int itemInterval, int itemAmount, int fluidRate, int energyRate) {
            this.level = level;
            this.itemInterval = itemInterval;
            this.itemAmount = itemAmount;
            this.fluidRate = fluidRate;
            this.energyRate = energyRate;
        }
    }

    private final Tier tier;

    public ItemPipeUpgrade(String name, Tier tier) {
        this.tier = tier;
        setRegistryName(PipeXMod.MODID, name);
        setTranslationKey(PipeXMod.MODID + "." + name);
        setCreativeTab(PipeXMod.TAB);
        setMaxStackSize(16);
    }

    public Tier getTier() {
        return tier;
    }
}
