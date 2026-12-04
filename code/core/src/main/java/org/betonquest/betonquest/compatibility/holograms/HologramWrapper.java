package org.betonquest.betonquest.compatibility.holograms;

import org.betonquest.betonquest.api.config.quest.QuestPackage;
import org.betonquest.betonquest.api.identifier.ConditionIdentifier;
import org.betonquest.betonquest.api.instruction.Argument;
import org.betonquest.betonquest.api.logger.QuestExceptionHandler;
import org.betonquest.betonquest.api.profile.OnlineProfile;
import org.betonquest.betonquest.api.profile.Profile;
import org.betonquest.betonquest.api.profile.ProfileProvider;
import org.betonquest.betonquest.api.service.condition.ConditionManager;
import org.betonquest.betonquest.compatibility.holograms.lines.AbstractLine;
import org.bukkit.Location;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Wrapper class for {@link BetonHologram} that stores data parsed from hologram configuration.
 *
 * @param handler          A {@link QuestExceptionHandler} instance for this class.
 * @param conditionManager The {@link ConditionManager} instance to check conditions.
 * @param profileProvider  The {@link ProfileProvider} instance to get a profile from.
 * @param holograms        A list of actual hologram
 * @param interval         Interval in ticks that lie between updates to the visibility and content
 * @param staticContent    Indicates whether the displayed content of the hologram is changing after a while.
 *                         HolographicDisplays placeholders are not updated BetonQuest, it does not make a hologram flexible.
 *                         However, content updates such as refreshing the top list do.
 *                         <p>
 *                         If <code>true</code>, {@link HologramWrapper#updateContent()} will end instantly to not cause
 *                         an unneeded load.
 * @param conditionList    List of all specified conditions. Hologram will only be visible if all conditions are met. If
 *                         none are specified, the hologram will be visible at all times.
 *                         <p>
 *                         If empty, {@link HologramWrapper#updateVisibility()} will end instantly to not cause
 *                         an unneeded load.
 * @param cleanedLines     List of validated lines. Used by {@link #updateContent()} to update content without
 *                         revalidating content and dealing with potential errors.
 * @param questPackage     {@link QuestPackage} in which the hologram is specified in.
 * @param maxRange         The maximum range in which the hologram is visible.
 */
public record HologramWrapper(QuestExceptionHandler handler, ConditionManager conditionManager,
                              ProfileProvider profileProvider,
                              int interval, List<BetonHologram> holograms, boolean staticContent,
                              List<ConditionIdentifier> conditionList, List<AbstractLine> cleanedLines,
                              QuestPackage questPackage, Argument<Number> maxRange) {

    /**
     * Checks whether all conditions are met by a players and displays or hides the hologram.
     */
    public void updateVisibility() {
        if (isUnconditionallyVisible()) {
            for (final BetonHologram hologram : holograms) {
                hologram.showAll();
            }
            return;
        }
        for (final OnlineProfile onlineProfile : profileProvider.getOnlineProfiles()) {
            updateVisibilityForPlayer(onlineProfile);
        }
    }

    /**
     * Checks whether the hologram is always visible without evaluating any conditions or range.
     *
     * @return {@code true} if the hologram has no conditions and no maximum range
     */
    public boolean isUnconditionallyVisible() {
        return cleanedLines.isEmpty() && getMaxRangeFromArgument(null) <= 0;
    }

    /**
     * Update the visibility for a particular player.
     *
     * @param profile The online player's profile.
     */
    public void updateVisibilityForPlayer(final OnlineProfile profile) {
        final boolean conditionsMet = conditionManager.testAll(profile, conditionList);
        for (final BetonHologram hologram : holograms) {
            if (conditionsMet && !isPlayerOutOfRange(profile, hologram)) {
                hologram.show(profile.getPlayer());
            } else {
                hologram.hide(profile.getPlayer());
            }
        }
    }

    /**
     * Checks if the player is out of range from the specified hologram.
     *
     * @param profile  The online profile of the player.
     * @param hologram The hologram to check the distance from.
     * @return {@code true} if the player is out of range, {@code false} otherwise.
     */
    public boolean isPlayerOutOfRange(final OnlineProfile profile, final BetonHologram hologram) {
        final int maxRange = getMaxRangeFromArgument(profile);
        if (maxRange > 0) {
            final Location playerLocation = profile.getPlayer().getLocation();
            final Location hologramLocation = hologram.getLocation();

            if (!playerLocation.getWorld().equals(hologramLocation.getWorld())) {
                return true;
            }
            final double distanceSquared = playerLocation.distanceSquared(hologramLocation);
            final double maxRangeSquared = maxRange * maxRange;

            return distanceSquared > maxRangeSquared;
        }
        return false;
    }

    /**
     * Fills the hologram with content. Called after a hologram is first created or if plugin is reloaded.
     */
    public void initialiseContent() {
        for (final BetonHologram betonHologram : holograms) {
            initialiseContent(betonHologram);
        }
    }

    /**
     * Fills a single hologram with content. Called after a hologram is first created or if plugin is reloaded.
     *
     * @param hologram the hologram to fill with content
     */
    public void initialiseContent(final BetonHologram hologram) {
        hologram.clear();
        final int length = cleanedLines.stream().mapToInt(AbstractLine::getLinesAdded).sum();
        hologram.createLines(0, length);
        int index = 0;
        for (final AbstractLine line : cleanedLines) {
            final int finalIndex = index;
            handler.handle(() -> line.setLine(hologram, finalIndex));
            index += line.getLinesAdded();
        }
    }

    /**
     * Updates the content if necessary.
     */
    public void updateContent() {
        for (final BetonHologram hologram : holograms) {
            updateContent(hologram);
        }
    }

    /**
     * Updates the content of a single hologram if necessary.
     *
     * @param hologram the hologram to update
     */
    public void updateContent(final BetonHologram hologram) {
        if (staticContent) {
            return;
        }

        int index = 0;
        for (final AbstractLine line : cleanedLines) {
            if (line.isNotStaticText()) {
                final int finalIndex = index;
                handler.handle(() -> line.setLine(hologram, finalIndex));
            }
            index += line.getLinesAdded();
        }
    }

    /**
     * Updates the hologram contents for a specific player.
     *
     * @param profile The online profile of the player.
     */
    public void updateContent(final OnlineProfile profile) {
        updateContent();
        holograms.forEach(betonHologram -> betonHologram.update(profile.getPlayer()));
    }

    private int getMaxRangeFromArgument(@Nullable final Profile profile) {
        return handler.handle(() -> this.maxRange.getValue(profile).intValue(), 0);
    }
}
