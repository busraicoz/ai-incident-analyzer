package com.ing.workshop.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.Document;
import lombok.Data;

@Document(indexName = "app-logs")
@Data
public class LogDocument {
    @Id private String id;
    private String serviceName;
    private String message;
    private String level; // ERROR, INFO, WARN
    private long timestamp;
    private String traceId;
}