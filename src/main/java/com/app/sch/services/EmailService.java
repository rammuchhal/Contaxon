package com.app.sch.services;

public interface EmailService {

    //
    void sendEmail(String to, String subject, String body);

    void sendEmailViaGmailApi(String accessToken, String to, String subject, String body);

}