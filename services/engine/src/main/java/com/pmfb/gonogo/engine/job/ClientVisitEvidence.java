package com.pmfb.gonogo.engine.job;

import java.util.regex.Pattern;

public record ClientVisitEvidence(boolean required, boolean frequencyDisclosed, boolean areaDisclosed) {
    private static final String VISIT_EXPRESSION =
            "(?:(?:client|customer)(?:[- ]site)? visits?|visits? (?:to )?(?:client|customer)(?:s| sites?| offices?))";
    private static final Pattern VISITS = Pattern.compile("(?i)\\b" + VISIT_EXPRESSION + "\\b");
    private static final Pattern NON_REQUIRED_VISITS = Pattern.compile(
            "(?i)\\b(?:no|optional)\\s+(?:(?:mandatory|regular|required|on[- ]site)\\s+)?"
                    + VISIT_EXPRESSION + "\\b"
                    + "|\\b" + VISIT_EXPRESSION + " (?:are |is )?(?:optional|not required|preferred)\\b"
                    + "|\\b(?:prior |previous )?experience (?:with |conducting |performing )?"
                    + VISIT_EXPRESSION + "\\b"
    );
    private static final Pattern FREQUENCY = Pattern.compile(
            "(?i)\\b(?:weekly|biweekly|monthly|quarterly|annually|daily|every other week"
                    + "|(?:once|twice|\\d+(?:\\s*(?:[-–]\\s*\\d+)?\\s+(?:times?|days?))?)"
                    + "\\s+(?:a|per|each)\\s+(?:week|month|quarter|year))\\b"
    );
    private static final Pattern AREA = Pattern.compile(
            "(?i)\\b(?:in|within|around|throughout)\\s+(?:the\\s+)?"
                    + "(?:(?-i:[\\p{Lu}][\\p{L}-]+)|\\d+\\s*(?:km|mi|miles?))\\b"
    );
    private static final Pattern CLAUSE_BOUNDARY = Pattern.compile(
            "[.!?;+\\r\\n]+|(?i)\\b(?:and|with)\\s+(?=(?:remote|(?:on[- ]site\\s+)?(?:client|customer))\\b)"
    );

    public static ClientVisitEvidence from(String text) {
        boolean required = false;
        boolean frequencyDisclosed = false;
        boolean areaDisclosed = false;
        for (String clause : CLAUSE_BOUNDARY.split(text)) {
            if (!VISITS.matcher(clause).find() || NON_REQUIRED_VISITS.matcher(clause).find()) {
                continue;
            }
            required = true;
            frequencyDisclosed |= FREQUENCY.matcher(clause).find();
            areaDisclosed |= AREA.matcher(clause).find();
        }
        return new ClientVisitEvidence(required, frequencyDisclosed, areaDisclosed);
    }
}
