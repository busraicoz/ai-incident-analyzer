package com.ing.workshop.repository;

import com.ing.workshop.model.LogDocument;
import org.springframework.data.elasticsearch.annotations.Query;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface LogRepository extends ElasticsearchRepository<LogDocument, String> {
    
    // Step 6: Retrieve error logs
    List<LogDocument> findByLevel(String level);
    
    // Step 5: Find errors for spike detection
    @Query("{\"bool\": {\"must\": [{\"match\": {\"level\": \"ERROR\"}}]}}")
    List<LogDocument> findRecentErrors();
}
