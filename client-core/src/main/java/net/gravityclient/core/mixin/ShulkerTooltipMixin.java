package net.gravityclient.core.mixin;

import net.gravityclient.core.ClientCoreMod;
import net.gravityclient.core.feature.ShulkerPreview;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Optional;

@Mixin(ItemStack.class)
public class ShulkerTooltipMixin {
    @Inject(method = "getTooltipImage", at = @At("HEAD"), cancellable = true)
    private void gravity$preview(CallbackInfoReturnable<Optional<TooltipComponent>> info) {
        if (!ClientCoreMod.enabled("Shulker Preview")) {
            return;
        }
        ItemContainerContents contents = ((ItemStack) (Object) this).get(DataComponents.CONTAINER);
        if (contents != null && contents.nonEmptyItemCopyStream().findAny().isPresent()) {
            info.setReturnValue(Optional.of(
                new ShulkerPreview.Contents(contents.nonEmptyItemCopyStream().toList())));
        }
    }
}
