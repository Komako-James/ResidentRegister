package com.jamkom.RegisterStudents;

import org.springframework.stereotype.Component;

@Component
public interface FingerprintService {
	
    byte[] captureFingerprintTemplate();
    byte[] captureFingerprintImage();
    boolean verifyFingerprint(byte[] storedTemplate, byte[] newSample);
	Object getDeviceStatus();


}
