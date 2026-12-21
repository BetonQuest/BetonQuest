package org.betonquest.betonquest.mc_1_21_4;

import org.apache.commons.lang3.function.TriFunction;
import org.betonquest.betonquest.BetonQuest;
import org.betonquest.betonquest.api.BetonQuestApi;
import org.betonquest.betonquest.api.dependency.CoreComponentLoader;
import org.betonquest.betonquest.api.integration.Integration;
import org.betonquest.betonquest.api.text.TextParser;
import org.betonquest.betonquest.conversation.ConversationColors;
import org.betonquest.betonquest.conversation.menu.MenuConvIOFactory;
import org.betonquest.betonquest.conversation.menu.input.ConversationAction;
import org.betonquest.betonquest.conversation.menu.input.ConversationSession;
import org.betonquest.betonquest.item.SimpleQuestItemHandlerRegistry;
import org.betonquest.betonquest.kernel.processor.feature.ParticleProcessor;
import org.betonquest.betonquest.kernel.registry.feature.ConversationIORegistry;
import org.betonquest.betonquest.kernel.registry.feature.NotifyIORegistry;
import org.betonquest.betonquest.mc_1_21_4.conversation.InputEventSession;
import org.betonquest.betonquest.mc_1_21_4.item.UpdatedCustomModelDataHandler;
import org.betonquest.betonquest.mc_1_21_4.listener.BundleListener;
import org.betonquest.betonquest.mc_1_21_4.notify.io.UpdatedTotemNotifyIOFactory;
import org.betonquest.betonquest.mc_1_21_4.particle.datafunction.TrailProvider;
import org.betonquest.betonquest.mc_1_21_4.quest.condition.biome.UpdatedBiomeConditionFactory;
import org.betonquest.betonquest.mc_1_21_4.quest.placeholder.held.reader.UpdatedCustomModelDataReader;
import org.betonquest.betonquest.mc_1_21_4.quest.placeholder.held.reader.UpdatedNameReader;
import org.betonquest.betonquest.quest.placeholder.held.ItemPropertyReaders;
import org.bukkit.entity.Player;

/**
 * Allows to register features with Minecraft 1.21.4.
 */
@SuppressWarnings("PMD.ClassNamingConventions")
public class BundledMC_1_21_4 implements Integration {

    /**
     * BetonQuest class to get relevant object from.
     */
    private final BetonQuest betonQuest;

    /**
     * Creates a new Object to register Minecraft version changes.
     *
     * @param betonQuest the BetonQuest class to get relevant object from
     */
    public BundledMC_1_21_4(final BetonQuest betonQuest) {
        this.betonQuest = betonQuest;
    }

    @Override
    public void enable(final BetonQuestApi api) {
        final CoreComponentLoader componentLoader = betonQuest.getComponentLoader();

        final SimpleQuestItemHandlerRegistry handlerRegistry = componentLoader.get(SimpleQuestItemHandlerRegistry.class);
        handlerRegistry.register(new UpdatedCustomModelDataHandler());

        final TextParser textParser = componentLoader.get(TextParser.class);

        final TriFunction<Player, ConversationAction, Boolean, ConversationSession> inputFunction = (player, control, setSpeed)
                -> new InputEventSession(betonQuest, player, control, setSpeed, betonQuest.getPluginConfig().getBoolean("conversation.io.menu.base_speed"));
        componentLoader.get(ConversationIORegistry.class).register("menu", new MenuConvIOFactory(
                api.loggerFactory(), betonQuest.getPluginConfig(), betonQuest,
                api.localizations(), inputFunction, textParser,
                api.fonts(), componentLoader.get(ConversationColors.class)));

        api.conditions().registry().register("biome", new UpdatedBiomeConditionFactory());

        final ParticleProcessor particleProcessor = componentLoader.get(ParticleProcessor.class);
        particleProcessor.addDataFunctionProvider(new TrailProvider());

        componentLoader.get(NotifyIORegistry.class).register("totem", new UpdatedTotemNotifyIOFactory(api.placeholders().manager()));
        api.bukkit().registerEvents(new BundleListener());

        final ItemPropertyReaders propertyReaders = componentLoader.get(ItemPropertyReaders.class);
        propertyReaders.registerReader("model-data", new UpdatedCustomModelDataReader());
        propertyReaders.registerReader("name", new UpdatedNameReader());
    }

    @Override
    public void postEnable(final BetonQuestApi betonQuestApi) {
        // Empty
    }

    @Override
    public void disable() {
        // Empty
    }
}
