package com.tripsync.invitation.service;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class InvitationEmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String mailUsername;

    @Value("${spring.mail.password}")
    private String mailPassword;

    @Value("${app.invitation.base-url}")
    private String baseUrl;

    public void sendInvitation(String inviteeEmail, String tripTitle, String rawToken) {
        if (mailUsername.isBlank() || mailPassword.isBlank()) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Invitation email is not configured");
        }

        String invitationUrl = baseUrl+"/invitations/accept?token="+rawToken;
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(mailUsername);
        message.setTo(inviteeEmail);
        message.setSubject("TripSync - Invitation to join trip: " + tripTitle);
        message.setText("You have been invited to join the trip: " + tripTitle +
                "\n\n Please click the following link to accept the invitation: " + invitationUrl+"\n\n+" +
                "This invitation will expire in 48 hours." + "\n\n"+
                "If you did not expect this invitation, please ignore this email.");
        mailSender.send(message);

    }

}
