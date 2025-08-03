package com.jamkom.RegisterStudents;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import jakarta.servlet.http.HttpSession;
//The admin
@Controller
@RequestMapping("/admin/duplicates")

public class DuplicateController {
	
    @Autowired
    private DuplicateDetectionService duplicateService;
    
    @Autowired
    private StudentService studentService;
    
    // Start duplicate check
    @GetMapping("")
    public String dashboard(HttpSession session) {
        session.setAttribute("checkedStudents", new ArrayList<Integer>());
        return "duplicate_dashboard";
    }
    
    // Get next student to check
    @GetMapping("/next")
    public String checkNextStudent(HttpSession session, Model model) {
        List<Integer> checked = (List<Integer>) session.getAttribute("checkedStudents");
        Optional<StudentModel> nextStudent = duplicateService.getNextStudentToCheck(checked);
        
        if (!nextStudent.isPresent()) {
            return "duplicate_complete"; // All students checked
        }
        
        StudentModel student = nextStudent.get();
        List<StudentModel> duplicates = duplicateService.findDuplicates(student);
        
        if (duplicates.isEmpty()) {
            checked.add(student.getStudentId());
            return "redirect:/admin/duplicates/next"; // Skip if no duplicates
        }
        
        session.setAttribute("currentStudent", student);
        session.setAttribute("currentDuplicates", duplicates);
        model.addAttribute("student", student);
        model.addAttribute("duplicatesCount", duplicates.size());
        
        return "duplicate_initiate";
    }
    
    // Review next duplicate
    @GetMapping("/review")
    public String reviewDuplicate(HttpSession session, Model model) {
        StudentModel student = (StudentModel) session.getAttribute("currentStudent");
        List<StudentModel> duplicates = (List<StudentModel>) session.getAttribute("currentDuplicates");
        
        if (duplicates == null || duplicates.isEmpty()) {
            return "redirect:/admin/duplicates/next";
        }
        
        StudentModel duplicate = duplicates.remove(0);
        String matchType = (student.getFingerprintTemplate() != null && 
                           duplicate.getFingerprintTemplate() != null) ? 
                           "fingerprint" : "text";
        
        model.addAttribute("student", student);
        model.addAttribute("duplicate", duplicate);
        model.addAttribute("matchType", matchType);
        model.addAttribute("remaining", duplicates.size());
        
        return "duplicate_review";
    }
    
    // Resolve action
   // @PostMapping("/resolve")
//    public String resolve(
//        @RequestParam String action,
//        @RequestParam(required = false) Integer duplicateId,
//        HttpSession session
//    ) {
//        List<Integer> checked = (List<Integer>) session.getAttribute("checkedStudents");
//        StudentModel student = (StudentModel) session.getAttribute("currentStudent");
//        
//        switch (action) {
//            case "merge":
//                // Logic to merge records
//                break;
//            case "skip":
//                // Continue to next duplicate
//                break;
//            case "mark":
//                checked.add(student.getStudentId());
//                return "redirect:/admin/duplicates/next";
//        }
//        
//        return "redirect:/admin/duplicates/review";
//    }

    
//    @GetMapping("")
//    public String dashboard(Model model) {
//        model.addAttribute("totalStudents", studentService.countAllStudents());
//        model.addAttribute("checkedCount", sessionService.getCheckedCount());
//        return "duplicate_dashboard";
//    }
    
    @GetMapping("/search")
    public ResponseEntity<List<StudentModel>> searchStudents(@RequestParam String q) {
        return ResponseEntity.ok(studentService.searchStudents(q));
    }

    @PostMapping("/resolve")
    public String resolve(
        @RequestParam String action,
        @RequestParam(required = false) Integer duplicateId,
        HttpSession session
    ) {
        List<StudentModel> duplicates = (List<StudentModel>) session.getAttribute("currentDuplicates");
        
        switch (action) {
            case "merge":
                if(duplicateId != null) {
                    duplicateService.mergeStudents(
                        ((StudentModel) session.getAttribute("currentStudent")).getStudentId(),
                        duplicateId
                    );
                }
                break;
            case "skip":
                // Just continue to next duplicate
                break;
            case "mark":
                List<Integer> checked = (List<Integer>) session.getAttribute("checkedStudents");
                checked.add(((StudentModel) session.getAttribute("currentStudent")).getStudentId());
                return "redirect:/admin/duplicates/next";
        }
        
        // If there are no more duplicates, go to next student
        if(duplicates == null || duplicates.isEmpty()) {
            return "redirect:/admin/duplicates/next";
        }
        
        return "redirect:/admin/duplicates/review";
    }


}
