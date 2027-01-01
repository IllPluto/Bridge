package com.compat.introbridge.client.mixin;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.util.Mth;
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

    @Inject(method = "extractRenderState", at = @At("TAIL"))
    private void introbridge$renderTransition(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        if (introbridge$startTime == -1L) {
            introbridge$startTime = System.currentTimeMillis();
        }

        long elapsed = System.currentTimeMillis() - introbridge$startTime;
        if (elapsed >= DURATION_MS) {
            return;
        }

        float progress = (float) elapsed / (float) DURATION_MS;
        float alpha = 1.0F - (progress * progress);
        int width = graphics.guiWidth();
        int height = graphics.guiHeight();

        graphics.pose().pushMatrix();
        float scale = 1.0F + (progress * 0.08F);
        graphics.pose().translate(width / 2.0F, height / 2.0F);
        graphics.pose().scale(scale, scale);
        graphics.pose().translate(-width / 2.0F, -height / 2.0F);

        int color = ((int) (Mth.clamp(alpha, 0.0F, 1.0F) * 255.0F) << 24);
        graphics.fill(0, 0, width, height, color);

        graphics.pose().popMatrix();
    }
}

        graphics.pose().popMatrix();
    }
}
