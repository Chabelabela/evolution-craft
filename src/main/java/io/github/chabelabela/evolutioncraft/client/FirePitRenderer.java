package io.github.chabelabela.evolutioncraft.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.chabelabela.evolutioncraft.EvolutionCraft;
import io.github.chabelabela.evolutioncraft.fire.FirePit;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.registries.RegisterEvent;
import org.jspecify.annotations.Nullable;

/** Draws the food on the stones of a fire pit. Everything else about it is an ordinary model. */
@EventBusSubscriber(modid = EvolutionCraft.ID, value = Dist.CLIENT)
final class FirePitRenderer implements BlockEntityRenderer<FirePit, FirePitRenderer.State> {
    private static final float SIZE = 0.35F;
    private final ItemModelResolver models;

    private FirePitRenderer(BlockEntityRendererProvider.Context context) {
        this.models = context.itemModelResolver();
    }

    @SubscribeEvent
    static void register(RegisterEvent event) {
        BlockEntityRendererProvider<FirePit, State> provider = FirePitRenderer::new;
        event.register(ClientRegistries.BLOCK_ENTITY_RENDERER, EvolutionCraft.id("fire_pit"), () -> provider);
    }

    static final class State extends BlockEntityRenderState {
        private List<ItemStackRenderState> food = List.of();
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(FirePit pit, State state, float partialTicks, Vec3 camera, ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(pit, state, partialTicks, camera, breakProgress);
        state.food = new ArrayList<>();
        for (int place = 0; place < FirePit.PLACES; place++) {
            ItemStackRenderState item = new ItemStackRenderState();
            this.models.updateForTopItem(item, pit.food().get(place), ItemDisplayContext.FIXED, pit.getLevel(), null, place);
            state.food.add(item);
        }
    }

    @Override
    public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        for (int place = 0; place < state.food.size(); place++) {
            if (!state.food.get(place).isEmpty()) {
                poseStack.pushPose();
                poseStack.translate(0.5 + FirePit.foodX(place), FirePit.FOOD_UP, 0.5 + FirePit.foodZ(place));
                poseStack.rotateDegrees(Axis.YP, 90 * place + 20);
                poseStack.rotateDegrees(Axis.XP, 90);
                poseStack.scale(SIZE, SIZE, SIZE);
                state.food.get(place).submit(poseStack, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
                poseStack.popPose();
            }
        }
    }
}
