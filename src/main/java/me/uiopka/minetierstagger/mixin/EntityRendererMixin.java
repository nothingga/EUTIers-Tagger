package me.uiopka.minetierstagger.mixin;

import me.uiopka.minetierstagger.TierProvider;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityRenderer.class)
public abstract class EntityRendererMixin {

    @Shadow
    protected abstract void renderLabelIfPresent(EntityRenderState state, Text text, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light);

    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void onRender(EntityRenderState state, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light, CallbackInfo ci) {
        if (state instanceof PlayerEntityRenderState playerState) {
            Text originalText = playerState.displayName;
            if (originalText == null) return;

            String rawContent = originalText.getString();

            // 1. Извлекаем ник
            String clean = rawContent.replaceAll("(?i)§[0-9A-FK-ORX]", "").trim();
            String[] parts = clean.split("\\s+");
            String target = parts[parts.length - 1].replaceAll("[^a-zA-Z0-9_]", "");

            if (target.isEmpty()) return;

            // 2. Получаем тир
            String tier = TierProvider.getTier(target);

            if (tier != null && !tier.equalsIgnoreCase("None")) {
                String color = switch (tier.replaceAll("[^1-5]", "")) {
                    case "1" -> "§6"; case "2" -> "§f"; case "3" -> "§c";
                    case "4" -> "§a"; case "5" -> "§8"; default -> "§f";
                };
                if (tier.contains("HT")) color += "§l";

                // Проверка на наличие серверного тира (HT/LT + цифра)
                boolean hasServerTier = rawContent.matches(".*(?i)(LT|HT)[1-5].*");

                if (hasServerTier) {
                    // ЕСЛИ ТИР УЖЕ ЕСТЬ (Второй скрин)
                    matrices.push();

                    // Фикс: Вместо state.height берем базу 2.1F.
                    // Это чуть выше головы, но ниже "космоса".
                    float fixedHeight = 0.5F;
                    if (playerState.sneaking) fixedHeight -= 0.3F;

                    // Сдвигаем по Y относительно ника (стандартный ник на 0, мы на +0.5)
                    matrices.translate(0.0D, fixedHeight, 0.0D);

                    // Добавляем точки или стрелочки, чтобы отличить наш тир от серверного
                    this.renderLabelIfPresent(state, Text.literal("§7• " + color + tier + " §7•"), matrices, vertexConsumers, light);
                    matrices.pop();
                } else {
                    // ЕСЛИ НИК ЧИСТЫЙ (Первый скрин, но в нике)
                    // Теперь точно вставляем в ник, чтобы не улетало вверх
                    MutableText newDisplayName = Text.literal(color + tier + " §r").append(originalText);
                    this.renderLabelIfPresent(state, newDisplayName, matrices, vertexConsumers, light);
                    ci.cancel();
                }
            }
        }
    }
}