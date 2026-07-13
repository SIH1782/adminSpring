package com.sih1782final.admin.controller;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@CrossOrigin(origins="*")
@RestController
public class ClientController {

	@Autowired
	private JdbcTemplate jdbcTemplate;
	
	@GetMapping("/fetch-result")
	public ResponseEntity<List<Map<String, Object>>> fetchData(@RequestParam String userId) {
		
		String sql = "SELECT result_id, title_name, name, result " +
		             "FROM admin_publications " +
		             "NATURAL JOIN admin_results " +
		             "JOIN admin_users ON admin_publications.submitted_by = admin_users.user_id " +
		             "WHERE admin_users.user_id = ?";
		
		List<Map<String, Object>> jsonRows = jdbcTemplate.queryForList(sql, userId);
		
		if (jsonRows.isEmpty()) {
			return ResponseEntity.noContent().build();
		}
		
		return ResponseEntity.ok(jsonRows);
	}
	@GetMapping("/fetch-pending")
	public ResponseEntity<List<Map<String, Object>>> fetchPending(@RequestParam String userId) {
		
		String sql = "SELECT p.title_name, p.publication_id FROM admin_publications p LEFT JOIN admin_results r ON p.publication_id = r.publication_id join admin_users u on u.user_id=p.submitted_by WHERE r.result IS NULL and user_id=?;";
		
		List<Map<String, Object>> jsonRows = jdbcTemplate.queryForList(sql, userId);
		
		if (jsonRows.isEmpty()) {
			return ResponseEntity.noContent().build();
		}
		
		return ResponseEntity.ok(jsonRows);
	}
	@GetMapping("/fetch-month")
	public ResponseEntity<List<Map<String, Object>>> fetchMonth(@RequestParam String userId) {
	    
	    // Added bind parameter (?) for user_id to filter by the logged-in user
	    String sql = "SELECT result_id, title_name, name, result " +
	                 "FROM admin_publications " +
	                 "NATURAL JOIN admin_results " +
	                 "JOIN admin_users ON admin_publications.submitted_by = admin_users.user_id " +
	                 "WHERE YEAR(approved_at) = YEAR(CURRENT_DATE()) " +
	                 "AND MONTH(approved_at) = MONTH(CURRENT_DATE()) " +
	                 "AND admin_users.user_id = ?;";
	    
	    // Pass userId as an argument to safely bind it to the query
	    List<Map<String, Object>> jsonRows = jdbcTemplate.queryForList(sql, userId);
	    
	    if (jsonRows.isEmpty()) {
	        return ResponseEntity.noContent().build();
	    }
	    
	    return ResponseEntity.ok(jsonRows);
	}

}
