package com.sih1782final.admin.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClient;

import com.sih1782final.admin.model.Result;
import com.sih1782final.admin.model.Titles;
import com.sih1782final.admin.model.Titles_sql;
import com.sih1782final.admin.repository.ResultRepository;
import com.sih1782final.admin.repository.Titles_sqlRepository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@CrossOrigin(origins="*")
@Controller
public class HomeController {

    @Autowired
    private JdbcTemplate jdbcTemplate;
    
    @Autowired
    private Titles_sqlRepository titles_sqlRepository;
    
    @Autowired
    private ResultRepository resultRepository;
    
    private final RestClient restClient = RestClient.builder()
            .baseUrl("http://127.0.0.1:8000")
            .build();

    @PostMapping("/publication-details")
    public ResponseEntity<?> getPublicationDetails(@RequestBody Titles request) {
        String sql = "SELECT name, title_name FROM admin_users " +
                     "INNER JOIN admin_publications " +
                     "ON admin_users.user_id = admin_publications.submitted_by " +
                     "WHERE admin_publications.submitted_by = ? " +
                     "AND admin_publications.publication_id = ?";

        List<Map<String, Object>> result = jdbcTemplate.queryForList(
            sql, 
            request.getSubmittedBy(), 
            request.getId()
        );

        return ResponseEntity.ok(result);
    }

    @PostMapping("/approve")
    public ResponseEntity<?> approveTitle(@RequestBody Map<String, String> payload) {
        String titleName = payload.get("titleName");
        String state = payload.get("state"); // 1. Extract the state

        // 2. Validate both required fields
        if (titleName == null || titleName.trim().isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Missing required property: titleName"));
        }
        if (state == null || state.trim().isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Missing required property: state"));
        }

        System.out.println("Processing similarity check for item: " + titleName + " in state: " + state);

        // 3. Construct the exact JSON structure required for FastAPI
        Map<String, Object> fastApiPayload = new HashMap<>();
        fastApiPayload.put("title", titleName);
        fastApiPayload.put("state", state);
        fastApiPayload.put("similarity_threshold", 0.50); // 4. Hardcoded threshold value

        try {
            // 5. Forward the constructed map straight to FastAPI
            String fastApiResponse = restClient.post()
                    .uri("/check-title")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(fastApiPayload)
                    .retrieve()
                    .body(String.class);

            // Return FastAPI's response back to your client
            return ResponseEntity.ok(fastApiResponse);

        } catch (Exception e) {
            // Handle network or FastAPI server errors gracefully
            return ResponseEntity.status(500)
                    .body(Map.of("error", "Failed to communicate with FastAPI: " + e.getMessage()));
        }
    }
    
    @GetMapping("/titles")
    public ResponseEntity<List<Titles_sql>> secondGetEndpoint() {
        List<Titles_sql> publications = titles_sqlRepository.findAllWithoutResults();
        return ResponseEntity.ok(publications);
    }
    
    @GetMapping("/history") 
    public ResponseEntity<List<Map<String, Object>>> fetchData(@RequestParam String eid) { 
        String sql = "select result_id,title_name,result from admin_publications natural join admin_results where approved_by=?;"; 
                     
        List<Map<String, Object>> jsonRows = jdbcTemplate.queryForList(sql, eid); 
        
        if (jsonRows.isEmpty()) { 
            return ResponseEntity.noContent().build(); 
        } 
        
        return ResponseEntity.ok(jsonRows);
    }

    @PostMapping("/result")
    public ResponseEntity<?> result(@RequestBody Result result) {
        try {
            Result savedResult = resultRepository.save(result);
            return ResponseEntity.ok(savedResult);
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Failed to save result: " + e.getMessage());
        }
    }
}
