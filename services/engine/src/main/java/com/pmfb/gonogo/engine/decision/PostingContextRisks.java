package com.pmfb.gonogo.engine.decision;

import com.pmfb.gonogo.engine.job.ClientVisitEvidence;
import com.pmfb.gonogo.engine.job.JobInput;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

final class PostingContextRisks {
    private static final int WIDE_SALARY_RATIO = 2;
    private static final String CLAUSE = "[^.!?;\\r\\n]";
    private static final String AFFIRMATIVE = "(?<!\\bnot )(?<!\\bnever )";

    private static final Pattern ENGINEER_TITLE = insensitive("\\b(?:engineer|developer|programmer)\\b");
    private static final Pattern LEADERSHIP_TITLE = insensitive(
            "\\b(?:lead|staff|principal|manager|head|director|vp|cto|chief|founding)\\b"
    );
    private static final Pattern TECHNICAL_OWNERSHIP = insensitive(
            AFFIRMATIVE + "\\b(?:lead|own|drive|oversee)\\b" + CLAUSE + "{0,70}\\b(?:architecture|technical direction)\\b"
                    + "|" + AFFIRMATIVE + "\\b(?:set standards for code quality|make key technical decisions)\\b"
    );
    private static final Pattern PRODUCTION_OWNERSHIP = insensitive(
            AFFIRMATIVE + "\\b(?:take responsibility for|be accountable for|own|oversee|lead|manage|run)\\b"
                    + CLAUSE + "{0,75}\\b(?:security|data governance|data management|(?:system|production) operations"
                    + "|on[- ]call|production reliability)\\b"
    );
    private static final Pattern COMMERCIAL_OWNERSHIP = insensitive(
            AFFIRMATIVE + "\\b(?:work (?:with|alongside)|partner with|advise) (?:the )?(?:ceo|founders?)\\b"
                    + CLAUSE + "{0,55}\\b(?:business strategy|pricing|market entry|competitive positioning)\\b"
                    + "|" + AFFIRMATIVE + "\\b(?:negotiate|lead|represent)\\b"
                    + CLAUSE + "{0,75}\\b(?:commercial agreements?|oem terms|business discussions?|business negotiations?)\\b"
    );
    private static final Pattern FUTURE_TEAM_MANAGEMENT = insensitive(
            "\\b(?:eventually|over time)\\b" + CLAUSE + "{0,90}\\b(?:manag(?:e|ing)|hir(?:e|ing)|recruit(?:ing)?)\\b"
                    + CLAUSE + "{0,45}\\b(?:engineering team|engineers)\\b"
    );
    private static final Pattern COMPENSATION_DEFERRED = insensitive(
            "(?:" + AFFIRMATIVE + "\\b(?:explain|discuss|disclose|provide|share|confirm)\\b" + CLAUSE + "{0,35}"
                    + "\\b(?:salary|compensation|pay)\\b"
                    + "|\\b(?:salary|compensation|pay)\\b" + CLAUSE + "{0,50}"
                    + "\\b(?:(?:will|can) be|is|are|to be)\\s+"
                    + "(?:explained|discussed|disclosed|provided|shared|confirmed)\\b)"
                    + CLAUSE + "{0,65}\\b(?:during|at|in) (?:the |an? )?interview\\b"
    );
    private static final Pattern BASE_PAY_AMOUNT = insensitive(
            "\\b(?:base salary|base pay)\\s*(?:is\\s+|[:：]\\s*)?(?:(?:JPY|[¥￥])\\s*)?\\d"
    );
    private static final Pattern RESPONSIBILITIES_HEADING = insensitive(
            "(?m)^\\h*(?:responsibilities|key responsibilities|what you(?:'ll| will) do)\\h*[:：]?\\h*$"
    );
    private static final Pattern NEXT_SECTION = insensitive(
            "(?m)^\\h*(?:compensation|salary|(?:required |preferred )?qualifications|requirements|benefits"
                    + "|location and work style)\\h*[:：]?\\h*$"
    );

    private PostingContextRisks() {
    }

    static Map<String, String> detect(JobInput job, String salaryRange, boolean hasPublishedRange) {
        Map<String, String> risks = new LinkedHashMap<>();
        String description = job.description();
        String duties = responsibilities(description);
        boolean broadEngineerRole = ENGINEER_TITLE.matcher(job.title()).find()
                && !LEADERSHIP_TITLE.matcher(job.title()).find()
                && TECHNICAL_OWNERSHIP.matcher(duties).find()
                && PRODUCTION_OWNERSHIP.matcher(duties).find()
                && COMMERCIAL_OWNERSHIP.matcher(duties).find();
        if (broadEngineerRole) {
            String reason = "The engineer role combines technical direction, production responsibility, and business strategy or negotiations.";
            if (FUTURE_TEAM_MANAGEMENT.matcher(duties).find()) {
                reason += " Hiring or team management is also expected later.";
            }
            risks.put(SignalIds.ROLE_SCOPE_BREADTH_RISK, reason);
        }

        if (hasPublishedRange) {
            List<Integer> bounds = SalaryRangeParser.orderedValues(salaryRange);
            boolean wide = bounds.get(0) > 0 && bounds.get(1) >= (long) bounds.get(0) * WIDE_SALARY_RATIO;
            boolean deferred = COMPENSATION_DEFERRED.matcher(description).find();
            if (deferred || (wide && broadEngineerRole && !BASE_PAY_AMOUNT.matcher(description).find())) {
                String reason = wide ? "The advertised salary ceiling is at least twice the minimum. " : "";
                reason += deferred ? "The post leaves compensation details for the interview."
                        : "The post gives no base-pay amount for the advertised scope.";
                risks.put(SignalIds.COMPENSATION_DETAILS_RISK, reason);
            }
        }

        ClientVisitEvidence visits = ClientVisitEvidence.from(job.remotePolicy() + "\n" + description);
        if (visits.required() && (!visits.frequencyDisclosed() || !visits.areaDisclosed())) {
            String missing = !visits.frequencyDisclosed() && !visits.areaDisclosed() ? "frequency and area"
                    : visits.frequencyDisclosed() ? "area" : "frequency";
            risks.put(SignalIds.CLIENT_VISIT_TERMS_UNCLEAR, "The post includes client visits without specifying their "
                    + missing + ".");
        }
        return risks;
    }

    private static String responsibilities(String description) {
        var heading = RESPONSIBILITIES_HEADING.matcher(description);
        if (!heading.find()) {
            return description;
        }
        var next = NEXT_SECTION.matcher(description).region(heading.end(), description.length());
        return description.substring(heading.end(), next.find() ? next.start() : description.length());
    }

    private static Pattern insensitive(String expression) {
        return Pattern.compile(expression, Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);
    }
}
