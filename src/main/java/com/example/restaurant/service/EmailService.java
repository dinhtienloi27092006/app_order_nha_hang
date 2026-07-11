package com.example.restaurant.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    @Autowired(required = false)
    private JavaMailSender mailSender;

    public void sendOtpEmail(String toEmail, String otp) {
        System.out.println("==================================================");
        System.out.println("MÃ OTP ĐÃ ĐƯỢC TẠO:");
        System.out.println("Email nhận: " + toEmail);
        System.out.println("Mã OTP: " + otp);
        System.out.println("==================================================");

        if (mailSender == null) {
            System.out.println("[EmailService] JavaMailSender chưa được cấu hình. Chỉ in OTP ra console.");
            return;
        }

        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(toEmail);
            message.setSubject("Mã OTP Khôi Phục Mật Khẩu");
            message.setText("Chào bạn,\n\nMã OTP khôi phục mật khẩu của bạn là: " + otp + "\nMã này có hiệu lực trong 5 phút. Vui lòng không chia sẻ mã này cho bất kỳ ai.");
            mailSender.send(message);
            System.out.println("[EmailService] Đã gửi email thành công tới " + toEmail);
        } catch (Exception e) {
            System.err.println("[EmailService] Lỗi gửi email OTP tới " + toEmail + ": " + e.getMessage());
        }
    }
}
