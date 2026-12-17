package org.betonquest.betonquest.quest.placeholder.function;

import org.betonquest.betonquest.api.QuestException;
import org.betonquest.betonquest.api.config.quest.QuestPackage;
import org.betonquest.betonquest.api.config.quest.QuestPackageManager;
import org.betonquest.betonquest.api.function.FunctionAssignment;
import org.betonquest.betonquest.api.identifier.FunctionIdentifier;
import org.betonquest.betonquest.api.identifier.IdentifierFactory;
import org.betonquest.betonquest.api.identifier.NoID;
import org.betonquest.betonquest.api.instruction.PlaceholderInstruction;
import org.betonquest.betonquest.api.instruction.argument.parser.DefaultArgumentParsers;
import org.betonquest.betonquest.api.logger.BetonQuestLogger;
import org.betonquest.betonquest.api.service.function.Functions;
import org.betonquest.betonquest.api.service.identifier.Identifiers;
import org.betonquest.betonquest.api.service.item.ItemManager;
import org.betonquest.betonquest.api.service.placeholder.PlaceholderManager;
import org.betonquest.betonquest.api.text.TextParser;
import org.betonquest.betonquest.kernel.registry.quest.IdentifierTypeRegistry;
import org.betonquest.betonquest.lib.instruction.argument.DefaultArgument;
import org.betonquest.betonquest.text.ParsedSectionTextCreator;
import org.bukkit.Server;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Tests for {@link FunctionPlaceholderFactory}.
 */
class FunctionPlaceholderFactoryTest {

    private final QuestPackage pack = mock(QuestPackage.class);

    private final PlaceholderManager placeholderManager = mock(PlaceholderManager.class);

    private final Functions functions = mock(Functions.class);

    private final FunctionIdentifier functionIdentifier = mock(FunctionIdentifier.class);

    private DefaultArgumentParsers parsers;

    @BeforeEach
    @SuppressWarnings("unchecked")
    void setUp() throws QuestException {
        final IdentifierFactory<FunctionIdentifier> identifierFactory = mock(IdentifierFactory.class);
        when(identifierFactory.parseIdentifier(any(), anyString())).thenReturn(functionIdentifier);
        final Identifiers identifiers = new IdentifierTypeRegistry(mock(BetonQuestLogger.class));
        identifiers.register(FunctionIdentifier.class, identifierFactory);
        parsers = new DefaultArgumentParsers(mock(ItemManager.class), mock(IdentifierFactory.class), mock(TextParser.class),
                mock(Server.class), identifiers, mock(ParsedSectionTextCreator.class));
    }

    @Test
    void literal_and_quoted_dotted_arguments_are_passed_unchanged() throws QuestException {
        assertEquals(List.of("5", "-1.1", "a.b.c"), evaluateArguments("%function.{demo.functions.test}.5.{-1.1}.{a.b.c}%"),
                "Literal and quoted arguments must be passed as they are");
    }

    @Test
    void inline_placeholder_arguments_are_resolved() throws QuestException {
        when(placeholderManager.create(any(), eq("%point.reputation.amount%"))).thenReturn(new DefaultArgument<>("42"));
        assertEquals(List.of("42", "prefix 42"),
                evaluateArguments("%function.test.{%point.reputation.amount%}.{prefix %point.reputation.amount%}%"),
                "Inline placeholders must be resolved before they are passed to the function");
    }

    @SuppressWarnings("unchecked")
    private List<String> evaluateArguments(final String instruction) throws QuestException {
        final FunctionAssignment result = mock(FunctionAssignment.class);
        when(result.asString()).thenReturn("result");
        final ArgumentCaptor<List<FunctionAssignment>> captor = ArgumentCaptor.forClass(List.class);
        when(functions.evaluate(eq(functionIdentifier), captor.capture())).thenReturn(result);
        final PlaceholderInstruction placeholderInstruction = new PlaceholderInstruction(placeholderManager,
                mock(QuestPackageManager.class), pack, new NoID(pack), parsers, instruction);

        assertEquals("result", new FunctionPlaceholderFactory(functions).parsePlayerless(placeholderInstruction).getValue(),
                "The function result must be returned");
        return captor.getValue().stream().map(FunctionAssignment::asString).toList();
    }
}
