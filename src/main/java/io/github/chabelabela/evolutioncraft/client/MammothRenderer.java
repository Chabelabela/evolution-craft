package io.github.chabelabela.evolutioncraft.client;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.chabelabela.evolutioncraft.EvolutionCraft;
import io.github.chabelabela.evolutioncraft.animals.Mammoth;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

/** Draws a mammoth. */
@EventBusSubscriber(modid = EvolutionCraft.ID, value = Dist.CLIENT)
final class MammothRenderer extends MobRenderer<Mammoth, MammothRenderer.State, MammothModel> {
    private static final Identifier TEXTURE = EvolutionCraft.id("textures/entity/mammoth.png");

    private MammothRenderer(EntityRendererProvider.Context context) {
        super(context, new MammothModel(context.bakeLayer(MammothModel.LAYER)), 1.4F);
    }

    @SubscribeEvent
    static void register(RegisterEvent event) {
        EntityRendererProvider<Mammoth> provider = MammothRenderer::new;
        event.register(ClientRegistries.ENTITY_RENDERER, EvolutionCraft.id("mammoth"), () -> provider);
    }

    @SubscribeEvent
    static void register(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(MammothModel.LAYER, MammothModel::create);
    }

    static final class State extends LivingEntityRenderState {
        float raised;
        float lowered;
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(Mammoth mammoth, State state, float partialTicks) {
        super.extractRenderState(mammoth, state, partialTicks);
        state.raised = mammoth.raised(partialTicks);
        state.lowered = mammoth.lowered(partialTicks);
    }

    /** A young one only comes from a command. */
    @Override
    protected void scale(State state, PoseStack poseStack) {
        poseStack.scale(state.ageScale, state.ageScale, state.ageScale);
    }

    @Override
    public Identifier getTextureLocation(State state) {
        return TEXTURE;
    }
}
