package com.jamkom.RegisterStudents;

import java.sql.Date;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface StudentRepository extends JpaRepository<StudentModel, Integer>{
	
    List<StudentModel> findByStudentNameIgnoreCaseAndDob(String studentName, Date dob);
    
    @Query("Select COUNT(s) from StudentModel s") 
    long countAllStudents();
    
    // Add these search methods
    @Query("SELECT s FROM StudentModel s WHERE " +
           "LOWER(s.studentName) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(s.studentResidence) LIKE LOWER(CONCAT('%', :query, '%'))")
    List<StudentModel> searchByNameOrResidence(@Param("query") String query);
    
    List<StudentModel> findByDob(Date dob);

	long countByFingerprintTemplateIsNotNull();
}

	
	


