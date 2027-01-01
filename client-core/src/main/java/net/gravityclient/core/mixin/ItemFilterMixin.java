package net.gravityclient.core.mixin;

import net.gravityclient.core.ClientCoreMod;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Locale;

/** Item Filters: do not draw dropped items whose id contains a filtered word. */
@Mixin(EntityRenderDispatcher.class)
public class ItemFilterMixin {
    @Inject(method = "shouldRender", at = @At("HEAD"), cancellable = true)
    private void gravity$filterItems(Entity entity, Frustum frustum, double x, double y, double z, float partial,
                                     CallbackInfoReturnable<Boolean> info) {
        if (!(entity instanceof ItemEntity item) || !ClientCoreMod.enabled("Item Filters")) {
            return;
        }
        String id = BuiltInRegistries.ITEM.getKey(item.getItem().getItem()).getPath();
        // Typed as "rotten flesh" or "rotten_flesh".
        if (ClientCoreMod.getConfig().moduleOptions.itemFilters.stream()
                .anyMatch(word -> id.contains(word.toLowerCase(Locale.ROOT).replace(' ', '_')))) {
            info.setReturnValue(false);
        }
    }
}
