package io.github.chabelabela.evolutioncraft.test;

import java.util.List;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;

final class RecipesTest {
    static void noVanillaRecipesOrAdvancements(GameTestHelper helper) {
        MinecraftServer server = helper.getLevel().getServer();
        for (String folder : List.of("recipe", "advancement")) {
            List<Identifier> files = List.copyOf(server.getResourceManager()
                    .listResources(folder, file -> file.getNamespace().equals("minecraft")).keySet());
            helper.assertValueEqual(files, List.of(), "vanilla files in " + folder);
        }
        helper.succeed();
    }
}
