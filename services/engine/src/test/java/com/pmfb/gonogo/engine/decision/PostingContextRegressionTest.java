package com.pmfb.gonogo.engine.decision;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.pmfb.gonogo.engine.job.JobInput;
import com.pmfb.gonogo.engine.job.RawJobParser;
import java.util.List;
import org.junit.jupiter.api.Test;

final class PostingContextRegressionTest {
    private static final String AI_ENGINEER_POSTING = """
            Now hiring
            AI ENGINEER
            From AI development to technology strategy and business building.
            Annual salary: JPY 3.75–12.00 million
            Work style
            Remote work + client visits
            Responsibilities
            Own the technology behind our products and take part in building the business.
            Lead technical architecture design and improvements across our products
            Set standards for code quality and development processes, and make key technical decisions
            Work alongside the CEO on business strategy, including pricing, market entry and competitive positioning
            Represent the technical team in business discussions and negotiations, such as OEM terms
            Take responsibility for security, data management and reliable system operations
            Eventually take responsibility for recruiting, developing and managing the engineering team
            Compensation
            Annual salary: JPY 3.75–12.00 million
            We will explain compensation details and the breakdown during the interview.
            Required qualifications
            Experience developing with Python
            At least three years of professional development experience
            Location and work style
            Hybrid work combining remote work and on-site client visits.
            """;

    @Test
    void flagsCompoundResponsibilitiesAndUnclearTermsFromRawPosting() {
        JobInput job = new RawJobParser().parse(AI_ENGINEER_POSTING, null, null).jobInput();
        EvaluationResult result = evaluate(job);

        assertEquals("Hybrid", job.remotePolicy());
        assertEquals("Unspecified", job.location());
        assertTrue(result.riskSignals().containsAll(List.of(
                SignalIds.ROLE_SCOPE_BREADTH_RISK,
                SignalIds.COMPENSATION_DETAILS_RISK,
                SignalIds.CLIENT_VISIT_TERMS_UNCLEAR
        )));
        assertTrue(result.positiveSignals().contains(SignalIds.HYBRID_WORK));
        assertFalse(result.positiveSignals().contains(SignalIds.SALARY_TRANSPARENCY));
        assertFalse(result.riskSignals().contains(SignalIds.SALARY_LOW_CONFIDENCE));
        assertTrue(result.hardRejectReasons().isEmpty());
        assertTrue(result.reasoning().stream().anyMatch(reason -> reason.contains("management is also expected later")));
        assertTrue(result.humanReading().whyWasteOfTime().stream()
                .anyMatch(reason -> reason.contains("compensation details for the interview")));
    }

    @Test
    void acceptsEngineeringOwnershipAndDisclosedClientVisits() {
        JobInput job = new RawJobParser().parse("""
                Title: AI Engineer
                Salary: JPY 6–12 million
                Base salary: JPY 6–12 million, with band placement based on leveling.
                Work style: Remote work with client visits once a month within Tokyo.
                Responsibilities
                Lead technical architecture design and take responsibility for production reliability.
                Work alongside the CEO on the technical roadmap.
                Preferred qualifications
                Experience with pricing and business negotiations.
                """, "Example Co", null).jobInput();
        EvaluationResult result = evaluate(job);

        assertEquals("Hybrid", job.remotePolicy());
        assertTrue(result.positiveSignals().containsAll(List.of(SignalIds.SALARY_TRANSPARENCY, SignalIds.HYBRID_WORK)));
        assertFalse(result.riskSignals().contains(SignalIds.ROLE_SCOPE_BREADTH_RISK));
        assertFalse(result.riskSignals().contains(SignalIds.COMPENSATION_DETAILS_RISK));
        assertFalse(result.riskSignals().contains(SignalIds.CLIENT_VISIT_TERMS_UNCLEAR));
    }

    @Test
    void preservesRemoteWorkWhenClientVisitsAreOptionalAndExtractsUnlabeledRange() {
        JobInput job = new RawJobParser().parse("""
                Title: AI Engineer
                Pay for this position is JPY 3.75–12.00 million per year.
                Work style: Remote.
                Visits to clients are optional.
                Previous experience conducting client visits is preferred.
                """, "Example Co", null).jobInput();

        assertEquals("Remote", job.remotePolicy());
        assertEquals("JPY 3.75–12.00 million", job.salaryRange());
        assertFalse(evaluate(job).riskSignals().contains(SignalIds.CLIENT_VISIT_TERMS_UNCLEAR));
    }

    @Test
    void doesNotTreatTheRemoteScheduleAsTheVisitFrequency() {
        JobInput job = new RawJobParser().parse("""
                Title: AI Engineer
                Salary: JPY 8–10 million
                Work style: Remote work three days per week + client visits in Tokyo.
                """, "Example Co", null).jobInput();
        EvaluationResult result = evaluate(job);

        assertTrue(result.riskSignals().contains(SignalIds.CLIENT_VISIT_TERMS_UNCLEAR));
        assertTrue(result.reasoning().contains("The post includes client visits without specifying their frequency."));
    }

    private EvaluationResult evaluate(JobInput job) {
        return new DecisionEngineV1().evaluate(
                job, DecisionTestFixtureSupport.defaultPersona(), DecisionTestFixtureSupport.defaultConfig()
        );
    }
}
