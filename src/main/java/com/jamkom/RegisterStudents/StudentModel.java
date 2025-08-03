package com.jamkom.RegisterStudents;

import java.sql.Date;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;

@Entity
public class StudentModel {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private int studentId;
	
	@Lob
    @Column(name = "fingerprint_template", columnDefinition = "LONGBLOB")
    private byte[] fingerprintTemplate;
    
	@Lob
    @Column(name = "fingerprint_image", columnDefinition = "LONGBLOB")
    private byte[] fingerprintImage;

	private String studentName;
	private String gender;
	private String studentResidence;
	private Date dob;
	private String photoPath; 
	
	
	
	public byte[] getFingerprintTemplate() {
		return fingerprintTemplate;
	}
	public void setFingerprintTemplate(byte[] fingerprintTemplate) {
		this.fingerprintTemplate = fingerprintTemplate;
	}
	public byte[] getFingerprintImage() {
		return fingerprintImage;
	}
	public void setFingerprintImage(byte[] fingerprintImage) {
		this.fingerprintImage = fingerprintImage;
	}
	public int getStudentId() {
		return studentId;
	}
	public void setStudentId(int studentId) {
		this.studentId = studentId;
	}
	public String getStudentName() {
		return studentName;
	}
	public void setStudentName(String studentName) {
		this.studentName = studentName;
	}
	public String getGender() {
		return gender;
	}
	public void setGender(String gender) {
		this.gender = gender;
	}
	public String getStudentResidence() {
		return studentResidence;
	}
	public void setStudentResidence(String studentResidence) {
		this.studentResidence = studentResidence;
	}
	public Date getDob() {
		return dob;
	}
	public void setDob(Date dob) {
		this.dob = dob;
	}
	@Override
	public String toString() {
		return "StudentModel [studentId=" + studentId + ", studentName=" + studentName + ", gender=" + gender
				+ ", studentResidence=" + studentResidence + ", dob=" + dob + "]";
	}
	public String getPhotoPath() {
		return photoPath;
	}
	public void setPhotoPath(String photoPath) {
		this.photoPath = photoPath;
	}
	
	
	

}
