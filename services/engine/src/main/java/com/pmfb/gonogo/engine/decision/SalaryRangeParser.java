package com.pmfb.gonogo.engine.decision;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class SalaryRangeParser {
    private static final Pattern ABBREVIATED_AMOUNT_PATTERN =
            Pattern.compile("(?i)\\d\\s*(?:million|[mk])\\b");
    private static final Pattern NUMBER_PATTERN = Pattern.compile("(\\d{1,3}(?:[,.]\\d{3})+|\\d{6,9})");
    private static final String AMOUNT = "(\\d{1,3}(?:,\\d{3})+|\\d+(?:\\.\\d+)?)";
    private static final String UNIT = "(?:\\s*(million|[mk])\\b)?";
    private static final String CURRENCY = "(?:(?:JPY|USD|EUR|[¥￥$€])\\s*)?";
    private static final Pattern ORDERED_TOKEN_PATTERN = Pattern.compile("(?i)" + AMOUNT + UNIT);
    private static final Pattern RANGE_PATTERN = Pattern.compile(
            "(?i)(?<![\\d.,])(between\\s+" + CURRENCY + ")?" + AMOUNT + UNIT
                    + "(\\s*(?:[-–—~〜～]|\\bto\\b|\\band\\b)\\s*" + CURRENCY + ")"
                    + AMOUNT + UNIT + "(?![\\d.,])"
    );

    private SalaryRangeParser() {
    }

    static List<Integer> orderedValues(String salaryRange) {
        List<Integer> values = new ArrayList<>();
        Matcher matcher = ORDERED_TOKEN_PATTERN.matcher(expandSharedUnit(salaryRange));
        while (matcher.find()) {
            String numberRaw = matcher.group(1);
            String suffixRaw = matcher.group(2);
            if (numberRaw == null || numberRaw.isBlank()) {
                continue;
            }

            String normalized = numberRaw.replace(",", "");
            double baseValue;
            try {
                baseValue = Double.parseDouble(normalized);
            } catch (NumberFormatException ignored) {
                continue;
            }

            int value = (int) Math.round(baseValue);
            if ("m".equalsIgnoreCase(suffixRaw) || "million".equalsIgnoreCase(suffixRaw)) {
                value = (int) Math.round(baseValue * 1_000_000d);
            } else if ("k".equalsIgnoreCase(suffixRaw)) {
                value = (int) Math.round(baseValue * 1_000d);
            }
            values.add(value);
        }
        return values;
    }

    static int benchmarkYen(String salaryRange, boolean conservativeRange) {
        List<Integer> orderedValues = orderedValues(salaryRange);
        if (orderedValues.size() >= 2) {
            int lowest = orderedValues.get(0);
            int highest = orderedValues.get(orderedValues.size() - 1);
            if (lowest <= highest) {
                int ratioDivisor = conservativeRange ? 4 : 2;
                return lowest + ((highest - lowest) / ratioDivisor);
            }
        }
        return upperBoundYen(salaryRange);
    }

    static int upperBoundYen(String salaryRange) {
        if (salaryRange.isBlank()) {
            return 0;
        }

        if (ABBREVIATED_AMOUNT_PATTERN.matcher(salaryRange).find()) {
            return orderedValues(salaryRange).stream().mapToInt(Integer::intValue).max().orElse(0);
        }

        int maxNumber = 0;
        Matcher numberMatcher = NUMBER_PATTERN.matcher(salaryRange);
        while (numberMatcher.find()) {
            String raw = numberMatcher.group(1).replace(",", "").replace(".", "");
            int value = Integer.parseInt(raw);
            if (value > maxNumber) {
                maxNumber = value;
            }
        }
        return maxNumber;
    }

    private static String expandSharedUnit(String salaryRange) {
        return RANGE_PATTERN.matcher(salaryRange).replaceAll(range -> {
            String left = range.group(2);
            String leftUnit = range.group(3);
            String separator = range.group(4);
            String right = range.group(5);
            String rightUnit = range.group(6);
            if (range.group(1) == null && separator.stripLeading().regionMatches(true, 0, "and", 0, 3)) {
                return Matcher.quoteReplacement(range.group());
            }
            if (leftUnit == null && rightUnit != null && isAbbreviatedAmount(left)) {
                String prefix = range.group(1) == null ? "" : range.group(1);
                return Matcher.quoteReplacement(prefix + left + " " + rightUnit + separator + right + " " + rightUnit);
            }
            if (rightUnit == null && leftUnit != null && isAbbreviatedAmount(right)) {
                return Matcher.quoteReplacement(range.group() + " " + leftUnit);
            }
            return Matcher.quoteReplacement(range.group());
        });
    }

    private static boolean isAbbreviatedAmount(String amount) {
        return !amount.contains(",") && Double.parseDouble(amount) < 1_000;
    }
}
