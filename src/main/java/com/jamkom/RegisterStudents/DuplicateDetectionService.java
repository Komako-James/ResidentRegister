package com.jamkom.RegisterStudents;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class DuplicateDetectionService {
	
	@Autowired
    private StudentRepository repo;
    
    @Autowired
    private FingerprintService fingerprintService;
    
    // Get next unchecked student
    public Optional<StudentModel> getNextStudentToCheck(List<Integer> checkedIds) {
        return repo.findAll().stream()
            .filter(s -> !checkedIds.contains(s.getStudentId()))
            .findFirst();
    }
    
    // Find duplicates for a student
    public List<StudentModel> findDuplicates(StudentModel student) {
        List<StudentModel> duplicates = new ArrayList<>();
        
        // 1. Check name + DOB matches
        duplicates.addAll(repo.findByStudentNameIgnoreCaseAndDob(
            student.getStudentName(), 
            student.getDob()
        ).stream()
        .filter(s -> !(s.getStudentId()==(student.getStudentId())))
        .collect(Collectors.toList()));
        
        // 2. Check fingerprint matches (if available)
        if (student.getFingerprintTemplate() != null) {
            repo.findAll().stream()
                .filter(s -> s.getFingerprintTemplate() != null)
                .filter(s -> !(s.getStudentId()==(student.getStudentId())))
                .filter(s -> fingerprintService.verifyFingerprint(
                    s.getFingerprintTemplate(), 
                    student.getFingerprintTemplate()))
                .forEach(duplicates::add);
        }
        
        return duplicates.stream().distinct().collect(Collectors.toList());
    }


    public void mergeStudents(int primaryId, int duplicateId) {
        StudentModel primary = repo.findById(primaryId)
            .orElseThrow(() -> new RuntimeException("Primary student not found"));
        StudentModel duplicate = repo.findById(duplicateId)
            .orElseThrow(() -> new RuntimeException("Duplicate student not found"));
        
        // Merge logic - example:
        if(primary.getPhotoPath() == null && duplicate.getPhotoPath() != null) {
            primary.setPhotoPath(duplicate.getPhotoPath());
        }
        
        if(primary.getFingerprintTemplate() == null && duplicate.getFingerprintTemplate() != null) {
            primary.setFingerprintTemplate(duplicate.getFingerprintTemplate());
            primary.setFingerprintImage(duplicate.getFingerprintImage());
        }
        
        repo.save(primary);
        repo.delete(duplicate);
        
        // Update any related records in other tables if needed
    }

    
    public long countPotentialDuplicates() {
        // Implement logic to count all potential duplicates
        return repo.findAll().stream()
                  .mapToLong(student -> findDuplicates(student).size())
                  .sum() / 2; // Divide by 2 to avoid double-counting
    }

	public Object countResolvedDuplicates() {
		// TODO Auto-generated method stub
		return null;
	}

 

}
