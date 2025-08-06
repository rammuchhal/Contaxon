package com.app.sch.controllers;

import java.security.Principal;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientService;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.app.sch.entities.User;
import com.app.sch.forms.EmailForm;
import com.app.sch.helpers.Helper;
import com.app.sch.services.EmailService;
import com.app.sch.services.UserService;
import com.app.sch.services.impl.GmailApiService;

@Controller
@RequestMapping("/user")
public class UserController {

    private Logger logger = LoggerFactory.getLogger(UserController.class);

    @Autowired
    private EmailService emailService;

    @Autowired
    private UserService userService;

    @Autowired
    private GmailApiService gmailApiService;

    @Autowired
    private OAuth2AuthorizedClientService authorizedClientService;

    // user dashbaord page

    @RequestMapping(value = "/dashboard")
    public String userDashboard() {
        System.out.println("User dashboard");
        return "user/dashboard";
    }

    // user profile page

    @RequestMapping(value = "/profile")
    public String userProfile(Model model, Authentication authentication) {

        return "user/profile";
    }

    @GetMapping("/send_email_page")
    public String emailPage(Model model) {
        model.addAttribute("emailForm", new EmailForm());
        return "user/send_email_page";
    }

    @PostMapping("/send-email")
    public String sendEmail(@ModelAttribute EmailForm emailForm,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {
        try {
            if (authentication instanceof OAuth2AuthenticationToken oauth2Token) {

                String registrationId = oauth2Token.getAuthorizedClientRegistrationId();

                if (registrationId.equalsIgnoreCase("google")) {
                    OAuth2AuthorizedClient authorizedClient = authorizedClientService.loadAuthorizedClient(
                            registrationId, oauth2Token.getName());

                    if (authorizedClient != null && authorizedClient.getAccessToken() != null) {
                        String accessToken = authorizedClient.getAccessToken().getTokenValue();
                        emailService.sendEmailViaGmailApi(accessToken, emailForm.getTo(), emailForm.getSubject(),
                                emailForm.getBody());
                    } else {
                        // fallback to app email
                        emailService.sendEmail(emailForm.getTo(), emailForm.getSubject(), emailForm.getBody());
                    }
                } else {

                    emailService.sendEmail(emailForm.getTo(), emailForm.getSubject(), emailForm.getBody());
                }

            } else {
                // Not OAuth login, fallback to app email
                emailService.sendEmail(emailForm.getTo(), emailForm.getSubject(), emailForm.getBody());
            }

            redirectAttributes.addFlashAttribute("message", "Email sent successfully!");

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("message", "Error sending email: " + e.getMessage());
            e.printStackTrace();
        }

        return "redirect:/user/send_email_page";
    }

    private String getAccessToken(OAuth2AuthenticationToken authentication) {
        OAuth2AuthorizedClient client = authorizedClientService
                .loadAuthorizedClient(
                        authentication.getAuthorizedClientRegistrationId(),
                        authentication.getName());

        return client.getAccessToken().getTokenValue();
    }

}