package io.github.chabelabela.evolutioncraft.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import io.github.chabelabela.evolutioncraft.EvolutionCraft;
import io.github.chabelabela.evolutioncraft.crafting.Cells;
import io.github.chabelabela.evolutioncraft.crafting.CraftingContent;
import io.github.chabelabela.evolutioncraft.crafting.FlintCore;
import net.minecraft.client.Minecraft;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.registries.RegisterEvent;
import org.jspecify.annotations.Nullable;

/** Draws the flint on the ground. What's about to break off lights up, a finished tool glows, and an outline is drawn on top. */
@EventBusSubscriber(modid = EvolutionCraft.ID, value = Dist.CLIENT)
final class FlintCoreRenderer implements BlockEntityRenderer<FlintCore, FlintCoreRenderer.State> {
    private static final Identifier TEXTURE = EvolutionCraft.id("textures/entity/flint_core.png");
    private static final RenderType STONE = RenderTypes.entityCutout(TEXTURE);
    private static final RenderType LIGHT = RenderTypes.entityTranslucentEmissive(TEXTURE);
    private static final float TEXTURE_SIZE = 32;
    /** In pixels of the texture: how big a cell is, and where the other parts of the picture begin. */
    private static final int CELL = 2;
    private static final int BRIGHT = 16;
    private static final int CRUST = 16;
    private static final int FRESH = 20;
    private static final int WHITE = 24;
    /** In pixels of the world: how wide the line of an outline is, and how far it lies above the stone. */
    private static final double LINE = 0.3;
    private static final double ABOVE = 0.03;
    private static final int OUTLINE = 0xFFE08A3C;
    private static final int PLAIN = 0xFFFFFFFF;
    private static final int GLOW_TICKS = 40;

    @SubscribeEvent
    static void register(RegisterEvent event) {
        BlockEntityRendererProvider<FlintCore, State> provider = context -> new FlintCoreRenderer();
        event.register(ClientRegistries.BLOCK_ENTITY_RENDERER, EvolutionCraft.id("flint_core"), () -> provider);
    }

    static final class State extends BlockEntityRenderState {
        private Cells cells = Cells.NONE;
        private Cells lit = Cells.NONE;
        private Cells outline = Cells.NONE;
        private int glow;
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(FlintCore core, State state, float partialTicks, Vec3 camera, ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(core, state, partialTicks, camera, breakProgress);
        state.cells = core.cells();
        state.outline = core.outline() == null ? Cells.NONE : core.outline().cells();
        state.lit = aboutToBreak(core);
        state.glow = 0;
        if (core.finished().isPresent()) {
            double beat = Math.sin((core.getLevel().getGameTime() % GLOW_TICKS + partialTicks) * 2 * Math.PI / GLOW_TICKS);
            state.glow = ARGB.white((float) (0.5 + 0.35 * beat));
        }
    }

    /** What the next click would break off. */
    private static Cells aboutToBreak(FlintCore core) {
        Minecraft minecraft = Minecraft.getInstance();
        if (!(minecraft.hitResult instanceof BlockHitResult hit) || !hit.getBlockPos().equals(core.getBlockPos())) {
            return Cells.NONE;
        }
        Player player = minecraft.player;
        boolean emptyHandGoesFirst = player.getMainHandItem().isEmpty() && core.hasSomethingForAnEmptyHand(player);
        boolean strikes = player.getMainHandItem().is(CraftingContent.LOOSE_STONE)
                || player.getOffhandItem().is(CraftingContent.LOOSE_STONE) && !emptyHandGoesFirst;
        return strikes ? core.aim(player, hit.getLocation(), hit.getDirection()) : Cells.NONE;
    }

    @Override
    public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        poseStack.pushPose();
        poseStack.translate(FlintCore.MARGIN / 16, 0, FlintCore.MARGIN / 16);
        poseStack.scale(1 / 16F, 1 / 16F, 1 / 16F); // from here on in pixels
        collector.submitCustomGeometry(poseStack, STONE, (pose, buffer) -> {
            draw(state.cells, state.cells, false, new Quad(pose, buffer, state.lightCoords, PLAIN));
            outline(state.outline, new Quad(pose, buffer, LightCoordsUtil.FULL_BRIGHT, OUTLINE));
        });
        if (state.glow != 0 || state.lit.count() > 0) {
            collector.submitCustomGeometry(poseStack, LIGHT, (pose, buffer) -> {
                draw(state.cells, state.glow == 0 ? Cells.NONE : state.cells, true, new Quad(pose, buffer, LightCoordsUtil.FULL_BRIGHT, state.glow));
                draw(state.cells, state.lit, true, new Quad(pose, buffer, LightCoordsUtil.FULL_BRIGHT, PLAIN));
            });
        }
        poseStack.popPose();
    }

    /** Draws some of the stone's cells: the top of each, and the sides that don't touch another cell. */
    private static void draw(Cells stone, Cells some, boolean bright, Quad quad) {
        for (int y = 0; y < Cells.SIZE; y++) {
            for (int x = 0; x < Cells.SIZE; x++) {
                if (some.has(x, y)) {
                    double left = x * FlintCore.CELL;
                    double top = y * FlintCore.CELL;
                    quad.flat(left, top, left + FlintCore.CELL, top + FlintCore.CELL, FlintCore.HEIGHT, x * CELL + (bright ? BRIGHT : 0), y * CELL, CELL);
                    for (Direction side : Direction.Plane.HORIZONTAL) {
                        if (!stone.has(x + side.getStepX(), y + side.getStepZ())) {
                            int along = (side.getAxis() == Direction.Axis.X ? y : x) * CELL;
                            boolean crust = !Cells.STONE.has(x + side.getStepX(), y + side.getStepZ());
                            quad.side(left, top, side, along + (bright ? BRIGHT : 0), bright ? 0 : crust ? CRUST : FRESH);
                        }
                    }
                }
            }
        }
    }

    /** A line on every side of a cell where the shape ends. */
    private static void outline(Cells shape, Quad quad) {
        double height = FlintCore.HEIGHT + ABOVE;
        for (int y = 0; y < Cells.SIZE; y++) {
            for (int x = 0; x < Cells.SIZE; x++) {
                double left = x * FlintCore.CELL;
                double top = y * FlintCore.CELL;
                double right = left + FlintCore.CELL;
                double bottom = top + FlintCore.CELL;
                if (shape.has(x, y) && !shape.has(x - 1, y)) {
                    quad.flat(left, top, left + LINE, bottom, height, WHITE, WHITE, 1);
                }
                if (shape.has(x, y) && !shape.has(x + 1, y)) {
                    quad.flat(right - LINE, top, right, bottom, height, WHITE, WHITE, 1);
                }
                if (shape.has(x, y) && !shape.has(x, y - 1)) {
                    quad.flat(left, top, right, top + LINE, height, WHITE, WHITE, 1);
                }
                if (shape.has(x, y) && !shape.has(x, y + 1)) {
                    quad.flat(left, bottom - LINE, right, bottom, height, WHITE, WHITE, 1);
                }
            }
        }
    }

    private record Quad(PoseStack.Pose pose, VertexConsumer buffer, int light, int colour) {
        void flat(double left, double top, double right, double bottom, double height, int u, int v, int size) {
            this.corner(left, height, top, u, v, Direction.UP);
            this.corner(left, height, bottom, u, v + size, Direction.UP);
            this.corner(right, height, bottom, u + size, v + size, Direction.UP);
            this.corner(right, height, top, u + size, v, Direction.UP);
        }

        void side(double left, double top, Direction side, int u, int v) {
            double half = FlintCore.CELL / 2;
            // The two ends of this side, seen from outside: first the left one, then the right one
            Direction toTheRight = side.getCounterClockWise();
            double x = left + half + side.getStepX() * half;
            double z = top + half + side.getStepZ() * half;
            double dx = toTheRight.getStepX() * half;
            double dz = toTheRight.getStepZ() * half;
            this.corner(x - dx, FlintCore.HEIGHT, z - dz, u, v, side);
            this.corner(x - dx, 0, z - dz, u, v + CELL, side);
            this.corner(x + dx, 0, z + dz, u + CELL, v + CELL, side);
            this.corner(x + dx, FlintCore.HEIGHT, z + dz, u + CELL, v, side);
        }

        private void corner(double x, double y, double z, int u, int v, Direction normal) {
            this.buffer.addVertex(this.pose, (float) x, (float) y, (float) z).setColor(this.colour).setUv(u / TEXTURE_SIZE, v / TEXTURE_SIZE)
                    .setOverlay(OverlayTexture.NO_OVERLAY).setLight(this.light)
                    .setNormal(this.pose, normal.getStepX(), normal.getStepY(), normal.getStepZ());
        }
    }
}
