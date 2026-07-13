package com.sih1782final.admin.model;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.util.Date;

@Data
@Document(collection = "titles") // Replace with your exact Publication collection name in Atlas
public class Titles {
	@Id
    private String id;

    @Field("TitleCode") // Mapped to PascalCase "TitleCode"
    private String titleCode;

    @Field("TitleName") // Mapped to PascalCase "TitleName"
    private String titleName;

    @Field("HindiTitle")
    private String hindiTitle;

    @Field("RegisterSerialNo")
    private String registerSerialNo;

    @Field("RegnNo")    // Mapped to PascalCase "RegnNo"
    private String regnNo;

    @Field("State")
    private String state;

    @Field("PublicationCityDistrict") // Mapped to PascalCase "PublicationCityDistrict"
    private String publicationCityDistrict;

    @Field("Periodicity")
    private String periodicity;

    @Field("area") // Keeps lowercase as per your document
    private String area;

    @Field("pincode") // Keeps lowercase as per your document
    private String pincode;

    @Field("submittedBy") 
    private String submittedBy; // Captures the {"$oid": "..."} sub-document map

    @Field("submittedAt")
    private Date submittedAt;

    public String getId() {
		return id;
	}
	public void setId(String id) {
		this.id = id;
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
	public String getSubmittedBy() {
		return submittedBy;
	}
	public void setSubmittedBy(String submittedBy) {
		this.submittedBy = submittedBy;
	}
	public Date getSubmittedAt() {
		return submittedAt;
	}
	public void setSubmittedAt(Date submittedAt) {
		this.submittedAt = submittedAt;
	}
}
