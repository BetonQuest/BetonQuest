package org.betonquest.betonquest.quest.placeholder.held.readers;

import org.betonquest.betonquest.api.QuestException;
import org.betonquest.betonquest.api.instruction.argument.parser.NumberParser;

import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.IntStream;

/**
 * This class represents a predicate that checks if a given index is within a specified range.
 * <p>
 * The predicate is constructed based on a string input that specifies the range of indices to be considered valid.
 * The input string can contain individual indices or ranges separated by commas. For example, "1,3-5,7" would
 * consider indices 1, 3, 4, 5, and 7 as valid.
 * <p>
 * The predicate can be used to filter a list of indices, returning only those that fall within the specified range.
 * <p>
 * The predicate is constructed by parsing the input string and creating a series of nested predicates that check if
 * a given index falls within the specified range. The resulting predicate can be used to filter a list of indices,
 * returning only those that fall within the specified range.
 */
public final class RangePredicate implements Predicate<Integer> {

    /**
     * This predicate is used to determine if a given index is within a specified range.
     */
    private final Predicate<Integer> predicate;

    /**
     * Creates a predicate that selects the indices specified by the input.
     *
     * @param ranges comma-separated indices or inclusive ranges
     * @throws QuestException if a range is invalid
     */
    public RangePredicate(final String ranges) throws QuestException {
        this.predicate = parse(ranges);
    }

    /**
     * Selects elements from the list based on the given selection predicate.
     * Returns a comma-separated string of selected elements.
     *
     * @param list      the list to select elements from
     * @param selection the selection predicate
     * @param mapper    the mapper function to convert elements to strings
     * @param <T>       the type of elements in the list
     * @return an optional string containing the comma-separated selected elements, or empty if none are selected
     */
    public static <T> Optional<String> processSelection(final List<T> list, final Predicate<Integer> selection,
                                                        final Function<T, String> mapper) {
        final List<String> selected = IntStream.range(0, list.size())
                .filter(selection::test)
                .mapToObj(list::get)
                .map(mapper)
                .toList();
        return selected.isEmpty() ? Optional.empty() : Optional.of(String.join(",", selected));
    }

    private Predicate<Integer> parse(final String ranges) throws QuestException {
        if (ranges.isBlank()) {
            return index -> true;
        }
        final String[] split = ranges.split(",");
        Predicate<Integer> root = index -> false;
        for (final String element : split) {
            root = element.contains("-") ? range(root, element) : exact(root, element);
        }
        return root;
    }

    private Predicate<Integer> exact(final Predicate<Integer> root, final String element) throws QuestException {
        final int index = NumberParser.DEFAULT.apply(element).intValue();
        return root.or(sourceIndex -> sourceIndex == index);
    }

    private Predicate<Integer> range(final Predicate<Integer> root, final String element) throws QuestException {
        if (!element.matches("\\d+-\\d+")) {
            throw new QuestException("Invalid range format: " + element);
        }
        final String[] range = element.split("-");
        final int start = NumberParser.DEFAULT.apply(range[0]).intValue();
        final int end = NumberParser.DEFAULT.apply(range[1]).intValue();
        if (start > end) {
            throw new QuestException("Invalid range format, start is greater than end: " + element);
        }
        return root.or(index -> index >= start && index <= end);
    }

    @Override
    public boolean test(final Integer index) {
        return predicate.test(index);
    }
}
