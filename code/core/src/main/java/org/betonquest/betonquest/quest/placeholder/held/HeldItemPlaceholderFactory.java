package org.betonquest.betonquest.quest.placeholder.held;

import org.betonquest.betonquest.api.QuestException;
import org.betonquest.betonquest.api.common.function.QuestFunction;
import org.betonquest.betonquest.api.config.ConfigAccessor;
import org.betonquest.betonquest.api.instruction.Argument;
import org.betonquest.betonquest.api.instruction.Instruction;
import org.betonquest.betonquest.api.profile.OnlineProfile;
import org.betonquest.betonquest.api.profile.Profile;
import org.betonquest.betonquest.api.quest.placeholder.OnlinePlaceholderAdapter;
import org.betonquest.betonquest.api.quest.placeholder.PlayerPlaceholder;
import org.betonquest.betonquest.api.quest.placeholder.PlayerPlaceholderFactory;
import org.betonquest.betonquest.api.text.TextParser;
import org.betonquest.betonquest.api.text.TextParserRegistry;
import org.bukkit.inventory.ItemStack;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Factory to create held item placeholders from {@link Instruction}s.
 */
public class HeldItemPlaceholderFactory implements PlayerPlaceholderFactory {

    /**
     * The map of item property readers.
     */
    private final ItemPropertyReaders readers;

    /**
     * The text parser registry.
     */
    private final TextParserRegistry textParserRegistry;

    /**
     * The default text parser.
     */
    private final String defaultParser;

    /**
     * Creates the held item placeholder factory.
     *
     * @param textParserRegistry the text parser registry
     * @param configAccessor     the config accessor
     */
    public HeldItemPlaceholderFactory(final TextParserRegistry textParserRegistry, final ConfigAccessor configAccessor) {
        this.defaultParser = configAccessor.getString("text_parser", "legacyminimessage");
        this.textParserRegistry = textParserRegistry;
        this.readers = new ItemPropertyReaders();
    }

    @Override
    public PlayerPlaceholder parsePlayer(final Instruction instruction) throws QuestException {
        final ItemSlotParser itemSlotParser = new ItemSlotParser();
        final Argument<ItemPropertyReader> property = instruction.parse(readers::getReader).get();
        final Argument<QuestFunction<OnlineProfile, ItemStack>> slot = instruction.parse(itemSlotParser).get("slot", itemSlotParser.apply("hand"));
        final Argument<Map<String, String>> meta = instruction.parse(this::parse).get("meta", Collections.emptyMap());
        final Argument<TextParser> parser = instruction.parse(textParserRegistry::get).get("parser", textParserRegistry.get(defaultParser));
        final Argument<String> def = instruction.string().get("def", "");
        final Argument<ItemStack> selectedItem = selectItem(slot);
        return new OnlinePlaceholderAdapter(new HeldItemPlaceholder(property, selectedItem, meta, parser, def));
    }

    private Argument<ItemStack> selectItem(final Argument<QuestFunction<OnlineProfile, ItemStack>> slot) {
        return profile -> {
            final OnlineProfile onlineProfile = Optional.ofNullable(profile)
                    .flatMap(Profile::getOnlineProfile).orElseThrow(() -> new QuestException("No profile provided."));
            final QuestFunction<OnlineProfile, ItemStack> slotFunction = slot.getValue(onlineProfile);
            return slotFunction.apply(onlineProfile);
        };
    }

    private Map<String, String> parse(final String string) {
        final String[] entries = string.split(";");
        final Map<String, String> meta = new HashMap<>();
        for (final String s : entries) {
            final String[] values = s.split(":", 2);
            meta.put(values[0], values.length != 2 ? "" : values[1]);
        }
        return meta;
    }
}
