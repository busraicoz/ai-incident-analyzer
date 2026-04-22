package com.ing.workshop.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Step 5: Failure Spike Detection
 * Incident analysis should only run when an abnormal error spike occurs.
 * This prevents unnecessary RCA (Root Cause Analysis) calls during normal operation.
 */
@Service
public class FailureRateService {
    private static final Logger logger = LoggerFactory.getLogger(FailureRateService.class);
    private static final long SPIKE_THRESHOLD = 5;


    /**
     * Step 5: Failure Spike Detection
     */
    public SpikeStatus getSpikeStatus() {
        //TODO: implement logic to calculate current error count and compare with threshold
     return null;
    }

    /**
     * Spike status record - single fetch result.
     */
    public record SpikeStatus(boolean spikeDetected, long errorCount, long threshold) {}
}

