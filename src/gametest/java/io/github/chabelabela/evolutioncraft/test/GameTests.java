package io.github.chabelabela.evolutioncraft.test;

import io.github.chabelabela.evolutioncraft.EvolutionCraft;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.stream.Stream;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Rotation;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

/**
 * Every method in these classes that takes only a GameTestHelper and isn't private is a test, named after the class and the method.
 * They only exist in development. Run them with ./gradlew runGameTestServer.
 */
@EventBusSubscriber(modid = EvolutionCraft.ID)
final class GameTests {
    /** These begin in the morning, long before lightning could strike. */
    private static final List<Class<?>> CLASSES = List.of(
            BanishedTest.class,
            BasketAndThatchTest.class,
            ChronicleTest.class,
            CommandsTest.class,
            ContentTest.class,
            DimensionsTest.class,
            DraggingTest.class,
            FellingTest.class,
            FireMenuTest.class,
            FlintCoreTest.class,
            FoodTest.class,
            GroundTest.class,
            HideRugTest.class,
            HidesTest.class,
            KnowledgeTest.class,
            LocatorBarTest.class,
            LyingBlockTest.class,
            MammothTest.class,
            MadeInTheHandsTest.class,
            NeedsToolTest.class,
            NoExperienceTest.class,
            RecipesTest.class,
            RemovedFromLandTest.class,
            StartingLandTest.class,
            ToolsTest.class,
            TribesTest.class,
            WolvesTest.class,
            WorldOriginTest.class);
    /** Each of these turns the clock and makes rain only within a single tick, so that they don't get in each other's way. */
    private static final List<Class<?>> AT_ANY_TIME = List.of(
            BloodTest.class,
            BodiesTest.class,
            ColdTest.class,
            EmberTest.class,
            FireDrillTest.class,
            FirePitTest.class,
            HomeTest.class,
            HuntingTest.class,
            NextLightningTest.class,
            PassingTimeTest.class);
    /** These begin just before sunset. */
    private static final List<Class<?>> IN_THE_EVENING = List.of(LightningTest.class);
    private static final List<Class<?>> AT_NIGHT = List.of(WolvesAtNightTest.class);

    private GameTests() {
    }

    @SubscribeEvent
    static void registerFunctions(RegisterEvent event) {
        event.register(Registries.TEST_FUNCTION, registry -> Stream.of(CLASSES, AT_ANY_TIME, IN_THE_EVENING, AT_NIGHT)
                .forEach(classes -> forEachTest(classes, (name, test) -> registry.register(name, test))));
    }

    @SubscribeEvent
    static void registerTests(RegisterGameTestsEvent event) {
        register(event, CLASSES, at(event, "morning"), false);
        register(event, AT_ANY_TIME, event.registerEnvironment(EvolutionCraft.id("any_time")), true);
        register(event, IN_THE_EVENING, at(event, "evening"), true);
        register(event, AT_NIGHT, at(event, "night"), true);
    }

    /** There's a function with this name that sets the clock. */
    private static Holder<TestEnvironmentDefinition<?>> at(RegisterGameTestsEvent event, String time) {
        return event.registerEnvironment(EvolutionCraft.id(time), new TestEnvironmentDefinition.Functions(Optional.of(EvolutionCraft.id(time)), Optional.empty()));
    }

    private static void register(RegisterGameTestsEvent event, List<Class<?>> classes, Holder<TestEnvironmentDefinition<?>> environment, boolean openSky) {
        // Every test gets an empty area of 5 by 5 by 5 blocks. Outside of it the world may stand still.
        // 16 blocks between tests, so that creatures and items from one don't end up in another
        var data = new TestData<>(environment, Level.OVERWORLD, EvolutionCraft.id("empty"),
                200, 1, true, Rotation.NONE, false, 1, 1, openSky, 16);
        forEachTest(classes, (name, test) -> event.registerTest(name,
                new FunctionGameTestInstance(ResourceKey.create(Registries.TEST_FUNCTION, name), data)));
    }

    private static void forEachTest(List<Class<?>> classes, BiConsumer<Identifier, Consumer<GameTestHelper>> action) {
        for (Class<?> type : classes) {
            Stream.of(type.getDeclaredMethods())
                    .filter(method -> List.of(method.getParameterTypes()).equals(List.of(GameTestHelper.class)))
                    .filter(method -> !Modifier.isPrivate(method.getModifiers()) && !method.isSynthetic())
                    .forEach(method -> action.accept(name(method), helper -> run(method, helper)));
        }
    }

    private static Identifier name(Method method) {
        String type = method.getDeclaringClass().getSimpleName().replaceFirst("Test$", "");
        return EvolutionCraft.id(snakeCase(type) + "/" + snakeCase(method.getName()));
    }

    private static String snakeCase(String name) {
        return name.replaceAll("(?<=[a-z0-9])(?=[A-Z])|(?<=[A-Z])(?=[A-Z][a-z])", "_").toLowerCase(Locale.ROOT);
    }

    private static void run(Method test, GameTestHelper helper) {
        try {
            test.setAccessible(true);
            test.invoke(null, helper);
        } catch (InvocationTargetException e) {
            throw sneaky(e.getCause());
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
    }

    @SuppressWarnings("unchecked")
    private static <E extends Throwable> RuntimeException sneaky(Throwable e) throws E {
        throw (E) e;
    }
}
