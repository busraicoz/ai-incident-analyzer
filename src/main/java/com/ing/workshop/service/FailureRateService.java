package com.ing.workshop.service;

import com.ing.workshop.repository.LogRepository;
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
    
    private final LogRepository repository;

    public FailureRateService(LogRepository repository) {
        this.repository = repository;
    }

    /**
     * Step 5: Failure Spike Detection
     */
    public SpikeStatus getSpikeStatus() {
        long errorCount = repository.findRecentErrors().size();
        boolean spikeDetected = errorCount > SPIKE_THRESHOLD;
        
        logger.info("Spike check - errorCount: {}, threshold: {}, spikeDetected: {}", 
                    errorCount, SPIKE_THRESHOLD, spikeDetected);
        
        return new SpikeStatus(spikeDetected, errorCount, SPIKE_THRESHOLD);
    }

    /**
     * Spike status record - single fetch result.
     */
    public record SpikeStatus(boolean spikeDetected, long errorCount, long threshold) {}
}

