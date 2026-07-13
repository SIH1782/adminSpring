package com.sih1782final.admin.model;

import jakarta.persistence.*;
import lombok.Data;
import java.util.Date;

@Data
@Entity
@Table(name = "admin_publications")
public class Titles_sql {

    @Id
    @Column(name = "publication_id")
    private String publicationId;
    
    private String titleCode;
    private String titleName;
    private String hindiTitle;
    private String registerSerialNo;
    private String regnNo;
    private String state;
    private String publicationCityDistrict;
    private String periodicity;
    private String area;
    private String pincode;
    private Date submittedAt;

    // Defines the formal foreign key constraint referencing the user object
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "submitted_by", referencedColumnName = "user_id")
    private Users_Sql submittedByUser;

	public String getPublicationId() {
		return publicationId;
	}

	public void setPublicationId(String publicationId) {
		this.publicationId = publicationId;
	}

	public String getTitleCode() {
		return titleCode;
	}

	public void setTitleCode(String titleCode) {
		this.titleCode = titleCode;
	}

	public String getTitleName() {
		return titleName;
	}

	public void setTitleName(String titleName) {
		this.titleName = titleName;
	}

	public String getHindiTitle() {
		return hindiTitle;
	}

	public void setHindiTitle(String hindiTitle) {
		this.hindiTitle = hindiTitle;
	}

	public String getRegisterSerialNo() {
		return registerSerialNo;
	}

	public void setRegisterSerialNo(String registerSerialNo) {
		this.registerSerialNo = registerSerialNo;
	}

	public String getRegnNo() {
		return regnNo;
	}

	public void setRegnNo(String regnNo) {
		this.regnNo = regnNo;
	}

	public String getState() {
		return state;
	}

	public void setState(String state) {
		this.state = state;
	}

	public String getPublicationCityDistrict() {
		return publicationCityDistrict;
	}

	public void setPublicationCityDistrict(String publicationCityDistrict) {
		this.publicationCityDistrict = publicationCityDistrict;
	}

	public String getPeriodicity() {
		return periodicity;
	}

	public void setPeriodicity(String periodicity) {
		this.periodicity = periodicity;
	}

	public String getArea() {
		return area;
	}

	public void setArea(String area) {
		this.area = area;
	}

	public String getPincode() {
		return pincode;
	}

	public void setPincode(String pincode) {
		this.pincode = pincode;
	}

	public Date getSubmittedAt() {
		return submittedAt;
	}

	public void setSubmittedAt(Date submittedAt) {
		this.submittedAt = submittedAt;
	}

	public Users_Sql getSubmittedByUser() {
		return submittedByUser;
	}

	public void setSubmittedByUser(Users_Sql submittedByUser) {
		this.submittedByUser = submittedByUser;
	}

}

