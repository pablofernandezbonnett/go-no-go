package org.gonogo.engine;

import org.gonogo.engine.decision.EvaluationResult;
import org.gonogo.engine.job.JobInput;
import java.util.List;

record EvaluateInputAnalysis(
        String generatedAt,
        String personaId,
        String candidateProfileId,
        SourceDetails source,
        JobInput jobInput,
        EvaluationResult evaluation,
        List<String> normalizationWarnings
) {
    EvaluateInputAnalysis {
        normalizationWarnings = List.copyOf(normalizationWarnings);
    }

    record SourceDetails(
            String kind,
            String url,
            String file,
            String rawText
    ) {
    }
}
