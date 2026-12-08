package peek.mixin;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import peek.Main;

@Mixin(SlotWidget.class)
public class SlotWidgetMixin {
    @Shadow
    @Final
    private Slot slot;

    @Inject(method = "extractTooltipForNextRenderPass", at = @At(value = "INVOKE", target = "updateTooltip", shift = At.Shift.AFTER), cancellable = true)
    protected void extractTooltipForNextRenderPass(final GuiGraphicsExtractor graphics, CallbackInfo info) {
        if (slot.getItem().is(ItemTags.SHULKER_BOXES) || (slot.getItem().getItem() == Items.ENDER_CHEST && Main.echestWasOpened)) info.cancel();
    }

}
