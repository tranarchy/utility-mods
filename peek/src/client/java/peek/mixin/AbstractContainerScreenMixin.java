package peek.mixin;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.component.DataComponents;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemContainerContents;
import org.joml.Matrix3x2fStack;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import peek.Main;
import peek.util.PeekScreen;
import peek.util.RenderGUI;

import java.util.List;

@Mixin(AbstractContainerScreen.class)
public abstract class AbstractContainerScreenMixin {
    @Shadow
    protected abstract @Nullable SlotWidget getHoveredSlot();

    @Inject(at = @At("TAIL"), method = "extractContents")
    //protected void extractTooltip(GuiGraphicsExtractor guiGraphics, int x, int y, CallbackInfo info) {
    public void extractContents(final GuiGraphicsExtractor graphics, CallbackInfo info) {
        if (getHoveredSlot() == null)
            return;

        int x = (int)Main.mc.mouseHandler.getScaledXPos(Main.mc.getWindow());
        int y = (int)Main.mc.mouseHandler.getScaledYPos(Main.mc.getWindow());


        ItemStack focusedStack = getHoveredSlot().slot().getItem();

        final int SLOT_WIDTH = 18;
        final int MAX_WIDTH = SLOT_WIDTH * 9;

        final int FOREGROUND_COLOR = 0xFF626282;
        final int BACKGROUND_COLOR = 0xC810101A;
        final int BORDER_COLOR = 0xFF10101A;

        if (focusedStack.is(ItemTags.SHULKER_BOXES) || (focusedStack.getItem() == Items.ENDER_CHEST && Main.echestWasOpened)) {

            Minecraft mc = Minecraft.getInstance();

            List<ItemStack> itemsToPeek;

            if (focusedStack.getItem() == Items.ENDER_CHEST) {
                itemsToPeek = Main.enderChestItems;
            } else {
                ItemContainerContents shulkerContainer = focusedStack.getComponents().get(DataComponents.CONTAINER);
                itemsToPeek = shulkerContainer.itemCopies().toList();
            }

            if (InputConstants.isKeyDown(InputConstants.KEY_LALT)) {
                SimpleContainer peekInventory = new SimpleContainer(9 * 3);

                for (int i = 0; i < itemsToPeek.size(); i++) {
                    peekInventory.setItem(i, itemsToPeek.get(i));
                }

                mc.gui.setScreen(new PeekScreen(focusedStack.getHoverName(), peekInventory));
            }

            int posX = x + (SLOT_WIDTH / 2);
            int posY = y;

            int itemIndex = 0;

            Font textRenderer = mc.font;

            ItemStack shulkerItem;

            Matrix3x2fStack matrix3fStack = graphics.pose().pushMatrix();

            graphics.pose().translate(0.0F, 0.0F, matrix3fStack.identity());

            graphics.fill(posX, posY, posX + MAX_WIDTH, posY + textRenderer.lineHeight + 4, BACKGROUND_COLOR);
            RenderGUI.drawBorder(graphics, posX, posY, MAX_WIDTH, textRenderer.lineHeight + 4, BORDER_COLOR);
            graphics.text(textRenderer, focusedStack.getHoverName(), posX + 3, posY + 3, FOREGROUND_COLOR, true);

            posY += textRenderer.lineHeight + 4;

            for (int i = 0; i < 3; i++) {
                for (int j = 0; j < 9; j++) {

                    shulkerItem = itemsToPeek.size() > itemIndex ? itemsToPeek.get(itemIndex) : ItemStack.EMPTY;
                    int stackCount = shulkerItem.getCount();

                    graphics.fill(posX, posY, posX + SLOT_WIDTH, posY + SLOT_WIDTH, BACKGROUND_COLOR);
                    RenderGUI.drawBorder(graphics, posX, posY, SLOT_WIDTH, SLOT_WIDTH, BORDER_COLOR);

                    graphics.item(shulkerItem, posX + 1, posY + 1);
                    graphics.itemDecorations(textRenderer, shulkerItem, posX + 1, posY + 1, stackCount > 1 ? String.valueOf(stackCount) : "");

                    posX += SLOT_WIDTH;
                    itemIndex++;
                }

                posX = x + (SLOT_WIDTH / 2);
                posY += SLOT_WIDTH;
            }

            matrix3fStack.popMatrix();
        }
    }
}
