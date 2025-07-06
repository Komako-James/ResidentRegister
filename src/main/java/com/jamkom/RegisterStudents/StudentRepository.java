package com.jamkom.RegisterStudents;

import java.sql.Date;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface StudentRepository extends JpaRepository<StudentModel, Integer>{
	
	List<StudentModel> findByStudentNameIgnoreCaseAndDob(String studentName, Date dob);
	
	@Query("Select COUNT(s) from StudentModel s") long countAllStudents();

}
