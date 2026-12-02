package wni.kart.pipex.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.inventory.IInventory;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import wni.kart.pipex.PipeXMod;
import wni.kart.pipex.tile.TileEntityPipe;

import java.io.IOException;

public class GuiPipeExtract extends GuiContainer {

    private static final ResourceLocation GUI_TEX =
        new ResourceLocation(PipeXMod.MODID, "textures/gui/extract.png");

    private static final String[] REDSTONE_LABELS = {
        "Redstone: Always On",
        "Redstone: High",
        "Redstone: Low",
        "Redstone: Disabled"
    };

    private final TileEntityPipe pipe;
    private final EnumFacing side;

    public GuiPipeExtract(IInventory playerInv, TileEntityPipe pipe, EnumFacing side) {
        super(new ContainerPipeExtract(playerInv, pipe, side));
        this.pipe = pipe;
        this.side = side;
        this.xSize = 176;
        this.ySize = 134;
    }

    @Override
    public void initGui() {
        super.initGui();
        this.addButton(new RedstoneModeButton(0, guiLeft + 148, guiTop + 17));
    }

    @Override
    protected void actionPerformed(GuiButton button) throws IOException {
        if (button.id == 0) {
            pipe.cycleRedstoneMode(side);
            PipeXMod.NETWORK.sendToServer(new PacketCycleRedstone(pipe.getPos(), side));
        }
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        this.drawDefaultBackground();
        super.drawScreen(mouseX, mouseY, partialTicks);
        this.renderHoveredToolTip(mouseX, mouseY);

        if (mouseX >= guiLeft + 148 && mouseX < guiLeft + 164 && mouseY >= guiTop + 17 && mouseY < guiTop + 33) {
            this.drawHoveringText(REDSTONE_LABELS[pipe.getRedstoneMode(side)], mouseX, mouseY);
        }
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        this.mc.getTextureManager().bindTexture(GUI_TEX);
        this.drawTexturedModalRect(guiLeft, guiTop, 0, 0, xSize, ySize);
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
        this.fontRenderer.drawString("Extract (" + side.getName().toUpperCase() + ")", 8, 6, 0x404040);
    }

    private class RedstoneModeButton extends GuiButton {
        public RedstoneModeButton(int id, int x, int y) {
            super(id, x, y, 16, 16, "");
        }

        @Override
        public void drawButton(Minecraft mc, int mouseX, int mouseY, float partialTicks) {
            if (!this.visible) return;
            mc.getTextureManager().bindTexture(GUI_TEX);
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            int modeIndex = pipe.getRedstoneMode(side);
            this.drawTexturedModalRect(this.x, this.y, 176 + (modeIndex * 16), 0, 16, 16);
        }
    }
}
