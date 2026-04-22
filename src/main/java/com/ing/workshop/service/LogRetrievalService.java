package com.ing.workshop.service;

import com.ing.workshop.model.LogDocument;
import com.ing.workshop.repository.LogRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class LogRetrievalService {
    private static final Logger logger = LoggerFactory.getLogger(LogRetrievalService.class);
    private final LogRepository repository;

    public LogRetrievalService(LogRepository repository) {
        this.repository = repository;
    }

    /**
     * Step 6: Retrieve failure logs from Elasticsearch.
     * Gets ERROR level logs.
     */
    public List<LogDocument> getErrorLogs() {
        logger.info("Retrieving error logs");
        List<LogDocument> logs = null; //TODO: implement log retrieval logic using repository
        logger.info("Retrieved {} error logs", logs.size());
        return logs;
    }

}
