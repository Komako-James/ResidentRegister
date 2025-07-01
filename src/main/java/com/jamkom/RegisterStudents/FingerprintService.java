package com.jamkom.RegisterStudents;

public interface FingerprintService {
	
    byte[] captureFingerprintTemplate();
    byte[] captureFingerprintImage();
    boolean verifyFingerprint(byte[] storedTemplate, byte[] newSample);


}
