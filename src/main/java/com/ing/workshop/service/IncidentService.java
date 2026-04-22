package com.ing.workshop.service;

import com.ing.workshop.model.LogDocument;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.stereotype.Service;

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
        //TODO: implement the Step 5, Step 6 and Step 8 logic here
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

        return """
            {
              "summary": {
                "totalIncidents": %d,
                "analysisTimestamp": "%s",
                "overallSummary": "%s"
                              },
              "incidents": [
            %s
              ]
            }""".formatted(
                logs.size(), 
                timestamp, 
                escapeJson(summary), 
                incidents
            );
    }

    /**
     * Step 8: Build AI prompt for RCA with severity and confidence.
     */
    private String buildAnalysisPrompt(LogDocument log) {
        String timestamp = formatTimestamp(new Date(log.getTimestamp()));
        //TODO: implement the prompt construction logic here to include log details, severity, and confidence
        return "".formatted(log.getServiceName(), timestamp, log.getMessage());
    }

    /**
     * Step 8: Generate overall summary of all incidents.
     */
    private String generateSummary(String incidentsJson) {
        logger.info("Generating overall summary");
        //TODO implement the logic to generate a concise summary of all incidents using AI, including common root causes and recommendations
        String prompt = "".formatted(incidentsJson);

        return callAI(prompt);
    }

    private String callAI(String prompt) {
        try {
            //TODO implement the logic to call the AI model with the given prompt and return the response
            return "";
        } catch (Exception e) {
            logger.error("AI call failed: {}", e.getMessage());
            return null;
        }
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
