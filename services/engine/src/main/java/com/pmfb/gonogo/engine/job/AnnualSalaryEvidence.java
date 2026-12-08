package com.pmfb.gonogo.engine.job;

import java.math.BigDecimal;
import java.text.Normalizer;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

record AnnualSalaryEvidence(Optional<String> range, boolean hasUnresolvedBands) {
    private static final String NUMBER = "\\d+(?:,\\d{3})*(?:\\.\\d+)?";
    private static final String SEPARATOR = "\\s*(?:[-–—~〜～]|\\bto\\b)\\s*";
    private static final String AMOUNT = "(?:(?:JPY|USD|EUR|[¥$€])\\s*)?" + NUMBER
            + "(?:\\s*(?:million|[mk])\\b)?";
    private static final Pattern ENGLISH_RANGE = Pattern.compile(
            "(?i)\\bannual\\s+(?:salary|pay|compensation)(?:\\s+range)?\\s*:\\s*("
                    + AMOUNT + SEPARATOR + AMOUNT + "(?:\\s+(?:yen|JPY)\\b)?)(?![\\d.,])"
    );
    private static final Pattern JAPANESE_RANGE = Pattern.compile(
            "[【〖\\[]?(?:想定年収|年収|年俸)[】〗\\]]?\\s*[:：]?\\s*(?:\\R\\s*)?("
                    + NUMBER + ")\\s*(万?円)?" + SEPARATOR + "(" + NUMBER + ")\\s*(万?円)"
    );
    private static final Pattern ROLE_FIELD = Pattern.compile(
            "(?im)^\\h*(?:役割\\h*[:：]?|(?:role level|job level)\\h*[:：])\\s*"
                    + "(メンバー|リーダー|member|lead(?:er)?|junior|senior|staff|principal)(?:\\h*クラス)?\\h*$"
    );
    private static final Pattern BAND_LABEL = Pattern.compile(
            "(?i)(?:[■●]\\h*(メンバー|リーダー)(?:\\h*クラス)?|[■●]\\h*(総合職|事務職)"
                    + "|^\\h*([a-z]+)\\h+(?:band|class)\\h*:)"
    );
    private static final Pattern SALARY_OR_BAND = Pattern.compile(
            BAND_LABEL.pattern() + "|" + JAPANESE_RANGE.pattern() + "|" + ENGLISH_RANGE.pattern(),
            Pattern.CASE_INSENSITIVE | Pattern.MULTILINE
    );

    static AnnualSalaryEvidence from(List<String> lines) {
        String text = Normalizer.normalize(String.join("\n", lines), Normalizer.Form.NFKC);
        Matcher roleField = ROLE_FIELD.matcher(text);
        String role = roleField.find() ? normalizeRole(roleField.group(1)) : "";
        Set<String> ranges = new LinkedHashSet<>();
        Set<String> matchingRanges = new LinkedHashSet<>();
        Set<String> unscopedRanges = new LinkedHashSet<>();
        String currentBand = "";
        Matcher token = SALARY_OR_BAND.matcher(text);
        while (token.find()) {
            Matcher band = BAND_LABEL.matcher(token.group());
            if (band.matches()) {
                currentBand = normalizeRole(band.group(1) != null ? band.group(1)
                        : band.group(2) != null ? band.group(2) : band.group(3));
                continue;
            }
            String range = readRange(token.group());
            ranges.add(range);
            if (currentBand.isEmpty()) {
                unscopedRanges.add(range);
            }
            if (!role.isEmpty() && role.equals(currentBand)) {
                matchingRanges.add(range);
            }
        }
        Set<String> applicable = ranges;
        if (!role.isEmpty()) {
            applicable = matchingRanges.isEmpty() ? unscopedRanges : matchingRanges;
        }
        return new AnnualSalaryEvidence(
                applicable.size() == 1 ? Optional.of(applicable.iterator().next()) : Optional.empty(),
                applicable.size() > 1 || (applicable.isEmpty() && !ranges.isEmpty())
        );
    }

    private static String readRange(String value) {
        Matcher japanese = JAPANESE_RANGE.matcher(value);
        if (japanese.matches()) {
            String upperUnit = japanese.group(4);
            String lowerUnit = japanese.group(2) == null ? upperUnit : japanese.group(2);
            return "JPY " + yen(japanese.group(1), lowerUnit) + "–" + yen(japanese.group(3), upperUnit);
        }
        Matcher english = ENGLISH_RANGE.matcher(value);
        if (!english.matches()) {
            throw new IllegalStateException("Expected an annual salary range");
        }
        return english.group(1);
    }

    private static String yen(String number, String unit) {
        BigDecimal amount = new BigDecimal(number.replace(",", ""));
        return ("万円".equals(unit) ? amount.movePointRight(4) : amount).stripTrailingZeros().toPlainString();
    }

    private static String normalizeRole(String value) {
        return switch (value.toLowerCase(Locale.ROOT)) {
            case "メンバー" -> "member";
            case "リーダー", "lead" -> "leader";
            default -> value.toLowerCase(Locale.ROOT);
        };
    }
}
