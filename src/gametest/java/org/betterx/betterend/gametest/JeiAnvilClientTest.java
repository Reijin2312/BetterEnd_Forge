package org.betterx.betterend.gametest;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.DisconnectedScreen;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.betterx.betterend.BetterEnd;
import org.betterx.betterend.integration.jei.JEIPlugin;
import org.slf4j.LoggerFactory;

@JeiPlugin
@Mod.EventBusSubscriber(modid = BetterEnd.MOD_ID, value = Dist.CLIENT)
public final class JeiAnvilClientTest implements IModPlugin {
    private static final boolean ENABLED = Boolean.getBoolean("betterx.test.jeiAnvil");
    private static boolean finished;
    private static int ticks;

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (!ENABLED || finished || event.phase != TickEvent.Phase.END) return;
        var client = Minecraft.getInstance();
        if (client.screen instanceof DisconnectedScreen || ++ticks > 2400) {
            finished = true;
            LoggerFactory.getLogger(JeiAnvilClientTest.class).error("JEI did not start after connecting to the dedicated server");
            client.stop();
        }
    }

    @Override
    public ResourceLocation getPluginUid() {
        return BetterEnd.makeID("test_jei_anvil");
    }

    @Override
    public void onRuntimeAvailable(IJeiRuntime runtime) {
        if (!ENABLED || finished) return;
        finished = true;
        var client = Minecraft.getInstance();
        try {
            if (client.level == null || client.isLocalServer()) {
                throw new AssertionError("This regression requires a client connected to a dedicated server");
            }
            var manager = runtime.getRecipeManager();
            var type = JEIPlugin.ANVIL_RECIPE_TYPE;
            var recipeId = BetterEnd.makeID("terminite_shovel_head");
            var recipe = manager.createRecipeLookup(type).get()
                    .filter(candidate -> recipeId.equals(candidate.getId()))
                    .findFirst().orElseThrow(() -> new AssertionError("JEI is missing " + recipeId));
            var layout = manager.createRecipeLayoutDrawable(manager.getRecipeCategory(type), recipe,
                            runtime.getJeiHelpers().getFocusFactory().getEmptyFocusGroup())
                    .orElseThrow(() -> new AssertionError("JEI cannot display " + recipeId));
            var inputs = layout.getRecipeSlotsView().getSlotViews(RecipeIngredientRole.INPUT);
            if (inputs.size() != 2 || inputs.get(1).getItemStacks().noneMatch(stack -> recipe.canUse(stack.getItem()))) {
                throw new AssertionError("JEI did not display a valid hammer for " + recipeId);
            }
            LoggerFactory.getLogger(JeiAnvilClientTest.class).info("JEI displayed the anvil recipe and hammer on a dedicated server");
        } catch (AssertionError | RuntimeException error) {
            LoggerFactory.getLogger(JeiAnvilClientTest.class).error("JEI anvil client regression failed", error);
        } finally {
            client.tell(client::stop);
        }
    }
}
