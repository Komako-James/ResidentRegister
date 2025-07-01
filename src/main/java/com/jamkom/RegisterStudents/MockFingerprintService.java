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
import org.springframework.stereotype.Service;

@Profile("test")
@Service
public class MockFingerprintService implements FingerprintService{
	
	
	@Override
    public byte[] captureFingerprintTemplate() {
        byte[] template = new byte[512];
        new Random().nextBytes(template);
        return template;
    }
    
    @Override
    public byte[] captureFingerprintImage() {
        try {
            BufferedImage image = new BufferedImage(200, 200, BufferedImage.TYPE_INT_RGB);
            Graphics2D g = image.createGraphics();
            g.setColor(Color.WHITE);
            g.fillRect(0, 0, 200, 200);
            g.setColor(Color.BLACK);
            g.drawString("Fingerprint", 50, 100);
            g.dispose();
            
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            ImageIO.write(image, "png", baos);
            return baos.toByteArray();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
    
    @Override
    public boolean verifyFingerprint(byte[] storedTemplate, byte[] newSample) {
        return Arrays.equals(storedTemplate, newSample);
    }

}
