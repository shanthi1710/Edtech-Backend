package com.project.project.service;

import com.project.project.entity.User;
import lombok.RequiredArgsConstructor;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;

    public void sendOtp(String to, String otp) {

        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(to);
        message.setSubject("Password Reset OTP - EdTech");
        message.setText(
                "Your OTP for password reset is: " + otp +
                        "\n\nThis OTP is valid for 5 minutes."
        );

        mailSender.send(message);
    }

    public void sendNewUserWelcomeMail(User user, String rawPassword) {

        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(user.getEmail());
        message.setSubject("Welcome to EdTech – Your Login Details");

        message.setText(
                "🎉 Welcome to EdTech!\n\n" +

                        "Your account has been successfully created on the EdTech platform.\n\n" +

                        "🔐 Your login credentials:\n" +
                        "Email: " + user.getEmail() + "\n" +
                        "Password: " + rawPassword + "\n\n" +

                        "⚠ For security reasons, please change your password immediately.\n\n" +

                        "Steps to change password:\n" +
                        "1. Go to the Login page\n" +
                        "2. Click on 'Forgot Password'\n" +
                        "3. Enter your email\n" +
                        "4. Click on 'Send OTP'\n" +
                        "5. Verify the OTP\n" +
                        "6. Enter your new password\n\n" +

                        "Thank you,\nEdTech Team"
        );

        mailSender.send(message);
    }


}
