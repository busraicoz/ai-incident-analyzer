package com.ing.workshop.controller;

import com.ing.workshop.service.IncidentService;
import org.springframework.web.bind.annotation.*;

/**
 * Step 7: Incident Analyzer Connectivity
 * REST API endpoint for AI-Assisted Log Analysis.
 */
@RestController
@RequestMapping("/api/incidents")
public class IncidentController {

    private final IncidentService incidentService;

    public IncidentController(IncidentService incidentService) {
        this.incidentService = incidentService;
    }

    /**
     * Step 7: Trigger incident analysis.
     * POST /api/incidents/analyze
     */
    @PostMapping("/analyze")
    public String analyze() {
        return incidentService.analyze();
    }
}