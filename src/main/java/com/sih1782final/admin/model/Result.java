package com.sih1782final.admin.model;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Column;

@Entity
@Table(name = "admin_results")
public class Result { 

    @Id
    @Column(name = "result_id")
    @JsonProperty("resultId")
    private String resultId;
    
    // Maps "titleData" JSON object to the structural relation.
    // Creates a single foreign key column "publication_id" in admin_results referencing Titles_sql.
    @JsonProperty("titleData")
    @OneToOne(cascade = CascadeType.MERGE) // Use MERGE if Titles_sql records already exist in DB
    @JoinColumn(name = "publication_id", referencedColumnName = "publication_id", nullable = false)
    private Titles_sql titleData;
    
    @Column(name = "result")
    @JsonProperty("result")
    private String result;
    
    @Column(name = "approved_by")
    @JsonProperty("approvedBy")
    private String approvedBy;
    
    @Column(name = "approved_at")
    @JsonProperty("approvedAt")
    private Date approvedAt;
    
    // --- Getters and Setters ---
    
    public String getResultId() {
        return resultId;
    }
    public void setResultId(String resultId) {
        this.resultId = resultId;
    }
    
    public Titles_sql getTitleData() {
        return titleData;
    }
    public void setTitleData(Titles_sql titleData) {
        this.titleData = titleData;
    }
    
    public String getResult() {
        return result;
    }
    public void setResult(String result) {
        this.result = result;
    }
    
    public String getApprovedBy() {
        return approvedBy;
    }
    public void setApprovedBy(String approvedBy) {
        this.approvedBy = approvedBy;
    }
    
    public Date getApprovedAt() {
        return approvedAt;
    }
    public void setApprovedAt(Date approvedAt) {
        this.approvedAt = approvedAt;
    }
}
