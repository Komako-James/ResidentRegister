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
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import jakarta.servlet.http.HttpServletResponse;


@Controller
public class StudentController {
	
	@Autowired
    private StudentService serv;
    
    @Autowired  // Added @Autowired annotation
    private XmlService xmlService;  // Fixed field name to follow conventions
    
    @Autowired
    FingerprintService fingerprintService;
    
    @Value("${xml.backup.directory}")
    private String xmlBackupDirectory;
    
    @GetMapping("/")
    @ResponseBody
    public List<StudentModel> getStudent() {
        return serv.getStudent();
    }
    
    @GetMapping("/showNewStudentForm")
    public String students(Model model) {
        model.addAttribute("students", new StudentModel());
        return "student_form";
    }
    
    @GetMapping("/index")
    public String captureStudent(Model model) {
        List<StudentModel> student = serv.getStudent();
        model.addAttribute("student", student);
        return "index";
    }
    
    @GetMapping("/showFormForUpdate/{id}")
    public String showFormForUpdate(@PathVariable int id, Model model) {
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

//    @PostMapping("/saveStudent")
//    public String saveStudent(@ModelAttribute("students") StudentModel student,
//                            @RequestParam("photo") MultipartFile file) throws IOException {
//        serv.saveStudent(student, file);
//        return "redirect:index";
//    }
    
    @GetMapping("/exportAllToXml")
    public ResponseEntity<String> exportAllToXml() {
        List<StudentModel> students = serv.getStudent();
        students.forEach(student -> xmlService.createStudentXml(student));
        return ResponseEntity.ok("All student records exported to XML");
    }

    @GetMapping("/importFromXml")
    public ResponseEntity<String> importFromXml() {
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
        }
        return ResponseEntity.ok("Student records imported from XML");
    }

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

    
   
//    @PostMapping("saveFingerprint/{studentId}")
//    public ResponseEntity<String> testMock(@PathVariable int studentId){
//    
//    	byte[] mockImage = FingerprintService.captureFingerprintImage();
//    	
//    	return ResponseEntity.ok("fingerprint image "+ mockImage.length+ " bytes");
// 
//}
    @GetMapping("/deleteStudent/{id}")
    public ResponseEntity<String> deleteStudent(@PathVariable int id) {
    	serv.deleteStudent(id);
    	return ResponseEntity.ok("Student deleted");
    }
    
    @GetMapping("/captureFingerprint/{studentId}")
    public String showFingerprintCapture(@PathVariable int studentId, Model model) {
        model.addAttribute("studentId", studentId);
        return "fingerprint_capture";
    }
    
    @PostMapping("/saveFingerprint/{studentId}")
    @Transactional
    public String saveFingerprint(@PathVariable int studentId, 
                                @RequestParam("action") String action) throws IOException {
        StudentModel student = serv.getStudentById(studentId);
        
        if ("capture".equals(action)) {
            byte[] template = fingerprintService.captureFingerprintTemplate();
            byte[] image = fingerprintService.captureFingerprintImage();
            student.setFingerprintTemplate(template);
            student.setFingerprintImage(image);
            serv.saveStudent(student, null);
        } else if ("clear".equals(action)) {
            student.setFingerprintTemplate(null);
            student.setFingerprintImage(null);
            serv.saveStudent(student, null);
        }
        
        return "redirect:/studentProfile/" + studentId;
    }
    
//    @GetMapping("/generateQrCode/{id}")
//    public void generateQrCode(@PathVariable int id, HttpServletResponse response) throws Exception {
//        StudentModel student = serv.getStudentById(id);
//        String studentDetails = String.format("ID: %s, Name: %s, DoB: %s", 
//            student.getStudentId(), student.getStudentName(), student.getDob());
//        
//        QRCodeWriter qrCodeWriter = new QRCodeWriter();
//        BitMatrix bitMatrix = qrCodeWriter.encode(studentDetails, BarcodeFormat.QR_CODE, 200, 200);
//        
//        response.setContentType("image/png");
//        MatrixToImageWriter.writeToStream(bitMatrix, "PNG", response.getOutputStream());
//    }
    
    @PostMapping("/saveStudent")
    public String saveStudent(@ModelAttribute("students") StudentModel student,
                            @RequestParam("photo") MultipartFile file) throws IOException {
        // Capture fingerprint automatically
        byte[] template = fingerprintService.captureFingerprintTemplate();
        byte[] image = fingerprintService.captureFingerprintImage();
        student.setFingerprintTemplate(template);
        student.setFingerprintImage(image);
        
        serv.saveStudent(student, file);
        return "redirect:index";
    }

    @GetMapping("/printId/{id}")
    public String printId(@PathVariable int id, Model model) throws Exception {
        StudentModel student = serv.getStudentById(id);
        String qrData = "ID:" + student.getStudentId() + "|VERIFY:https://example.gov/verify";
        
        model.addAttribute("student", student);
       // model.addAttribute("qrCode", generateQRCode(qrData));
        return "id_card_template";
    }


}


    

