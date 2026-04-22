package com.ing.workshop.service;

import com.ing.workshop.model.LogDocument;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class MockLogService {

    private final ElasticsearchOperations elasticsearchOperations;

    private static final String DB_SERVICE = "db-service";
    private static final String ORDER_SERVICE = "order-service";
    private static final String API_GATEWAY = "api-gateway";
    private static final String PAYMENT_SERVICE = "payment-service";
    private static final String CACHE_SERVICE = "cache-service";
    private static final String NOTIFICATION_SERVICE = "notification-service";

    private static final String ERROR = "ERROR";
    private static final String WARN = "WARN";
    private static final String INFO = "INFO";

    @EventListener(ApplicationReadyEvent.class)
    public void seedDatabase() {
        log.info("Seeding mock incident logs into Elasticsearch...");

        String traceId = UUID.randomUUID().toString();
        long now = System.currentTimeMillis();

        List<LogDocument> mockLogs = generateIncidentScenario(traceId, now);

        elasticsearchOperations.save(mockLogs);
        log.info("Successfully inserted {} mock logs for traceId: {}", mockLogs.size(), traceId);
    }

    private List<LogDocument> generateIncidentScenario(String traceId, long now) {
        List<LogDocument> logs = new ArrayList<>();

        // Initial Degradation (T-5s)
        logs.add(createLog(DB_SERVICE, WARN,
                "Database connection pool utilization at 85%. Current connections: 85/100. Incoming requests: 120/sec",
            traceId, now - 5000));
        
        logs.add(createLog(CACHE_SERVICE, INFO,
            "Cache hit rate: 92%. Memory usage: 450MB/512MB",
            traceId, now - 4800));

        // Connection Pool Exhaustion (T-3s)
        logs.add(createLog(DB_SERVICE, ERROR,
            "Connection pool exhausted. Timeout waiting for idle connection after 30000ms. Queue length: 250",
            traceId, now - 3000));
        
        logs.add(createLog(DB_SERVICE, WARN,
            "Max wait time exceeded: 45000ms. Active connections: 100/100. Queued requests: 312",
            traceId, now - 2800));

        // Downstream Service Failures (T-2s)
        logs.add(createLog(ORDER_SERVICE, ERROR,
            "Failed to persist transaction. Database unreachable or timing out. Retries: 3/3 failed",
            traceId, now - 2500));
        
        logs.add(createLog(ORDER_SERVICE, WARN,
            "Retrying database connection (attempt 1 of 3)... waiting 100ms",
            traceId, now - 2400));
        
        logs.add(createLog(ORDER_SERVICE, ERROR,
            "Retrying database connection (attempt 1 of 3) failed. Connection timeout after 30000ms",
            traceId, now - 2300));
        
        logs.add(createLog(ORDER_SERVICE, WARN,
            "Retrying database connection (attempt 2 of 3)... waiting 200ms",
            traceId, now - 2200));
        
        logs.add(createLog(ORDER_SERVICE, ERROR,
            "Retrying database connection (attempt 2 of 3) failed. Unable to acquire connection from pool",
            traceId, now - 2100));
        
        logs.add(createLog(PAYMENT_SERVICE, ERROR,
            "Payment processing failed: Timeout calling order-service. Endpoint: POST /v1/orders (30000ms timeout)",
            traceId, now - 2000));
        
        logs.add(createLog(PAYMENT_SERVICE, WARN,
            "Circuit breaker opened for order-service. Failing fast to prevent cascade",
            traceId, now - 1900));

       /*
        // User Impact (T-1s)
        logs.add(createLog(API_GATEWAY, ERROR,
            "Upstream order-service returned 503 Service Unavailable for POST /v1/checkout. Response time: 31200ms",
            traceId, now - 1500));
        
        logs.add(createLog(API_GATEWAY, ERROR,
            "Request timeout. Attempted to reach order-service but circuit breaker is OPEN",
            traceId, now - 1300));
        
        logs.add(createLog(NOTIFICATION_SERVICE, WARN,
            "Failed to send order confirmation email. Dependent service order-service unavailable",
            traceId, now - 1200));
        
        //  Alert & Escalation (T+0s)
        logs.add(createLog(DB_SERVICE, ERROR,
            "CRITICAL: Database connection pool exhaustion detected. Alert triggered: IncidentSeverity=CRITICAL",
            traceId, now));
        
        logs.add(createLog(API_GATEWAY, ERROR,
            "Error rate spiked to 78%. Normal baseline: 0.5%. Ongoing for 5 seconds",
            traceId, now + 500));
        
        // Recovery Attempts (T+1s)
        logs.add(createLog(DB_SERVICE, WARN,
            "Database connection timeout: Attempting graceful cleanup of idle connections. Pool: 100/100",
            traceId, now + 1000));
        
        logs.add(createLog(DB_SERVICE, INFO,
            "Closed 20 idle connections due to inactivity. Available connections: 20/100",
            traceId, now + 1200));
        
        logs.add(createLog(ORDER_SERVICE, WARN,
            "Retrying database connection (attempt 3 of 3)... waiting 500ms",
            traceId, now + 1500));
        
        logs.add(createLog(ORDER_SERVICE, INFO,
            "Successfully established database connection. Transaction processing resumed",
            traceId, now + 1700));
        
        logs.add(createLog(PAYMENT_SERVICE, INFO,
            "Circuit breaker transitioned to HALF_OPEN. Testing connection to order-service",
            traceId, now + 1900));
        
        // System Stabilization (T+2s)
        logs.add(createLog(PAYMENT_SERVICE, INFO,
            "Circuit breaker CLOSED. order-service is healthy. Processing resumed",
            traceId, now + 2200));
        
        logs.add(createLog(API_GATEWAY, INFO,
            "Error rate normalized to 1.2%. System stabilizing",
            traceId, now + 2500));
        
        logs.add(createLog(DB_SERVICE, INFO,
            "Connection pool recovered. Available connections: 87/100. Response time normalized to 45ms",
            traceId, now + 2800));
        
        logs.add(createLog(NOTIFICATION_SERVICE, INFO,
            "Email queue processing resumed. Sending 45 pending notifications",
            traceId, now + 3000));
        */
        return logs;
    }


    private LogDocument createLog(String service, String level, String message, String traceId, long timestamp) {
        LogDocument doc = new LogDocument();
        doc.setId(UUID.randomUUID().toString());
        doc.setServiceName(service);
        doc.setLevel(level);
        doc.setMessage(message);
        doc.setTimestamp(timestamp);
        doc.setTraceId(traceId);
        return doc;
    }
}