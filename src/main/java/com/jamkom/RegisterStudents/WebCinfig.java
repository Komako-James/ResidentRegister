package com.jamkom.RegisterStudents;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebCinfig  implements WebMvcConfigurer{
	
	@Value("${upload.directory}")
    private String uploadDirectory;
    
    @Value("${xml.backup.directory}")
    private String xmlBackupDirectory;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // For uploaded photos
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:" + uploadDirectory + "/");
        
        // For XML backups (optional, if you want to serve them)
        registry.addResourceHandler("/xml_backups/**")
                .addResourceLocations("file:" + xmlBackupDirectory + "/");

    }

	
	

}
