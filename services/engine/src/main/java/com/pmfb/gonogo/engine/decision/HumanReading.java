package com.pmfb.gonogo.engine.decision;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public record HumanReading(
        HumanReadingLevel accessFit,
        HumanReadingLevel executionFit,
        HumanReadingLevel domainFit,
        HumanReadingLevel opportunityQuality,
        HumanReadingLevel interviewRoi,
        String summary,
        List<String> whyStillInteresting,
        List<String> whyWasteOfTime,
        Map<String, String> fitReasons
) {
    public HumanReading {
        accessFit = accessFit == null ? HumanReadingLevel.MIXED : accessFit;
        executionFit = executionFit == null ? HumanReadingLevel.MIXED : executionFit;
        domainFit = domainFit == null ? HumanReadingLevel.MIXED : domainFit;
        opportunityQuality = opportunityQuality == null ? HumanReadingLevel.MIXED : opportunityQuality;
        interviewRoi = interviewRoi == null ? HumanReadingLevel.MIXED : interviewRoi;
        fitReasons = fitReasons == null ? Map.of() : Collections.unmodifiableMap(new TreeMap<>(fitReasons));
        summary = summary == null ? "" : summary.trim();
        whyStillInteresting = whyStillInteresting == null ? List.of() : List.copyOf(whyStillInteresting);
        whyWasteOfTime = whyWasteOfTime == null ? List.of() : List.copyOf(whyWasteOfTime);
    }

    public static HumanReading empty() {
        return new HumanReading(
                HumanReadingLevel.MIXED,
                HumanReadingLevel.MIXED,
                HumanReadingLevel.MIXED,
                HumanReadingLevel.MIXED,
                HumanReadingLevel.MIXED,
                "",
                List.of(),
                List.of(),
                Map.of()
        );
    }
}
