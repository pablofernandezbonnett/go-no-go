package org.gonogo.engine.report;

import org.gonogo.engine.decision.EvaluationResult;
import org.gonogo.engine.job.JobInput;

public record BatchEvaluationItem(
        String sourceFile,
        JobInput job,
        EvaluationResult evaluation,
        String jobKey,
        String fingerprint,
        String changeStatus
) {
    public BatchEvaluationItem(String sourceFile, JobInput job, EvaluationResult evaluation) {
        this(sourceFile, job, evaluation, "", "", ChangeStatuses.UNCHANGED);
    }
}
