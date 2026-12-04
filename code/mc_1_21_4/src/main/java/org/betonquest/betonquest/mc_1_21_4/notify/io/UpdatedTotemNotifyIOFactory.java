package org.betonquest.betonquest.mc_1_21_4.notify.io;

import org.betonquest.betonquest.api.QuestException;
import org.betonquest.betonquest.api.config.quest.QuestPackage;
import org.betonquest.betonquest.api.service.placeholder.PlaceholderManager;
import org.betonquest.betonquest.notify.NotifyIO;
import org.betonquest.betonquest.notify.NotifyIOFactory;
import org.betonquest.betonquest.notify.io.TotemNotifyIO;
import org.jetbrains.annotations.Nullable;

import java.util.Map;

/**
 * Factory to create {@link TotemNotifyIO}s.
 */
public class UpdatedTotemNotifyIOFactory implements NotifyIOFactory {

    /**
     * The {@link PlaceholderManager} to create and resolve placeholders.
     */
    private final PlaceholderManager placeholders;

    /**
     * Create a new Totem Notify IO factory.
     *
     * @param placeholderManager the {@link PlaceholderManager} to create and resolve placeholders
     */
    public UpdatedTotemNotifyIOFactory(final PlaceholderManager placeholderManager) {
        this.placeholders = placeholderManager;
    }

    @Override
    public NotifyIO create(@Nullable final QuestPackage pack, final Map<String, String> categoryData) throws QuestException {
        return new UpdatedTotemNotifyIO(placeholders, pack, categoryData);
    }
}
