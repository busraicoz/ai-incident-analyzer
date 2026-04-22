package com.ing.workshop.service;

import com.ing.workshop.model.LogDocument;
import com.ing.workshop.service.FailureRateService.SpikeStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static com.ing.workshop.util.IncidentUtils.*;

@Service
public class IncidentService {

    private static final Logger logger = LoggerFactory.getLogger(IncidentService.class);

    private final ChatModel chatModel;
    private final LogRetrievalService logRetrievalService;
    private final FailureRateService failureRateService;

    public IncidentService(ChatModel chatModel, 
                           LogRetrievalService logRetrievalService, 
                           FailureRateService failureRateService) {
        this.chatModel = chatModel;
        this.logRetrievalService = logRetrievalService;
        this.failureRateService = failureRateService;
    }

    /**
     * Step 5: Spike Detection - only analyze if error spike detected.
     * Step 6: Log Retrieval - fetch error logs from Elasticsearch.
     * Step 8: Incident Analysis (RCA) - analyze logs with AI.
     */
    public String analyze() {
        logger.info("Starting incident analysis");

        // Step 5: Check for spike
        SpikeStatus spikeStatus = failureRateService.getSpikeStatus();

        if (!spikeStatus.spikeDetected()) {
            logger.info("No spike detected. Skipping analysis.");
            return buildSkippedResponse(spikeStatus);
        }

        logger.warn("Spike detected! Proceeding with analysis.");
        return performAnalysis();
    }

    /**
     * Step 6: Retrieve error logs from Elasticsearch.
     * Step 8: Analyze each log with AI.
     */
    private String performAnalysis() {
        List<LogDocument> logs = logRetrievalService.getErrorLogs();

        if (logs.isEmpty()) {
            logger.info("No error logs found");
            return "{\"status\": \"no_logs\", \"reason\": \"No error logs found\"}";
        }

        logger.info("Analyzing {} error logs", logs.size());

        List<String> analyses = logs.stream()
                .map(this::analyzeLog)
                .toList();

        return buildReport(logs, analyses);
    }

    /**
     * Step 8: Analyze individual log with structured output, severity, and confidence.
     */
    private String analyzeLog(LogDocument log) {
        logger.debug("Analyzing log from service: {}", log.getServiceName());

        String prompt = buildAnalysisPrompt(log);
        String result = callAI(prompt);

        return result != null ? result : buildFallbackAnalysis(log);
    }

    /**
     * Step 8: Build comprehensive report with summary.
     */
    private String buildReport(List<LogDocument> logs, List<String> analyses) {
        String timestamp = formatTimestamp(new Date());
        String incidents = formatIncidents(analyses);
        String summary = generateSummary(incidents);                           // Step 8
        List<List<Integer>> similarGroups = detectSimilarIncidents(analyses);

        return """
            {
              "summary": {
                "totalIncidents": %d,
                "analysisTimestamp": "%s",
                "overallSummary": "%s",
                "similarIncidentGroups": %s
              },
              "incidents": [
            %s
              ]
            }""".formatted(
                logs.size(), 
                timestamp, 
                escapeJson(summary), 
                formatGroups(similarGroups),
                incidents
            );
    }

    private String buildSkippedResponse(SpikeStatus status) {
        return """
            {
              "status": "skipped",
              "reason": "No error spike detected. Analysis not triggered.",
              "errorCount": %d,
              "threshold": %d
            }
            """.formatted(status.errorCount(), status.threshold());
    }

    /**
     * Step 8: Build AI prompt for RCA with severity and confidence.
     */
    private String buildAnalysisPrompt(LogDocument log) {
        String timestamp = formatTimestamp(new Date(log.getTimestamp()));

        return """
            Act as a Senior SRE. Analyze the error log provided.
            Identify the service at fault, the root cause, and suggested fix.
            Be concise and specific to this single incident.
            Classify severity as SEV1 (Service unavailable), SEV2 (Degraded), or SEV3 (Partial failure).
            Estimate confidence in your analysis from 0.0 to 1.0.
            Return result in JSON format:
            {
              "service": "string",
              "timestamp": "string",
              "message": "string",
              "rootCause": "string",
              "remediation": "string",
              "severity": "string",
              "confidence": "number"
            }

            Log:
            Service: %s
            Timestamp: %s
            Message: %s
            """.formatted(log.getServiceName(), timestamp, log.getMessage());
    }

    /**
     * Step 8: Generate overall summary of all incidents.
     */
    private String generateSummary(String incidentsJson) {
        logger.info("Generating overall summary");

        String prompt = """
            Based on the following incident analyses, provide a 2-sentence summary of what likely caused the outages.
            Focus on identifying common patterns or root causes across all incidents.

            Incidents:
            %s
            """.formatted(incidentsJson);

        return callAI(prompt);
    }

    /**
     * Check if two incidents are similar for deduplication.
     */
    private boolean areIncidentsSimilar(String rca1, String rca2) {
        String prompt = """
            Are the following two incidents likely related?
            Respond with only "Yes" or "No".

            Incident 1:
            %s

            Incident 2:
            %s
            """.formatted(rca1, rca2);

        String result = callAI(prompt);
        return "Yes".equalsIgnoreCase(result != null ? result.trim() : "");
    }

    private String callAI(String prompt) {
        try {
            return chatModel.call(new Prompt(prompt)).getResult().getOutput().getText();
        } catch (Exception e) {
            logger.error("AI call failed: {}", e.getMessage());
            return null;
        }
    }

    /**
     * Incident Deduplication - group similar incidents together.
     */
    private List<List<Integer>> detectSimilarIncidents(List<String> analyses) {
        logger.info("Detecting similar incidents");

        List<List<Integer>> groups = new ArrayList<>();
        boolean[] grouped = new boolean[analyses.size()];

        for (int i = 0; i < analyses.size(); i++) {
            if (grouped[i]) continue;

            List<Integer> group = new ArrayList<>();
            group.add(i);
            grouped[i] = true;

            for (int j = i + 1; j < analyses.size(); j++) {
                if (!grouped[j] && areIncidentsSimilar(analyses.get(i), analyses.get(j))) {
                    group.add(j);
                    grouped[j] = true;
                }
            }

            if (group.size() > 1) {
                groups.add(group);
            }
        }

        logger.info("Found {} similar incident groups", groups.size());
        return groups;
    }


    private String buildFallbackAnalysis(LogDocument log) {
        return """
            {
              "service": "%s",
              "timestamp": "%s",
              "message": "%s",
              "rootCause": "System analysis unavailable",
              "remediation": "Manual review required",
              "severity": "SEV3",
              "confidence": 0.0
            }""".formatted(
                log.getServiceName(),
                formatTimestamp(new Date(log.getTimestamp())),
                escapeJson(log.getMessage())
            );
    }
}
