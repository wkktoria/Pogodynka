package io.github.wkktoria.pogodynka.generator;

import io.github.wkktoria.pogodynka.domain.exception.InvalidLocationException;
import io.github.wkktoria.pogodynka.domain.exception.ReportGenerationProblemException;

public interface ReportGenerator {
    void generate() throws InvalidLocationException, ReportGenerationProblemException;

    void generate(final String filename, final String location) throws InvalidLocationException, ReportGenerationProblemException;
}
