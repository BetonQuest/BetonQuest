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
import org.betonquest.betonquest.quest.placeholder.held.readers.RangePredicate;
import org.bukkit.inventory.ItemStack;

import java.util.Optional;
import java.util.function.Predicate;

/**
 * Factory to create held item placeholders from {@link Instruction}s.
 */
public class HeldItemPlaceholderFactory implements PlayerPlaceholderFactory {

    /**
     * The item property readers.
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
     * @param readers            the item property readers
     * @param textParserRegistry the text parser registry
     * @param configAccessor     the config accessor
     */
    public HeldItemPlaceholderFactory(final ItemPropertyReaders readers, final TextParserRegistry textParserRegistry,
                                      final ConfigAccessor configAccessor) {
        this.readers = readers;
        this.defaultParser = configAccessor.getString("text_parser", "legacyminimessage");
        this.textParserRegistry = textParserRegistry;
    }

    @Override
    public PlayerPlaceholder parsePlayer(final Instruction instruction) throws QuestException {
        final ItemSlotParser itemSlotParser = new ItemSlotParser();
        final Argument<ItemPropertyReader> property = instruction.parse(readers::getReader).get();
        final Argument<QuestFunction<OnlineProfile, ItemStack>> slot = instruction.parse(itemSlotParser).get("slot", itemSlotParser.apply("hand"));
        final Argument<String> cfg = instruction.string().get("cfg", "");
        final Argument<Predicate<Integer>> selection = instruction.parse(RangePredicate::new)
                .map(predicate -> (Predicate<Integer>) predicate).get("select", index -> true);
        final Argument<TextParser> parser = instruction.parse(textParserRegistry::get).get("parser", textParserRegistry.get(defaultParser));
        final Argument<String> def = instruction.string().get("def", "");
        final Argument<ItemStack> selectedItem = selectItem(slot);
        return new OnlinePlaceholderAdapter(new HeldItemPlaceholder(property, selectedItem, cfg, selection, parser, def));
    }

    private Argument<ItemStack> selectItem(final Argument<QuestFunction<OnlineProfile, ItemStack>> slot) {
        return profile -> {
            final OnlineProfile onlineProfile = Optional.ofNullable(profile)
                    .flatMap(Profile::getOnlineProfile).orElseThrow(() -> new QuestException("No profile provided."));
            final QuestFunction<OnlineProfile, ItemStack> slotFunction = slot.getValue(onlineProfile);
            return slotFunction.apply(onlineProfile);
        };
    }
}
