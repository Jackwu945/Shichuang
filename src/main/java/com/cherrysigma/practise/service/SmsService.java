package src.main.java.com.cherrysigma.practise.service;

import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

@Service
public class SmsService {
    // In-memory storage for verification codes (in production, use Redis or similar)
    private Map<Integer, String> verificationCodes = new HashMap<>();

    public String generateVerificationCode(Integer userId) {
        String code = String.format("%06d", new Random().nextInt(999999));
        verificationCodes.put(userId, code);
        return code;
    }

    public boolean verifyCode(Integer userId, String code) {
        String storedCode = verificationCodes.get(userId);
        if (storedCode != null && storedCode.equals(code)) {
            verificationCodes.remove(userId);
            return true;
        }
        return false;
    }

    public void sendVerificationSms(String phone, String code) {
        // Implementation to send SMS
        // In a real application, use an SMS gateway service
        System.out.println("Sending verification code " + code + " to phone: " + phone);
    }
}