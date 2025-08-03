package com.jamkom.RegisterStudents;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.sql.Date;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class StudentService {
	
	@Autowired
	StudentRepository repo;
	
	public List<StudentModel> getStudent(){
		
		return repo.findAll();
	}
	
	@Autowired
    private XmlService xmlService;
    
    @Value("${upload.directory}")
    private String uploadDirectory;

    public List<StudentModel> getAllStudents() {
        return repo.findAll();
    }
    
    public StudentModel getStudentById(int id) {
        return repo.findById(id).orElseThrow(() -> 
            new RuntimeException("Student not found with id: " + id));
    }
    
    public void saveStudent(StudentModel student, MultipartFile file) throws IOException {
        if (file != null && !file.isEmpty()) {
            String fileName = System.currentTimeMillis() + "_" + file.getOriginalFilename();
            Path uploadPath = Paths.get(uploadDirectory);
            
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }
            
            try (InputStream inputStream = file.getInputStream()) {
                Files.copy(inputStream, uploadPath.resolve(fileName), 
                    StandardCopyOption.REPLACE_EXISTING);
                student.setPhotoPath(fileName);
            }
        }
        
        // Save to database
        StudentModel savedStudent = repo.save(student);
        
        // Create XML backup
        xmlService.createStudentXml(savedStudent);
    }
    
    public void deleteStudent(int id) {

        
        // Delete from database
        repo.deleteById(id);
        

    }
    
    public long countAllStudents() {
    	return repo.countAllStudents();
    }
    
    public List<StudentModel> searchStudents(String query) {
        try {
            // Try to parse as date first
            Date dob = Date.valueOf(query);
            return repo.findByDob(dob);
        } catch (IllegalArgumentException e) {
            // If not a date, search name and residence
            return repo.searchByNameOrResidence(query);
        }
    }
    
    public long countStudentsWithFingerprints() {
        return repo.countByFingerprintTemplateIsNotNull();
    }

    public List<StudentModel> getRecentStudents(int count) {
        return repo.findAll(Sort.by(Sort.Direction.DESC, "studentId"))
                  .stream()
                  .limit(count)
                  .collect(Collectors.toList());
    }


}




