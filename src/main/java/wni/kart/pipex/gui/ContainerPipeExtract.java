package wni.kart.pipex.gui;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraftforge.items.SlotItemHandler;
import wni.kart.pipex.item.ItemPipeUpgrade;
import wni.kart.pipex.tile.TileEntityPipe;

import javax.annotation.Nonnull;

public class ContainerPipeExtract extends Container {

    private final TileEntityPipe pipe;
    private final EnumFacing side;

    public ContainerPipeExtract(IInventory playerInv, TileEntityPipe pipe, EnumFacing side) {
        this.pipe = pipe;
        this.side = side;

        this.addSlotToContainer(new SlotItemHandler(pipe.getUpgradeHandler(side), 0, 9, 19) {
            @Override
            public boolean isItemValid(@Nonnull ItemStack stack) {
                return stack.getItem() instanceof ItemPipeUpgrade;
            }
        });

        this.addSlotToContainer(new SlotItemHandler(pipe.getFilterHandler(side), 0, 41, 19) {
            @Override
            public boolean isItemValid(@Nonnull ItemStack stack) {
                return !(stack.getItem() instanceof ItemPipeUpgrade);
            }

            @Override
            public int getSlotStackLimit() {
                return 1;
            }
        });

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlotToContainer(new Slot(playerInv, col + row * 9 + 9, 8 + col * 18, 52 + row * 18));
            }
        }

        for (int col = 0; col < 9; col++) {
            this.addSlotToContainer(new Slot(playerInv, col, 8 + col * 18, 110));
        }
    }

    @Override
    public boolean canInteractWith(EntityPlayer playerIn) {
        return playerIn.getDistanceSq(pipe.getPos()) <= 64.0D;
    }

    @Override
    public ItemStack transferStackInSlot(EntityPlayer playerIn, int index) {
        Slot slot = this.inventorySlots.get(index);
        if (slot == null || !slot.getHasStack()) return ItemStack.EMPTY;

        ItemStack stack = slot.getStack();
        ItemStack copy = stack.copy();

        if (index < 2) {
            if (!this.mergeItemStack(stack, 2, 38, true)) return ItemStack.EMPTY;
        } else {
            if (stack.getItem() instanceof ItemPipeUpgrade) {
                if (!this.mergeItemStack(stack, 0, 1, false)) return ItemStack.EMPTY;
            } else {
                if (!this.mergeItemStack(stack, 1, 2, false)) return ItemStack.EMPTY;
            }
        }

        if (stack.isEmpty()) slot.putStack(ItemStack.EMPTY);
        else slot.onSlotChanged();
        return copy;
    }
}
