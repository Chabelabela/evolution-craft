package io.github.chabelabela.evolutioncraft.fire;

import io.github.chabelabela.evolutioncraft.fire.FirePitBlock.Stage;
import io.github.chabelabela.evolutioncraft.knowledge.Knowledge;
import io.github.chabelabela.evolutioncraft.tribe.Home;
import io.github.chabelabela.evolutioncraft.tribe.Tribe;
import io.github.chabelabela.evolutioncraft.tribe.Tribes;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;

/** A player sits down at a fire pit. The screen shows what this says, and whatever they do there is decided here, on the server. */
public final class FireMenu extends AbstractContainerMenu {
    /** The buttons. */
    public static final int TELL = 0;
    public static final int MAKE_HOME = 1;

    /** Whose home it is. */
    public enum Whose {
        OURS, NOBODYS, SOMEBODYS
    }

    private static final int WHOSE = 0;
    private static final int BURNING = 1;

    private final ContainerLevelAccess place;
    private final ContainerData data;

    /** On the player's own computer. The server fills in the data. */
    FireMenu(int id, Inventory inventory) {
        this(id, ContainerLevelAccess.NULL, new SimpleContainerData(2));
    }

    private FireMenu(int id, ContainerLevelAccess place, ContainerData data) {
        super(FireContent.FIRE_MENU.get(), id);
        this.place = place;
        this.data = data;
        this.addDataSlots(data);
    }

    static void open(ServerPlayer player, BlockPos pos) {
        player.openMenu(new SimpleMenuProvider((id, inventory, same) ->
                new FireMenu(id, ContainerLevelAccess.create(player.level(), pos), new WhatTheServerSees(player, pos)),
                Component.translatable("screen.evolutioncraft.fire")));
    }

    private record WhatTheServerSees(ServerPlayer player, BlockPos pos) implements ContainerData {
        @Override
        public int get(int index) {
            if (index == BURNING) {
                return this.player.level().getBlockState(this.pos).getValueOrElse(FirePitBlock.FIRE, Stage.COLD) == Stage.BURNING ? 1 : 0;
            }
            Optional<Tribe> living = Home.livingAt(this.player.level().getServer(), new GlobalPos(this.player.level().dimension(), this.pos));
            return living.map(tribe -> tribe == Tribes.of(this.player) ? Whose.OURS : Whose.SOMEBODYS).orElse(Whose.NOBODYS).ordinal();
        }

        @Override
        public void set(int index, int value) {
        }

        @Override
        public int getCount() {
            return 2;
        }
    }

    public Whose whose() {
        return Whose.values()[this.data.get(WHOSE)];
    }

    /** Nobody tells stories at a fire that's only glowing. */
    public boolean isBurning() {
        return this.data.get(BURNING) == 1;
    }

    @Override
    public boolean clickMenuButton(Player player, int button) {
        if (!(player instanceof ServerPlayer serverPlayer)) {
            return false;
        }
        return switch (button) {
            case TELL -> this.whose() == Whose.OURS && this.isBurning() && !Knowledge.tell(serverPlayer).isEmpty();
            case MAKE_HOME -> this.place.evaluate((level, pos) -> TribeFires.makeHome(serverPlayer, new GlobalPos(level.dimension(), pos)), false);
            default -> false;
        };
    }

    @Override
    public ItemStack quickMoveStack(Player player, int slot) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(this.place, player, FireContent.FIRE_PIT.get());
    }
}
