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


}
