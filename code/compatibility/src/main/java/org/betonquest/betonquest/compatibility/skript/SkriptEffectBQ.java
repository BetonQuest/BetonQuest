package org.betonquest.betonquest.compatibility.skript;

import ch.njol.skript.lang.Effect;
import ch.njol.skript.lang.Expression;
import ch.njol.skript.lang.SkriptParser.ParseResult;
import ch.njol.util.Kleenean;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import org.betonquest.betonquest.BetonQuest;
import org.betonquest.betonquest.api.BetonQuestApi;
import org.betonquest.betonquest.api.QuestException;
import org.betonquest.betonquest.api.identifier.ActionIdentifier;
import org.betonquest.betonquest.api.identifier.IdentifierFactory;
import org.betonquest.betonquest.api.logger.BetonQuestLogger;
import org.betonquest.betonquest.api.profile.ProfileProvider;
import org.betonquest.betonquest.kernel.scheduler.SchedulerProvider;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.jetbrains.annotations.Nullable;

/**
 * Skript effect, which fires specified BetonQuest's action.
 */
@SuppressWarnings("NullAway.Init")
public class SkriptEffectBQ extends Effect {

    /**
     * Custom {@link BetonQuestLogger} instance for this class.
     */
    private final BetonQuestLogger log;

    /**
     * The BetonQuest instance.
     */
    private final BetonQuestApi betonQuestApi;

    /**
     * The scheduler to run the action on.
     */
    private final SchedulerProvider schedulerProvider;

    /**
     * The action identifier to be fired.
     */
    private Expression<String> action;

    /**
     * The player for whom the action is fired.
     */
    private Expression<Player> player;

    /**
     * Constructs a new SkriptEffect for BetonQuest actions.
     */
    public SkriptEffectBQ() {
        super();
        this.betonQuestApi = BetonQuest.getInstance().getBetonQuestApi();
        this.schedulerProvider = BetonQuest.getInstance().getComponentLoader().get(SchedulerProvider.class);
        this.log = betonQuestApi.loggerFactory().create(getClass());
    }

    @SuppressWarnings("unchecked")
    @Override
    public boolean init(final Expression<?>[] exprs, final int matchedPattern, final Kleenean isDelayed, final ParseResult parseResult) {
        this.action = (Expression<String>) exprs[0];
        this.player = (Expression<Player>) exprs[1];
        return true;
    }

    @Override
    @SuppressFBWarnings("NP_PARAMETER_MUST_BE_NONNULL_BUT_MARKED_AS_NULLABLE")
    public String toString(@Nullable final Event event, final boolean debug) {
        final Player single = player.getSingle(event);
        return "fire %s for %s".formatted(this.action, single == null ? "null" : single.getName());
    }

    @Override
    protected void execute(final Event event) {
        final Player single = player.getSingle(event);
        final Runnable task = () -> {
            final String actionID = action.getSingle(event);
            try {
                final ProfileProvider profileProvider = betonQuestApi.profiles();
                final IdentifierFactory<ActionIdentifier> actionIdentifierFactory =
                        betonQuestApi.identifiers().getFactory(ActionIdentifier.class);
                betonQuestApi.actions().manager().run(single == null ? null : profileProvider.getProfile(single),
                        actionIdentifierFactory.parseIdentifier(null, actionID));
            } catch (final QuestException e) {
                log.warn("Error when running Skript event - could not load '%s' action: %s"
                        .formatted(actionID, e.getMessage()), e);
            }
        };
        if (single == null) {
            schedulerProvider.runTask(task);
        } else {
            schedulerProvider.runTaskForEntity(single, task);
        }
    }
}
