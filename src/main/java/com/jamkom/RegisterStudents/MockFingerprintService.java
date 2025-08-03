package com.jamkom.RegisterStudents;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Arrays;
import java.util.Random;

import javax.imageio.ImageIO;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

@Service
@Profile("test")

public class MockFingerprintService implements FingerprintService{
	
	
	@Override
    public byte[] captureFingerprintTemplate() {
        byte[] template = new byte[512];
        new Random().nextBytes(template);
        return template;
    }
    
//    @Override
//    public byte[] captureFingerprintImage() {
//        try {
//            BufferedImage image = new BufferedImage(200, 200, BufferedImage.TYPE_INT_RGB);
//            Graphics2D g = image.createGraphics();
//            g.setColor(Color.WHITE);
//            g.fillRect(0, 0, 200, 200);
//            g.setColor(Color.BLACK);
//            g.drawString("Fingerprint", 50, 100);
//            g.dispose();
//            
//            ByteArrayOutputStream baos = new ByteArrayOutputStream();
//            ImageIO.write(image, "png", baos);
//            return baos.toByteArray();
//        } catch (IOException e) {
//            throw new RuntimeException(e);
//        }
//    }
//    
//    @Override
//    public boolean verifyFingerprint(byte[] storedTemplate, byte[] newSample) {
//        return Arrays.equals(storedTemplate, newSample);
//    }

    
    @Override
    public byte[] captureFingerprintImage() {
        try {
            BufferedImage image = new BufferedImage(200, 200, BufferedImage.TYPE_INT_RGB);
            Graphics2D g = image.createGraphics();
            g.setColor(new Color(240, 230, 200)); // Skin tone
            g.fillRect(0, 0, 200, 200);
            
            // Draw random fingerprint lines
            g.setColor(Color.BLACK);
            for (int i = 0; i < 10; i++) {
                int startX = new Random().nextInt(200);
                int startY = new Random().nextInt(200);
                int endX = startX + new Random().nextInt(40) - 20;
                int endY = startY + new Random().nextInt(40) - 20;
                g.drawLine(startX, startY, endX, endY);
            }
            
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            ImageIO.write(image, "png", baos);
            return baos.toByteArray();
        } catch (IOException e) {
            throw new RuntimeException("Failed to generate mock fingerprint", e);
        }
    }
    
    @Override
    public boolean verifyFingerprint(byte[] stored, byte[] sample) {
        if (stored == null || sample == null) return false;
        int matchingBytes = 0;
        for (int i = 0; i < Math.min(stored.length, sample.length); i++) {
            if (stored[i] == sample[i]) matchingBytes++;
        }
        return ((double) matchingBytes / stored.length) > 0.8; // 80% similarity
    }

	@Override
	public Object getDeviceStatus() {
		// TODO Auto-generated method stub
		return null;
	}

}
