package org.betonquest.betonquest.quest.placeholder.point;

import org.betonquest.betonquest.api.QuestException;
import org.betonquest.betonquest.api.instruction.Argument;
import org.betonquest.betonquest.api.profile.Profile;
import org.betonquest.betonquest.api.quest.placeholder.PlayerPlaceholder;
import org.betonquest.betonquest.data.PlayerDataStorage;

/**
 * Allows you to display total amount of points or amount of points remaining to
 * some other amount.
 */
public class PointPlaceholder extends AbstractPointPlaceholder<PlayerDataStorage> implements PlayerPlaceholder {

    /**
     * Creates a new PointPlaceholder.
     *
     * @param playerData the data holder
     * @param category   the category of the point
     * @param amount     the number to calculate the point to
     * @param type       the type of how the points should be calculated
     */
    public PointPlaceholder(final PlayerDataStorage playerData, final Argument<String> category, final int amount, final PointCalculationType type) {
        super(playerData, category, amount, type);
    }

    @Override
    public String getValue(final Profile profile) throws QuestException {
        return getValueFor(data.get(profile).points().get(category.getValue(profile)).orElse(0));
    }
}
