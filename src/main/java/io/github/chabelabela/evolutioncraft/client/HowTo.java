package io.github.chabelabela.evolutioncraft.client;

import io.github.chabelabela.evolutioncraft.EvolutionCraft;
import io.github.chabelabela.evolutioncraft.animals.AnimalBody;
import io.github.chabelabela.evolutioncraft.animals.AnimalsContent;
import io.github.chabelabela.evolutioncraft.animals.CuttingUp;
import io.github.chabelabela.evolutioncraft.animals.Fur;
import io.github.chabelabela.evolutioncraft.crafting.CraftingContent;
import io.github.chabelabela.evolutioncraft.crafting.FlintCore;
import io.github.chabelabela.evolutioncraft.crafting.ShapesMade;
import io.github.chabelabela.evolutioncraft.fire.FireContent;
import io.github.chabelabela.evolutioncraft.fire.FirePit;
import io.github.chabelabela.evolutioncraft.fire.FirePitBlock;
import io.github.chabelabela.evolutioncraft.fire.TakeEmber;
import io.github.chabelabela.evolutioncraft.knowledge.Discovery;
import io.github.chabelabela.evolutioncraft.knowledge.Knowledge;
import io.github.chabelabela.evolutioncraft.knowledge.PlayerKnowledge;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import org.jspecify.annotations.Nullable;

/** Which button does what. The Chronicle only hints, so this says it plainly: in the tooltips, and above the hotbar the first time it matters. */
@EventBusSubscriber(modid = EvolutionCraft.ID, value = Dist.CLIENT)
final class HowTo {
    private static final Component USE = Component.keybind("key.use");
    private static final Component ATTACK = Component.keybind("key.attack");
    private static final Component SNEAK = Component.keybind("key.sneak");

    private HowTo() {
    }

    @SubscribeEvent
    static void addToTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        if (stack.is(Items.FLINT)) {
            add(event, "flint", SNEAK, USE);
        } else if (stack.is(CraftingContent.LOOSE_STONE)) {
            add(event, "loose_stone.light", SNEAK, USE);
            add(event, "loose_stone", USE);
        } else if (stack.is(CraftingContent.CUTS_GRASS)) {
            add(event, "cuts_grass", ATTACK);
        } else if (stack.is(CraftingContent.HAND_AXE)) {
            add(event, "hand_axe", ATTACK);
        } else if (stack.is(CraftingContent.CORD)) {
            add(event, "cord", USE);
        } else if (stack.is(AnimalsContent.SMOKED_HIDE)) {
            add(event, "smoked_hide", USE);
        } else if (stack.is(ItemTags.SPEARS)) {
            add(event, "spear.charge", USE);
            add(event, "spear.jab", ATTACK);
        } else if (stack.is(FireContent.FIRE_PIT_ITEM)) {
            add(event, "fire_pit.sit_down", USE);
            add(event, "fire_pit", USE);
        } else if (stack.is(FireContent.EMBER)) {
            add(event, "ember", USE);
        } else if (stack.is(FireContent.FIRE_DRILL)) {
            add(event, "fire_drill", USE);
        }
        if (stack.is(CuttingUp.TOOLS)) {
            add(event, "cuts_up", USE);
        }
        if (Fur.of(stack) != Fur.PLAIN) {
            event.getToolTip().add(1, Fur.of(stack).text().withStyle(ChatFormatting.GRAY));
        }
    }

    /** Right below the item's name. */
    private static void add(ItemTooltipEvent event, String name, Object... buttons) {
        event.getToolTip().add(1, Component.translatable("tooltip.evolutioncraft." + name, buttons).withStyle(ChatFormatting.GRAY));
    }

    /** What matters right now and is new to this player. */
    static @Nullable Component line(Minecraft minecraft, LocalPlayer player) {
        PlayerKnowledge<ResourceKey<Discovery>> knowledge = Knowledge.of(player);
        if (minecraft.hitResult instanceof EntityHitResult target && target.getEntity() instanceof AnimalBody body) {
            return knowledge.canUse(Discovery.SHARP_EDGE) && !knowledge.canUse(Discovery.HIDES) ? aboutTheBody(body, player) : null;
        }
        if (!(minecraft.hitResult instanceof BlockHitResult target)) { // it's also one of these when nothing is within reach
            return null;
        }
        if (player.level().getBlockEntity(target.getBlockPos()) instanceof FlintCore core) {
            return knowledge.canUse(Discovery.SHARP_EDGE) ? aboutTheStone(core, player) : line("strike", USE);
        }
        if (!knowledge.canUse(Discovery.SHARP_EDGE)) {
            return player.getMainHandItem().is(Items.FLINT) || player.getOffhandItem().is(Items.FLINT) ? line("put_down", SNEAK, USE) : null;
        }
        BlockState state = player.level().getBlockState(target.getBlockPos());
        if (state.is(CraftingContent.GIVES_FIBRE)) {
            return player.getMainHandItem().is(CraftingContent.CUTS_GRASS) && !knowledge.canUse(Discovery.CORD) ? line("cut", ATTACK) : null;
        }
        if (TakeEmber.isPossible(state) && knowledge.canHappen(Discovery.CARRIED_FIRE)) {
            return line("ember", USE);
        }
        return state.is(FireContent.FIRE_PIT) ? aboutTheFire(state.getValue(FirePitBlock.FIRE), player, knowledge) : null;
    }

    private static @Nullable Component aboutTheBody(AnimalBody body, LocalPlayer player) {
        if (body.getLeashHolder() == player) {
            return line("let_go", USE);
        }
        return player.getMainHandItem().is(CraftingContent.CORD) && !body.isLeashed() ? line("drag", USE) : line("cut_up", USE);
    }

    private static @Nullable Component aboutTheFire(FirePitBlock.Stage fire, LocalPlayer player, PlayerKnowledge<ResourceKey<Discovery>> knowledge) {
        boolean keptOneAlive = !knowledge.canHappen(Discovery.KINDLING);
        return switch (fire) {
            case COLD -> {
                if (player.isHolding(stack -> stack.is(FireContent.FIRE_DRILL) && !stack.isDamaged())) {
                    yield line("drill", USE);
                }
                yield player.isHolding(FireContent.EMBER.get()) && !keptOneAlive ? line("light", USE) : null;
            }
            case GLOWING -> keptOneAlive ? null : line("wood", USE);
            case BURNING -> {
                if (player.isHolding(stack -> stack.has(DataComponents.FOOD) && FirePit.isRaw(player.level(), stack)) && knowledge.canHappen(Discovery.COOKED_MEAT)) {
                    yield line("cook", USE);
                }
                yield Knowledge.untold(player).isEmpty() ? null : line("tell", USE);
            }
        };
    }

    private static @Nullable Component aboutTheStone(FlintCore core, LocalPlayer player) {
        int made = ShapesMade.total(player);
        if (core.finished().isPresent()) {
            return made == 1 ? line("take", USE) : null;
        }
        if (core.outline() == null) {
            return made > 0 && made < ShapesMade.MASTERED && core.hasSomethingForAnEmptyHand(player) ? line("outline", USE) : null;
        }
        return core.canBeFinishedBy(player) && ShapesMade.count(player, core.outline().shape()) == ShapesMade.MASTERED ? line("finish", USE) : null;
    }

    private static Component line(String name, Object... buttons) {
        return Component.translatable("message.evolutioncraft.how." + name, buttons);
    }
}
