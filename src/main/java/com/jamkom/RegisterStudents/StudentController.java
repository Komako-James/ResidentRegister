package com.jamkom.RegisterStudents;



import java.io.File;
import java.io.IOException;
import java.sql.Date;
import java.util.List;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;


@Controller
public class StudentController {
	
	@Autowired
    private StudentService serv;
    
    @Autowired  // Added @Autowired annotation
    private XmlService xmlService;  // Fixed field name to follow conventions
    
    @Autowired
    MockFingerprintService FingerprintService;
    
    @Value("${xml.backup.directory}")
    private String xmlBackupDirectory;
    
    @GetMapping("/")
    public String home(Model model) {
        List<StudentModel> students = serv.getStudent();
        model.addAttribute("student", students); // Make sure this matches your Thymeleaf template
        return "index"; // This should return your Thymeleaf template name
    }

    
    @GetMapping("/showNewStudentForm")
    public String students(Model model) {
        model.addAttribute("students", new StudentModel());
        return "student_form";
    }
    
    @GetMapping("/index")
    public String captureStudent(Model model) {
        List<StudentModel> students = serv.getStudent();
        model.addAttribute("student", students);
        return "index";
    }

    
    @GetMapping("/showFormForUpdate/{id}")
    public String showFormForUpdate(@PathVariable(value = "id") int id, Model model) {
        StudentModel student = serv.getStudentById(id);
        model.addAttribute("students", student);
        return "student_form";
    }

    @GetMapping("/studentProfile/{id}")
    public String viewStudentProfile(@PathVariable int id, Model model) {
        StudentModel student = serv.getStudentById(id);
        model.addAttribute("student", student);
        return "student_profile";
    }

    @PostMapping("/saveStudent")
    public String saveStudent(@ModelAttribute("students") StudentModel student,
                            @RequestParam("photo") MultipartFile file) throws IOException {
        serv.saveStudent(student, file);
        return "redirect:index";
    }
    
//    @GetMapping("/exportAllToXml")
//    public ResponseEntity<String> exportAllToXml() {
//        List<StudentModel> students = serv.getStudent();
//        students.forEach(student -> xmlService.createStudentXml(student));
//        return ResponseEntity.ok("All student records exported to XML");
//    }
//
//    @GetMapping("/importFromXml")
//    public ResponseEntity<String> importFromXml() {
//        File xmlDir = new File(xmlBackupDirectory);
//        File[] xmlFiles = xmlDir.listFiles((dir, name) -> name.endsWith(".xml"));
//        
//        if (xmlFiles != null) {
//            for (File xmlFile : xmlFiles) {
//                try {
//                    StudentModel student = parseStudentXml(xmlFile);
//                    serv.saveStudent(student, null);
//                } catch (Exception e) {
//                    System.err.println("Error importing from " + xmlFile.getName() + ": " + e.getMessage());
//                }
//            }
//        }
//        return ResponseEntity.ok("Student records imported from XML");
//    }

    private StudentModel parseStudentXml(File xmlFile) throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        DocumentBuilder builder = factory.newDocumentBuilder();
        Document doc = builder.parse(xmlFile);
        
        StudentModel student = new StudentModel();
        student.setStudentId(Integer.parseInt(getElementValue(doc, "Id")));
        student.setStudentName(getElementValue(doc, "Name"));
        student.setGender(getElementValue(doc, "Gender"));
        student.setStudentResidence(getElementValue(doc, "Residence"));
        student.setDob(Date.valueOf(getElementValue(doc, "DateOfBirth")));
        student.setPhotoPath(getElementValue(doc, "PhotoPath"));
        
        return student;
    }

    private String getElementValue(Document doc, String tagName) {
        return doc.getElementsByTagName(tagName).item(0).getTextContent();
    }
    
    @GetMapping("/exportAllToXml")
    public String exportAllToXml(Model model) {
        List<StudentModel> students = serv.getStudent();
        students.forEach(student -> xmlService.createStudentXml(student));
        model.addAttribute("message", "All student records exported to XML successfully!");
        return "success";
    }

    @GetMapping("/importFromXml")
    public String importFromXml(Model model) {
    	File xmlDir = new File(xmlBackupDirectory);
      File[] xmlFiles = xmlDir.listFiles((dir, name) -> name.endsWith(".xml"));
      
      if (xmlFiles != null) {
          for (File xmlFile : xmlFiles) {
              try {
                  StudentModel student = parseStudentXml(xmlFile);
                  serv.saveStudent(student, null);
              } catch (Exception e) {
                  System.err.println("Error importing from " + xmlFile.getName() + ": " + e.getMessage());
              }
          }
        model.addAttribute("message", "Student records imported from XML successfully!");
        
    }
      return "success";

    }
    
    @GetMapping("test-mock")
    public ResponseEntity<String> testMock()
    {
    	byte[] mockImage = FingerprintService.captureFingerprintImage();
    	
    	return ResponseEntity.ok("fingerprint image "+ mockImage.length+ " bytes");
    }
    }
