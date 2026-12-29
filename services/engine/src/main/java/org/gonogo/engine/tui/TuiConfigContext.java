package org.gonogo.engine.tui;

import org.gonogo.engine.config.CandidateProfileConfig;
import org.gonogo.engine.config.CompanyConfig;
import org.gonogo.engine.config.ConfigValidator;
import org.gonogo.engine.config.EngineConfig;
import org.gonogo.engine.config.EvaluationRuntimeConfig;
import org.gonogo.engine.config.FetchWebRuntimeConfig;
import org.gonogo.engine.config.PersonaConfig;
import org.gonogo.engine.config.YamlConfigLoader;
import org.gonogo.engine.exception.ConfigLoadException;
import java.nio.file.Path;
import java.util.List;

public record TuiConfigContext(
        Path configDir,
        List<CompanyConfig> companies,
        List<PersonaConfig> personas,
        List<CandidateProfileConfig> candidateProfiles,
        FetchWebRuntimeConfig fetchWebDefaults,
        EvaluationRuntimeConfig evaluationDefaults
) {
    private static final String DEFAULT_PERSONA_ID = "product_expat_engineer";

    public TuiConfigContext {
        companies = List.copyOf(companies);
        personas = List.copyOf(personas);
        candidateProfiles = List.copyOf(candidateProfiles);
    }

    public static TuiConfigContext load(Path configDir) {
        EngineConfig config = new YamlConfigLoader(configDir).load();
        List<String> validationErrors = new ConfigValidator().validate(config);
        if (!validationErrors.isEmpty()) {
            throw new ConfigLoadException(validationErrors);
        }
        return new TuiConfigContext(
                configDir.normalize(),
                config.companies(),
                config.personas(),
                config.candidateProfiles(),
                config.runtimeSettings().fetchWeb(),
                config.runtimeSettings().evaluation()
        );
    }

    public List<String> companyIds() {
        return companies.stream()
                .map(CompanyConfig::id)
                .toList();
    }

    public List<String> personaIds() {
        return personas.stream()
                .map(PersonaConfig::id)
                .toList();
    }

    public String defaultPersonaId() {
        return personas.stream()
                .map(PersonaConfig::id)
                .filter(DEFAULT_PERSONA_ID::equals)
                .findFirst()
                .orElseGet(() -> personas.isEmpty() ? DEFAULT_PERSONA_ID : personas.getFirst().id());
    }
}
