package io.github.chabelabela.evolutioncraft.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.chabelabela.evolutioncraft.EvolutionCraft;
import io.github.chabelabela.evolutioncraft.animals.AnimalBody;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntitySpawnRequest;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.registries.RegisterEvent;
import org.jspecify.annotations.Nullable;

/** Draws the animal itself, lying on its side. Without its hide it's red, and the more has been cut off, the thinner it is. */
@EventBusSubscriber(modid = EvolutionCraft.ID, value = Dist.CLIENT)
final class BodyRenderer extends EntityRenderer<AnimalBody, BodyRenderer.State> {
    private static final float THINNEST = 0.35F;
    /** An animal that isn't in the world, only here to be drawn. */
    private final Map<AnimalBody, LivingEntity> animals = new WeakHashMap<>();

    private BodyRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @SubscribeEvent
    static void register(RegisterEvent event) {
        EntityRendererProvider<AnimalBody> provider = BodyRenderer::new;
        event.register(ClientRegistries.ENTITY_RENDERER, EvolutionCraft.id("animal_body"), () -> provider);
    }

    static final class State extends EntityRenderState {
        private @Nullable LivingEntityRenderState animal;
        private float height;
        private float yRot;
        /** From 0, still standing, to 1. */
        private float lying;
        private float thickness;
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    private @Nullable LivingEntity animalOf(AnimalBody body) {
        return this.animals.computeIfAbsent(body, _ ->
                EntityType.loadEntityRecursive(body.animal().copy(), body.level(), new EntitySpawnRequest(EntitySpawnReason.LOAD, true), BodyRenderer::giveNumber) instanceof LivingEntity animal ? animal : null);
    }

    /** Minecraft gives everything in the world a number, and doesn't draw anything without one. This is the one it uses for the animal in a spawner. */
    private static Entity giveNumber(Entity animal) {
        animal.setId(-1);
        return animal;
    }

    @Override
    public void extractRenderState(AnimalBody body, State state, float partialTicks) {
        super.extractRenderState(body, state, partialTicks);
        LivingEntity animal = this.animalOf(body);
        state.animal = null;
        if (animal == null) {
            return;
        }
        animal.snapTo(body.position(), 0, 0); // it's as bright as the place where it lies
        animal.setYBodyRot(0);
        animal.setYHeadRot(0);
        animal.setOldPosAndRot();
        animal.yBodyRotO = 0;
        animal.yHeadRotO = 0;
        if (animal instanceof Sheep sheep) {
            sheep.setSheared(!body.hasHide());
        }
        if (this.entityRenderDispatcher.extractEntity((Entity) animal, partialTicks) instanceof LivingEntityRenderState drawn) {
            drawn.hasRedOverlay = !body.hasHide();
            drawn.nameTag = null;
            drawn.ageInTicks = 0;
            drawn.shadowPieces.clear();
            state.animal = drawn;
        }
        state.height = animal.getBbHeight();
        state.yRot = body.getYRot(partialTicks);
        state.lying = Mth.square(Math.min(1, (body.tickCount + partialTicks) / AnimalBody.FALLING));
        state.thickness = Mth.lerp(body.left(), THINNEST, 1);
    }

    @Override
    public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        if (state.animal != null) {
            poseStack.pushPose();
            // It turns around its own middle, which sinks from half its height to half its thickness
            poseStack.translate(0, Mth.lerp(state.lying, state.height, state.boundingBoxHeight * state.thickness) / 2, 0);
            poseStack.rotateDegrees(Axis.YP, -state.yRot);
            poseStack.rotateDegrees(Axis.ZP, 90 * state.lying);
            poseStack.scale(state.thickness, 1, 1);
            poseStack.translate(0, -state.height / 2, 0);
            this.entityRenderDispatcher.getRenderer(state.animal).submit(state.animal, poseStack, collector, camera);
            poseStack.popPose();
        }
        super.submit(state, poseStack, collector, camera);
    }
}
