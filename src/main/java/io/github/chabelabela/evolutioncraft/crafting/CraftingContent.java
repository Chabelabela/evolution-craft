package io.github.chabelabela.evolutioncraft.crafting;

import com.mojang.serialization.Codec;
import io.github.chabelabela.evolutioncraft.EvolutionCraft;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.Tool;
import net.minecraft.world.item.component.Weapon;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.registries.NewDatapackRegistryEvent;

/** Everything the crafting part registers. */
public final class CraftingContent {
    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(EvolutionCraft.ID);
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(EvolutionCraft.ID);
    private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, EvolutionCraft.ID);
    private static final DeferredRegister<AttachmentType<?>> ATTACHMENTS = DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, EvolutionCraft.ID);

    private static final ToolMaterial FLINT = new ToolMaterial(BlockTags.INCORRECT_FOR_STONE_TOOL, 80, 1, 5, 5,
            TagKey.create(Registries.ITEM, EvolutionCraft.id("repairs_flint_tools")));

    // Shaping stone
    public static final DeferredItem<Item> LOOSE_STONE = ITEMS.registerItem("loose_stone", LooseStoneItem::new);
    public static final DeferredBlock<FlintCoreBlock> FLINT_CORE = BLOCKS.registerBlock("flint_core", FlintCoreBlock::new, () -> BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_GRAY)
            .sound(BlockSoundSets.CALCITE)
            .strength(0.5F)
            .noCollision()
            .dynamicShape()
            .pushReaction(PushReaction.POPPED));
    static final Supplier<BlockEntityType<FlintCore>> FLINT_CORE_ENTITY = BLOCK_ENTITIES.register("flint_core",
            () -> new BlockEntityType<>(FlintCore::new, FLINT_CORE.get()));

    // Tools
    public static final DeferredItem<Item> FLINT_FLAKE = ITEMS.registerItem("flint_flake", FlintBladeItem::new, () -> tool(20, 2, 2));
    public static final DeferredItem<Item> FLINT_KNIFE = ITEMS.registerItem("flint_knife", FlintBladeItem::new, () -> tool(60, 3, 2));
    public static final DeferredItem<Item> HAND_AXE = ITEMS.registerItem("hand_axe", HandAxeItem::new, () -> tool(60, 4, 1.2)
            .delayedComponent(DataComponents.TOOL, context -> new Tool(
                    List.of(Tool.Rule.minesAndDrops(context.getOrThrow(BlockTags.MINEABLE_WITH_AXE), 2)), 1, 1, true)));
    public static final DeferredItem<Item> SCRAPER = ITEMS.registerItem("scraper", StoneTool::new, () -> tool(30, 1, 2));
    public static final DeferredItem<Item> SPEAR_POINT = ITEMS.registerSimpleItem("spear_point");
    // The numbers for jabbing and charging are those of Minecraft's stone spear
    public static final DeferredItem<Item> FLINT_SPEAR = ITEMS.registerSimpleItem("flint_spear",
            () -> new Item.Properties().spear(FLINT, 0.75F, 0.82F, 0.7F, 4.5F, 13, 9, 5.1F, 13.75F, 4.6F));

    // Grass and what's made of it
    public static final TagKey<Block> GIVES_FIBRE = TagKey.create(Registries.BLOCK, EvolutionCraft.id("gives_fibre"));
    public static final TagKey<Item> CUTS_GRASS = TagKey.create(Registries.ITEM, EvolutionCraft.id("cuts_grass"));
    public static final DeferredItem<Item> PLANT_FIBRE = ITEMS.registerSimpleItem("plant_fibre");
    public static final DeferredItem<Item> CORD = ITEMS.registerSimpleItem("cord");
    public static final DeferredBlock<BasketBlock> BASKET = BLOCKS.registerBlock("basket", BasketBlock::new, () -> BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_YELLOW)
            .sound(BlockSoundSets.SCAFFOLDING)
            .strength(0.5F));
    public static final DeferredItem<BlockItem> BASKET_ITEM = ITEMS.registerSimpleBlockItem(BASKET);
    static final Supplier<BlockEntityType<Basket>> BASKET_ENTITY = BLOCK_ENTITIES.register("basket",
            () -> new BlockEntityType<>(Basket::new, BASKET.get()));
    public static final DeferredBlock<Block> THATCH = BLOCKS.registerSimpleBlock("thatch", CraftingContent::thatch);
    public static final DeferredItem<BlockItem> THATCH_ITEM = ITEMS.registerSimpleBlockItem(THATCH);
    public static final DeferredBlock<SlabBlock> THATCH_SLAB = BLOCKS.registerBlock("thatch_slab", SlabBlock::new, CraftingContent::thatch);
    public static final DeferredItem<BlockItem> THATCH_SLAB_ITEM = ITEMS.registerSimpleBlockItem(THATCH_SLAB);
    public static final DeferredBlock<StairBlock> THATCH_STAIRS = BLOCKS.registerBlock("thatch_stairs",
            properties -> new StairBlock(THATCH.get().defaultBlockState(), properties), CraftingContent::thatch);
    public static final DeferredItem<BlockItem> THATCH_STAIRS_ITEM = ITEMS.registerSimpleBlockItem(THATCH_STAIRS);

    /** On a tribe: how often it has made each shape. A player has a copy of it, for their own screen. */
    static final Supplier<AttachmentType<Map<ResourceKey<KnappingShape>, Integer>>> SHAPES_MADE = ATTACHMENTS.register("shapes_made", () -> {
        Codec<Map<ResourceKey<KnappingShape>, Integer>> codec = Codec.unboundedMap(ResourceKey.codec(KnappingShape.REGISTRY), ExtraCodecs.NON_NEGATIVE_INT);
        return AttachmentType.<Map<ResourceKey<KnappingShape>, Integer>>builder(() -> Map.of())
                .serialize(codec.fieldOf("shapes"))
                .sync((holder, to) -> holder == to, ByteBufCodecs.fromCodecWithRegistriesTrusted(codec))
                .build();
    });

    private CraftingContent() {
    }

    public static void register(IEventBus modBus) {
        BLOCKS.register(modBus);
        ITEMS.register(modBus);
        BLOCK_ENTITIES.register(modBus);
        ATTACHMENTS.register(modBus);
        modBus.addListener(NewDatapackRegistryEvent.class, event -> event.worldRegistry(KnappingShape.REGISTRY, KnappingShape.CODEC, KnappingShape.CODEC));
    }

    private static Item.Properties tool(int uses, double damage, double attacksPerSecond) {
        // An empty hand does 1 damage, 4 times per second. The rest is what the tool adds
        var moreDamage = new AttributeModifier(Item.BASE_ATTACK_DAMAGE_ID, damage - 1, AttributeModifier.Operation.ADD_VALUE);
        var moreSpeed = new AttributeModifier(Item.BASE_ATTACK_SPEED_ID, attacksPerSecond - 4, AttributeModifier.Operation.ADD_VALUE);
        return new Item.Properties().durability(uses)
                .component(DataComponents.WEAPON, new Weapon(1))
                .attributes(ItemAttributeModifiers.builder()
                        .add(Attributes.ATTACK_DAMAGE, moreDamage, EquipmentSlotGroup.MAINHAND)
                        .add(Attributes.ATTACK_SPEED, moreSpeed, EquipmentSlotGroup.MAINHAND)
                        .build());
    }

    private static BlockBehaviour.Properties thatch() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_YELLOW).sound(BlockSoundSets.GRASS).strength(0.5F);
    }
}
