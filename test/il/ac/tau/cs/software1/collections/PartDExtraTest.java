package il.ac.tau.cs.software1.collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.Test;

/*
 * Additional tests for Part D (Questions 14 - 15).
 */
class PartDExtraTest {

    @Test
    void q14_keyMappedOnlyToEmptySetsHasValueZero() {
        List<Map<Character, Set<String>>> mapsList = List.of(
                Map.of('a', Set.of(), 'b', Set.of("hi")),
                Map.of('a', Set.of()));

        assertEquals(Map.of('a', 0, 'b', 1), CollectionsExercise.processDicts(mapsList));
    }

    @Test
    void q14_emptyDictionariesReturnEmptyMap() {
        List<Map<Character, Set<String>>> mapsList = List.of(Map.of(), Map.of());

        assertTrue(CollectionsExercise.processDicts(mapsList).isEmpty());
    }

    @Test
    void q14_multipleStringsTiedForMaxCount() {
        List<Map<Character, Set<String>>> mapsList = List.of(
                Map.of('k', Set.of("one", "two", "three")),
                Map.of('k', Set.of("two", "three")));

        assertEquals(Map.of('k', 2), CollectionsExercise.processDicts(mapsList));
    }

    @Test
    void q15_emptyListReturnsNewEmptyList() {
        List<Integer> input = List.of();
        List<Integer> sorted = CollectionsExercise.weirdSort(input, 7);

        assertTrue(sorted.isEmpty());
        assertNotSame(input, sorted);
    }

    @Test
    void q15_preservesOrderForSameRemainderIncludingZero() {
        // Remainders mod 5: 10->0, 0->0, 5->0, 12->2, 7->2, 2->2
        // cos(2) < cos(0)
        List<Integer> input = List.of(10, 12, 0, 7, 5, 2);

        assertEquals(List.of(12, 7, 2, 10, 0, 5), CollectionsExercise.weirdSort(input, 5));
    }

    @Test
    void q15_primeTwo() {
        // Remainders mod 2: 0 and 1; cos(1) < cos(0)
        List<Integer> input = List.of(4, 3, 2, 1, 0);

        assertEquals(List.of(3, 1, 4, 2, 0), CollectionsExercise.weirdSort(input, 2));
    }
}
