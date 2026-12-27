package io.github.chabelabela.evolutioncraft.client;

import io.github.chabelabela.evolutioncraft.EvolutionCraft;
import io.github.chabelabela.evolutioncraft.fire.FireMenu;
import io.github.chabelabela.evolutioncraft.fire.FireMenu.Whose;
import io.github.chabelabela.evolutioncraft.knowledge.Discovery;
import io.github.chabelabela.evolutioncraft.knowledge.DiscoveryState;
import io.github.chabelabela.evolutioncraft.knowledge.Knowledge;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.SequencedSet;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.registries.RegisterEvent;

/** What you do at a fire: tell your tribe what you have found out, or make this fire your home. */
@EventBusSubscriber(modid = EvolutionCraft.ID, value = Dist.CLIENT)
final class FireScreen extends Screen implements MenuAccess<FireMenu> {
    /** How much room a discovery gets, and how much of it the big drawing needs. */
    private static final int WIDTH = 148;
    private static final int HEIGHT = 40;
    private static final int MOST_COLUMNS = 3;
    private static final int LINE = 9;
    private static final int BUTTON = 20;
    private static final int PALE_CHARCOAL = 0xA02B1C16;

    private final FireMenu menu;
    /** They stay until the screen closes, so that you see what becomes of them when you tell. */
    private final SequencedSet<ResourceKey<Discovery>> discoveries = new LinkedHashSet<>();
    private Whose whose;
    private PaintedButton button;
    /** Everything stands in the middle of the wall: a title, the discoveries, and a button or a few words. */
    private int top;
    private int rows;
    private int columns;
    private int rowHeight;

    private FireScreen(FireMenu menu, Inventory inventory, Component title) {
        super(title);
        this.menu = menu;
        this.whose = menu.whose();
    }

    @SubscribeEvent
    static void register(RegisterEvent event) {
        MenuScreens.ScreenConstructor<FireMenu, FireScreen> constructor = FireScreen::new;
        event.register(ClientRegistries.MENU_SCREEN, EvolutionCraft.id("fire"), () -> constructor);
    }

    @Override
    public FireMenu getMenu() {
        return this.menu;
    }

    @Override
    protected void init() {
        boolean ours = this.whose == Whose.OURS;
        int margin = CaveWall.margin(this.width);
        int room = this.height - 2 * margin - 2 * LINE - 2 * LINE - BUTTON;
        this.columns = Math.clamp(this.discoveries.size(), 1, Math.min(MOST_COLUMNS, (this.width - 2 * margin) / WIDTH));
        this.rows = ours ? Mth.positiveCeilDiv(this.discoveries.size(), this.columns) : 0; // nobody tells anything at another fire
        this.rowHeight = Math.min(HEIGHT, room / Math.max(1, this.rows));
        this.top = margin + (room - this.rows * this.rowHeight) / 2;
        this.button = new PaintedButton(this.font, this.width / 2, this.belowTheDiscoveries(), line(ours ? "tell" : "make_home"), () -> this.press(ours ? FireMenu.TELL : FireMenu.MAKE_HOME));
        this.addRenderableWidget(this.button);
        this.showButton();
    }

    private int belowTheDiscoveries() {
        return this.top + 2 * LINE + this.rows * this.rowHeight + LINE;
    }

    private void press(int what) {
        this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, what);
    }

    @Override
    public void tick() {
        if (this.whose != this.menu.whose() | this.discoveries.addAll(Knowledge.untold(this.minecraft.player))) {
            this.whose = this.menu.whose();
            this.rebuildWidgets();
        }
        this.showButton();
    }

    private void showButton() {
        this.button.setVisible(switch (this.whose) {
            case OURS -> this.menu.isBurning() && !Knowledge.untold(this.minecraft.player).isEmpty();
            case NOBODYS -> true;
            case SOMEBODYS -> false;
        });
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics) {
        CaveWall.extract(graphics);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
        this.extractLine(graphics, line(this.whose.name().toLowerCase(Locale.ROOT)), this.top, CaveWall.RED);
        if (this.whose != Whose.OURS) {
            return;
        }
        if (this.discoveries.isEmpty()) {
            this.extractLine(graphics, line("nothing"), this.belowTheDiscoveries(), CaveWall.CHARCOAL);
        } else if (!this.menu.isBurning()) {
            this.extractLine(graphics, line("too_low"), this.belowTheDiscoveries(), CaveWall.CHARCOAL);
        }
        int left = (this.width - this.columns * WIDTH) / 2;
        int i = 0;
        for (ResourceKey<Discovery> discovery : this.discoveries) {
            this.extractDiscovery(graphics, discovery, left + i % this.columns * WIDTH, this.top + 2 * LINE + i / this.columns * this.rowHeight);
            i++;
        }
    }

    private void extractLine(GuiGraphicsExtractor graphics, Component words, int y, int colour) {
        graphics.text(this.font, words, (this.width - this.font.width(words)) / 2, y, colour, false);
    }

    /** Its drawing, and next to it what it's called and who knows it. Half as big and without the second line if there are too many. */
    private void extractDiscovery(GuiGraphicsExtractor graphics, ResourceKey<Discovery> discovery, int x, int y) {
        boolean big = this.rowHeight >= CaveWall.DRAWING;
        DiscoveryState state = Knowledge.of(this.minecraft.player).state(discovery);
        graphics.pose().pushMatrix();
        graphics.pose().translate(x, y);
        graphics.pose().scale(big ? 1 : 0.5F);
        CaveWall.extractDrawing(graphics, discovery, state);
        graphics.pose().popMatrix();
        int wordsX = x + (big ? CaveWall.DRAWING + 5 : CaveWall.DRAWING / 2 + 4);
        graphics.text(this.font, Discovery.text(discovery, "title"), wordsX, y + (big ? 6 : 4), CaveWall.CHARCOAL, false);
        if (big) {
            graphics.text(this.font, line("state." + state.name().toLowerCase(Locale.ROOT)), wordsX, y + 17, state == DiscoveryState.YOURS ? PALE_CHARCOAL : CaveWall.RED, false);
        }
    }

    private static Component line(String name) {
        return Component.translatable("screen.evolutioncraft.fire." + name);
    }

    @Override
    public void onClose() {
        this.minecraft.player.closeContainer();
        super.onClose();
    }

    /** The fire burns down meanwhile, and night falls. */
    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
