package Dashboard;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.jamkom.RegisterStudents.DuplicateDetectionService;
import com.jamkom.RegisterStudents.FingerprintService;
import com.jamkom.RegisterStudents.StudentService;

@Controller
@RequestMapping("/dashboard")
public class DashboardController {
	
	@Autowired
	private StudentService studentService;
	
	@Autowired
	private DuplicateDetectionService duplicateService;
	
	@Autowired
	private FingerprintService fingerprintService;
	
	@GetMapping("")
    public String showDashboard(Model model) {
        // Student statistics
        model.addAttribute("totalStudents", studentService.countAllStudents());
        model.addAttribute("studentsWithFingerprints", studentService.countStudentsWithFingerprints());
        model.addAttribute("recentStudents", studentService.getRecentStudents(5));
        
        // Duplicate detection stats
        model.addAttribute("potentialDuplicates", duplicateService.countPotentialDuplicates());
        model.addAttribute("resolvedDuplicates", duplicateService.countResolvedDuplicates());
        
        // System status
        model.addAttribute("fingerprintDeviceStatus", fingerprintService.getDeviceStatus());
        
        return "dashboard";
    }


}
