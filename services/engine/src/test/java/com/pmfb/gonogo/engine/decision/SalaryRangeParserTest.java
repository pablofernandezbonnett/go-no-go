package com.pmfb.gonogo.engine.decision;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.Test;

final class SalaryRangeParserTest {
    @Test
    void sharesAnAbbreviatedUnitAcrossBothBounds() {
        for (String range : List.of(
                "JPY 3.75–12.00 million",
                "JPY 3.75 million–12.00",
                "JPY 3.75M–12.00M",
                "between JPY 3.75 and 12.00 million"
        )) {
            assertEquals(List.of(3_750_000, 12_000_000), SalaryRangeParser.orderedValues(range), range);
            assertEquals(7_875_000, SalaryRangeParser.benchmarkYen(range, false), range);
            assertEquals(12_000_000, SalaryRangeParser.upperBoundYen(range), range);
        }
    }

    @Test
    void preservesReversedRangesAndFullYenAmounts() {
        assertEquals(List.of(12_000_000, 3_750_000), SalaryRangeParser.orderedValues("JPY 12–3.75 million"));
        assertEquals(List.of(750_000, 1_000_000), SalaryRangeParser.orderedValues("¥750,000–1 million"));
        assertEquals(List.of(750_000, 1_000_000), SalaryRangeParser.orderedValues("¥750000–1 million"));
        assertEquals(List.of(500_000, 800_000), SalaryRangeParser.orderedValues("¥500–800k"));
        assertEquals(800_000, SalaryRangeParser.upperBoundYen("¥500–800k"));
    }
}
