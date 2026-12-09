package org.betonquest.betonquest.kernel.processor.quest;

import org.betonquest.betonquest.api.QuestException;
import org.betonquest.betonquest.api.identifier.ActionIdentifier;
import org.betonquest.betonquest.api.identifier.ConditionIdentifier;
import org.betonquest.betonquest.api.identifier.IdentifierFactory;
import org.betonquest.betonquest.api.instruction.Argument;
import org.betonquest.betonquest.api.logger.BetonQuestLogger;
import org.betonquest.betonquest.api.profile.Profile;
import org.betonquest.betonquest.api.quest.action.PlayerAction;
import org.betonquest.betonquest.api.service.condition.ConditionManager;
import org.betonquest.betonquest.api.service.instruction.Instructions;
import org.betonquest.betonquest.kernel.processor.adapter.ActionAdapter;
import org.betonquest.betonquest.kernel.registry.quest.ActionTypeRegistry;
import org.betonquest.betonquest.kernel.scheduler.SchedulerProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Tests the ordered asynchronous execution of {@link ActionProcessor}.
 */
@ExtendWith(MockitoExtension.class)
@SuppressWarnings({"PMD.UnitTestAssertionsShouldIncludeMessage", "PMD.UnitTestContainsTooManyAsserts"})
class ActionProcessorAsyncTest {

    @Mock
    private BetonQuestLogger log;

    @Mock
    private SchedulerProvider schedulerProvider;

    @Mock
    private ConditionManager conditionManager;

    @Mock
    private Profile profile;

    @Mock
    private ActionIdentifier firstId;

    @Mock
    private ActionIdentifier secondId;

    private TestActionProcessor processor;

    @BeforeEach
    @SuppressWarnings("unchecked")
    void setUp() throws QuestException {
        when(schedulerProvider.isPrimaryThread()).thenReturn(true);
        when(profile.getOnlineProfile()).thenReturn(Optional.empty());
        processor = new TestActionProcessor(log, mock(IdentifierFactory.class), mock(ActionTypeRegistry.class),
                schedulerProvider, mock(Instructions.class), conditionManager);
    }

    private void register(final ActionIdentifier identifier, final PlayerAction action) throws QuestException {
        processor.register(identifier, adapter(action));
    }

    @SuppressWarnings("unchecked")
    private ActionAdapter adapter(final PlayerAction action) throws QuestException {
        final Argument<List<ConditionIdentifier>> conditions = mock(Argument.class);
        lenient().when(conditions.getValue(any())).thenReturn(List.of());
        return new ActionAdapter(log, conditionManager, mock(ActionIdentifier.class), action, null, conditions);
    }

    @Test
    void pending_action_blocks_the_next_action_and_its_condition() throws QuestException {
        final CompletableFuture<Void> pending = new CompletableFuture<>();
        final List<String> order = new ArrayList<>();
        final PlayerAction first = mock(PlayerAction.class);
        when(first.executeAsync(profile)).thenAnswer(invocation -> {
            order.add("first");
            return pending;
        });
        final PlayerAction second = mock(PlayerAction.class);
        when(second.executeAsync(profile)).thenAnswer(invocation -> {
            order.add("second");
            return CompletableFuture.completedFuture(null);
        });
        register(firstId, first);
        register(secondId, second);
        when(conditionManager.testAll(eq(profile), anyList())).thenReturn(true);

        final boolean result = processor.run(profile, List.of(firstId, secondId));

        assertTrue(result);
        assertEquals(List.of("first"), order, "the dependent action must wait for the pending action");
        verify(conditionManager, times(1)).testAll(eq(profile), anyList());

        pending.complete(null);

        assertEquals(List.of("first", "second"), order, "the dependent action must run exactly once after completion");
        verify(conditionManager, times(2)).testAll(eq(profile), anyList());
    }

    @Test
    void failed_action_does_not_run_the_next_action_and_does_not_hang() throws QuestException {
        final CompletableFuture<Void> pending = new CompletableFuture<>();
        final List<String> order = new ArrayList<>();
        final PlayerAction first = mock(PlayerAction.class);
        when(first.executeAsync(profile)).thenAnswer(invocation -> {
            order.add("first");
            return pending;
        });
        final PlayerAction second = mock(PlayerAction.class);
        register(firstId, first);
        register(secondId, second);
        when(conditionManager.testAll(eq(profile), anyList())).thenReturn(true);

        processor.run(profile, List.of(firstId, secondId));
        pending.completeExceptionally(new CompletionException(new QuestException("teleport failed")));

        assertEquals(List.of("first"), order);
        verify(second, never()).executeAsync(any());
        verify(conditionManager, times(1)).testAll(eq(profile), anyList());
        verify(log).reportException(any(Throwable.class));
    }

    @Test
    void synchronous_actions_run_in_order() throws QuestException {
        final List<String> order = new ArrayList<>();
        final PlayerAction first = mock(PlayerAction.class);
        when(first.executeAsync(profile)).thenAnswer(invocation -> {
            order.add("first");
            return CompletableFuture.completedFuture(null);
        });
        final PlayerAction second = mock(PlayerAction.class);
        when(second.executeAsync(profile)).thenAnswer(invocation -> {
            order.add("second");
            return CompletableFuture.completedFuture(null);
        });
        register(firstId, first);
        register(secondId, second);
        when(conditionManager.testAll(eq(profile), anyList())).thenReturn(true);

        final boolean result = processor.run(profile, List.of(firstId, secondId));

        assertTrue(result);
        assertEquals(List.of("first", "second"), order);
    }

    @Test
    void synchronous_actions_keep_a_false_result() throws QuestException {
        final PlayerAction first = mock(PlayerAction.class);
        when(first.executeAsync(profile)).thenReturn(CompletableFuture.completedFuture(null));
        final PlayerAction second = mock(PlayerAction.class);
        register(firstId, first);
        register(secondId, second);
        when(conditionManager.testAll(eq(profile), anyList())).thenReturn(true, false);

        final boolean result = processor.run(profile, List.of(firstId, secondId));

        assertFalse(result, "a failing condition must keep the false result");
        verify(second, never()).executeAsync(any());
    }

    /**
     * Exposes the action registry to the test.
     */
    @SuppressWarnings("PMD.TestClassWithoutTestCases")
    private static final class TestActionProcessor extends ActionProcessor {

        private TestActionProcessor(final BetonQuestLogger log, final IdentifierFactory<ActionIdentifier> identifierFactory,
                                    final ActionTypeRegistry actionTypeRegistry, final SchedulerProvider schedulerProvider,
                                    final Instructions instructionApi, final ConditionManager conditionManager) {
            super(log, identifierFactory, actionTypeRegistry, schedulerProvider, instructionApi, conditionManager);
        }

        private void register(final ActionIdentifier identifier, final ActionAdapter adapter) {
            values.put(identifier, adapter);
        }
    }
}
