package org.betonquest.betonquest.mc_1_20_6.quest.placeholder.experience;

import org.bukkit.entity.Player;

import java.util.function.Function;

/**
 * The different modes for the experience placeholder.
 */
public enum ExperienceMode {

    /**
     * Returns the total experience points of the player.
     */
    TOTAL(player -> String.valueOf(player.calculateTotalExperiencePoints())),

    /**
     * Returns the level of the player.
     */
    LEVEL(player -> String.valueOf(player.getLevel())),

    /**
     * Returns the experience points needed for the next level of the player.
     */
    NEXT(player -> String.valueOf(player.getExperiencePointsNeededForNextLevel())),

    /**
     * Returns the progress of the player's experience towards the next level.
     */
    PROGRESS(player -> String.valueOf(player.getExp()));

    /**
     * The function that maps a player to the value of the experience mode.
     */
    private final Function<Player, String> playerMapper;

    ExperienceMode(final Function<Player, String> playerMapper) {
        this.playerMapper = playerMapper;
    }

    /**
     * Returns the value of the experience mode for the given player.
     *
     * @param player the player
     * @return the value of the experience mode
     */
    public String getValue(final Player player) {
        return playerMapper.apply(player);
    }
}
