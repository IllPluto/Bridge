package com.compat.introbridge.client.mixin;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.util.math.MathHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TitleScreen.class)
public class TitleScreenTransitionMixin {
    @Unique
    private long introbridge$startTime = -1L;

    @Unique
    private static final long DURATION_MS = 1200L; // 1.2s smooth fade/zoom

    @Inject(method = "render", at = @At("TAIL"))
    private void introbridge$renderTransition(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        if (introbridge$startTime == -1L) {
            introbridge$startTime = System.currentTimeMillis();
        }

        long elapsed = System.currentTimeMillis() - introbridge$startTime;
        if (elapsed >= DURATION_MS) {
            return;
        }

        float progress = (float) elapsed / (float) DURATION_MS;
        float alpha = 1.0F - (progress * progress);
        int width = context.getScaledWindowWidth();
        int height = context.getScaledWindowHeight();

        context.getMatrices().push();
        float scale = 1.0F + (progress * 0.08F);
        context.getMatrices().translate(width / 2.0F, height / 2.0F, 0.0F);
        context.getMatrices().scale(scale, scale, 1.0F);
        context.getMatrices().translate(-width / 2.0F, -height / 2.0F, 0.0F);

        int color = ((int) (MathHelper.clamp(alpha, 0.0F, 1.0F) * 255.0F) << 24);
        context.fill(0, 0, width, height, color);

        context.getMatrices().pop();
    }
}
