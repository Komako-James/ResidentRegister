package com.jamkom.RegisterStudents;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import java.io.File;
import java.nio.file.Paths;

@Service
public class XmlService {
	
	@Value("${xml.backup.directory}")
    private String xmlBackupDirectory;
    
    public void createStudentXml(StudentModel student) {
        try {
            // Create directory if it doesn't exist
            File directory = new File(xmlBackupDirectory);
            if (!directory.exists()) {
                directory.mkdirs();
            }
            
            // Create XML document
            DocumentBuilderFactory docFactory = DocumentBuilderFactory.newInstance();
            DocumentBuilder docBuilder = docFactory.newDocumentBuilder();
            Document doc = docBuilder.newDocument();
            
            // Root element
            Element rootElement = doc.createElement("Student");
            doc.appendChild(rootElement);
            
            // Student elements
            addElement(doc, rootElement, "Id", String.valueOf(student.getStudentId()));
            addElement(doc, rootElement, "Name", student.getStudentName());
            addElement(doc, rootElement, "Gender", student.getGender());
            addElement(doc, rootElement, "Residence", student.getStudentResidence());
            addElement(doc, rootElement, "DateOfBirth", student.getDob().toString());
            addElement(doc, rootElement, "PhotoPath", student.getPhotoPath());
            
            // Write to file
            TransformerFactory transformerFactory = TransformerFactory.newInstance();
            Transformer transformer = transformerFactory.newTransformer();
            DOMSource source = new DOMSource(doc);
            
            File xmlFile = Paths.get(xmlBackupDirectory, "student_" + student.getStudentId() + ".xml").toFile();
            StreamResult result = new StreamResult(xmlFile);
            transformer.transform(source, result);
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    public void deleteStudentXml(int studentId) {
        File xmlFile = Paths.get(xmlBackupDirectory, "student_" + studentId + ".xml").toFile();
        if (xmlFile.exists()) {
            xmlFile.delete();
        }
    }
    
    private void addElement(Document doc, Element parent, String tagName, String value) {
        Element element = doc.createElement(tagName);
        element.appendChild(doc.createTextNode(value));
        parent.appendChild(element);
    }


}
