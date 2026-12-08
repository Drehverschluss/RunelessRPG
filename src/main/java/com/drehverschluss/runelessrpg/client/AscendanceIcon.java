package com.drehverschluss.runelessrpg.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.EffectRenderingInventoryScreen;
import net.minecraft.world.effect.MobEffectInstance;
import net.neoforged.neoforge.client.extensions.common.IClientMobEffectExtensions;

/**
 * Icon of the effect {@code runelessrpg:ascendance}: the 16×16 amulet at its own size with the number of charges. In the
 * HUD it does not blink all the time like other effects below 10 seconds, only in its last second.
 */
public final class AscendanceIcon implements IClientMobEffectExtensions {
    private static final int SIZE = 16;
    private static final int LAST_SECOND = 20;

    @Override
    public boolean renderGuiIcon(MobEffectInstance instance, Gui gui, GuiGraphics graphics, int x, int y, float z, float alpha) {
        boolean dim = instance.endsWithin(LAST_SECOND) && instance.getDuration() / 4 % 2 == 0;
        graphics.setColor(1.0F, 1.0F, 1.0F, dim ? 0.4F : 1.0F);
        graphics.blit(x + 4, y + 4, 0, SIZE, SIZE, Minecraft.getInstance().getMobEffectTextures().get(instance.getEffect()));
        graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
        String charges = String.valueOf(instance.getAmplifier() + 1);
        Font font = gui.getFont();
        graphics.drawString(font, charges, x + 21 - font.width(charges), y + 12, 0xFFFFFF, true);
        return true;
    }

    @Override
    public boolean renderInventoryIcon(MobEffectInstance instance, EffectRenderingInventoryScreen<?> screen, GuiGraphics graphics, int x, int y, int blitOffset) {
        // like vanilla: the 18×18 icon sits 7 pixels below the top of the entry
        graphics.blit(x + 7, y + 8, blitOffset, SIZE, SIZE, Minecraft.getInstance().getMobEffectTextures().get(instance.getEffect()));
        return true;
    }
}
