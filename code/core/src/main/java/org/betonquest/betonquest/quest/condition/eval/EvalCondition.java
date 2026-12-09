package org.betonquest.betonquest.quest.condition.eval;

import org.betonquest.betonquest.api.QuestException;
import org.betonquest.betonquest.api.config.quest.QuestPackage;
import org.betonquest.betonquest.api.instruction.Argument;
import org.betonquest.betonquest.api.instruction.Instruction;
import org.betonquest.betonquest.api.profile.OnlineProfile;
import org.betonquest.betonquest.api.profile.Profile;
import org.betonquest.betonquest.api.quest.TypeFactory;
import org.betonquest.betonquest.api.quest.condition.NullableCondition;
import org.betonquest.betonquest.api.quest.condition.PlayerCondition;
import org.betonquest.betonquest.api.quest.condition.PlayerlessCondition;
import org.betonquest.betonquest.api.service.instruction.Instructions;
import org.betonquest.betonquest.kernel.processor.adapter.ConditionAdapter;
import org.betonquest.betonquest.kernel.registry.QuestTypeRegistry;
import org.betonquest.betonquest.kernel.registry.quest.ConditionTypeRegistry;
import org.betonquest.betonquest.kernel.scheduler.SchedulerProvider;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;

/**
 * A condition which evaluates to another condition.
 */
public class EvalCondition implements NullableCondition {

    /**
     * The BetonQuest instructions to use to parse instructions.
     */
    private final Instructions instructions;

    /**
     * The condition type registry providing factories to parse the evaluated instruction.
     */
    private final ConditionTypeRegistry conditionTypeRegistry;

    /**
     * The quest package to relate the condition to.
     */
    private final QuestPackage pack;

    /**
     * The evaluation input.
     */
    private final Argument<String> evaluation;

    /**
     * The scheduler provider to use for synchronous execution.
     */
    private final SchedulerProvider schedulerProvider;

    /**
     * Creates a new Eval condition.
     *
     * @param instructions          the {@link Instructions} to use to parse instructions
     * @param conditionTypeRegistry the condition type registry providing factories to parse the evaluated instruction
     * @param pack                  the quest package to relate the condition to
     * @param evaluation            the evaluation input
     * @param schedulerProvider     the scheduler provider to use for synchronous execution
     */
    public EvalCondition(final Instructions instructions, final ConditionTypeRegistry conditionTypeRegistry,
                         final QuestPackage pack, final Argument<String> evaluation, final SchedulerProvider schedulerProvider) {
        this.instructions = instructions;
        this.conditionTypeRegistry = conditionTypeRegistry;
        this.pack = pack;
        this.evaluation = evaluation;
        this.schedulerProvider = schedulerProvider;
    }

    /**
     * Constructs a condition with a given instruction and returns it.
     *
     * @param instructions          the {@link Instructions} to use to parse instructions
     * @param instruction           the instruction string to parse
     * @param conditionTypeRegistry the condition type registry providing factories to parse the evaluated instruction
     * @param pack                  the quest package to relate the condition to
     * @return the condition
     * @throws QuestException if the condition could not be created
     */
    public static ConditionAdapter createCondition(final Instructions instructions, final QuestTypeRegistry<PlayerCondition, PlayerlessCondition,
            ConditionAdapter> conditionTypeRegistry, final QuestPackage pack, final String instruction) throws QuestException {
        final Instruction conditionInstruction = instructions.create(pack, instruction);
        final TypeFactory<ConditionAdapter> conditionFactory = conditionTypeRegistry.getFactory(conditionInstruction.getPart(0));
        return conditionFactory.parseInstruction(conditionInstruction);
    }

    @Override
    public boolean check(@Nullable final Profile profile) throws QuestException {
        final ConditionAdapter condition = createCondition(instructions, conditionTypeRegistry, pack, evaluation.getValue(profile));
        final Player player = getPlayer(profile);
        if (condition.isPrimaryThreadEnforced() && !isCorrectThread(player)) {
            try {
                final Callable<Boolean> callable = () -> condition.check(profile);
                return (player == null ? schedulerProvider.callSync(callable)
                        : schedulerProvider.callSyncForEntity(player, callable)).get();
            } catch (InterruptedException | ExecutionException e) {
                throw new QuestException("Failed to check condition in primary thread", e);
            }
        }
        return condition.check(profile);
    }

    @Nullable
    private static Player getPlayer(@Nullable final Profile profile) {
        return profile == null ? null : profile.getOnlineProfile().map(OnlineProfile::getPlayer).orElse(null);
    }

    private boolean isCorrectThread(@Nullable final Player player) {
        return player == null ? schedulerProvider.isPrimaryThread() : schedulerProvider.isOwnedByCurrentRegion(player);
    }
}
