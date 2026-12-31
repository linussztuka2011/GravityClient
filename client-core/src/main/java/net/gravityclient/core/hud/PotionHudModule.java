package net.gravityclient.core.hud;

import net.gravityclient.core.config.ClientCoreConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffectUtil;

import java.util.ArrayList;
import java.util.List;

/** Names, levels and remaining time of the player's active effects. */
public class PotionHudModule implements HudModule {
    @Override
    public String moduleName() {
        return "Potion Effects";
    }

    @Override
    public HudAnchor anchor() {
        return HudAnchor.BOTTOM_RIGHT;
    }

    @Override
    public void render(GuiGraphicsExtractor context, Minecraft client, ClientCoreConfig config, HudLayout layout) {
        if (client.player == null || client.level == null) {
            return;
        }
        float tickRate = client.level.tickRateManager().tickrate();
        List<String> lines = new ArrayList<>();
        for (MobEffectInstance effect : client.player.getActiveEffects()) {
            String name = effect.getEffect().value().getDisplayName().getString();
            if (effect.getAmplifier() > 0) {
                name += " " + Component.translatable("enchantment.level." + (effect.getAmplifier() + 1)).getString();
            }
            lines.add(name + "  " + MobEffectUtil.formatDuration(effect, 1.0f, tickRate).getString());
        }
        if (lines.isEmpty() && layout.isEditing()) {
            lines.add("Speed II  1:30");
        }
        HudPainter.drawLines(context, client, lines, HudStyle.forModule(config, moduleName()), anchor(), layout);
    }
}
