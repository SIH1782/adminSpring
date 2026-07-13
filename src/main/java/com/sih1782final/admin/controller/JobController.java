package com.sih1782final.admin.controller;

import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Async;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@CrossOrigin(origins="*")
@RestController
public class JobController {

    @Autowired
    private JobLauncher jobLauncher;

    @Autowired
    private Job doubleMigrationJob; 

    
    @GetMapping("/start")
    public ResponseEntity<String> triggerSync() {
        try {
            JobParameters jobParameters = new JobParametersBuilder()
                    .addLong("executionTime", System.currentTimeMillis(), true)
                    .toJobParameters();

            // Run the job asynchronously in a separate thread pool
            runJobAsync(jobParameters);
            
            // Returns an immediate HTTP 202 response to indicate background processing has started
            return ResponseEntity.status(HttpStatus.ACCEPTED)
                    .body("Data synchronization process triggered successfully in the background!");
            
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Failed to schedule migration engine: " + e.getMessage());
        }
    }

    /**
     * Internal helper method marked with @Async to spawn a non-blocking execution thread.
     */
    @Async
    protected void runJobAsync(JobParameters jobParameters) {
        try {
            System.out.println("--> [Thread: " + Thread.currentThread().getName() + "] Launching Spring Batch Engine...");
            JobExecution jobExecution = jobLauncher.run(doubleMigrationJob, jobParameters);
            System.out.println("--> [Thread: " + Thread.currentThread().getName() + "] Batch completed with status: " + jobExecution.getStatus());
        } catch (Exception e) {
            System.err.println("--> Error running batch job in background thread: " + e.getMessage());
        }
    }
}
