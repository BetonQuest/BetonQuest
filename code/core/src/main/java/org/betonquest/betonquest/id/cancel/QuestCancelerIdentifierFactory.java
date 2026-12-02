package org.betonquest.betonquest.id.cancel;

import org.betonquest.betonquest.api.QuestException;
import org.betonquest.betonquest.api.config.quest.QuestPackage;
import org.betonquest.betonquest.api.config.quest.QuestPackageManager;
import org.betonquest.betonquest.api.identifier.QuestCancelerIdentifier;
import org.betonquest.betonquest.api.identifier.factory.DefaultIdentifierFactory;
import org.jetbrains.annotations.Nullable;

import java.util.Map;

/**
 * A {@link DefaultIdentifierFactory} for {@link QuestCancelerIdentifier}s.
 */
public class QuestCancelerIdentifierFactory extends DefaultIdentifierFactory<QuestCancelerIdentifier> {

    /**
     * Create a new identifier factory.
     *
     * @param packageManager the quest package manager to resolve relative paths
     */
    public QuestCancelerIdentifierFactory(final QuestPackageManager packageManager) {
        super(packageManager, "Canceler");
    }

    @Override
    public QuestCancelerIdentifier parseIdentifier(@Nullable final QuestPackage source, final String input) throws QuestException {
        final Map.Entry<QuestPackage, String> entry = parse(source, input);
        final DefaultQuestCancelerIdentifier identifier = new DefaultQuestCancelerIdentifier(entry.getKey(), entry.getValue());
        return requireSection(identifier, DefaultQuestCancelerIdentifier.CANCELER_SECTION);
    }
}
