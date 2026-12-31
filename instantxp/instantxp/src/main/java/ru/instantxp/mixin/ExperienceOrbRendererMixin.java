package ru.instantxp.mixin;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.entity.ExperienceOrbRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import ru.instantxp.XpColor;

/** Подменяет цвет сферы опыта, сохраняя ванильное мерцание. */
@Mixin(ExperienceOrbRenderer.class)
public class ExperienceOrbRendererMixin {
    @Redirect(method = "vertex", at = @At(value = "INVOKE",
            target = "Lcom/mojang/blaze3d/vertex/VertexConsumer;setColor(IIII)Lcom/mojang/blaze3d/vertex/VertexConsumer;"))
    private static VertexConsumer instantxp$color(VertexConsumer buffer, int red, int green, int blue, int alpha) {
        // red у ванили плавно меняется 0..255 — используем это как волну мерцания
        float pulse = Math.max(0, Math.min(255, red)) / 255.0f * 0.35f;
        return buffer.setColor(mix(XpColor.red, pulse), mix(XpColor.green, pulse), mix(XpColor.blue, pulse), alpha);
    }

    private static int mix(int channel, float pulse) {
        return (int) (channel + (255 - channel) * pulse);
    }
}
