package com.app.sch.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
// import org.springframework.web.bind.annotation.RestController;

import com.app.sch.entities.User;
import com.app.sch.forms.UserForm;
import com.app.sch.helpers.Message;
import com.app.sch.helpers.MessageType;
import com.app.sch.services.UserService;
import com.app.sch.services.impl.EmailVerifierService;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

@Controller
public class PageController {

    @Autowired
    private UserService userService;

    @Autowired
    private EmailVerifierService emailVerifierService;

    @GetMapping("/")
    public String index() {
        return "redirect:/home";
    }

    @RequestMapping("/home")
    public String home(Model model) {
        System.out.println("Home Page Handler");
        model.addAttribute("message", "Welcome to the Home Page!");
        model.addAttribute("name", "My Home Page");
        model.addAttribute("description", "This is the home page of the application.");
        model.addAttribute("githubLink", "https://github.com/rammuchhal");

        return "home";
    }

    @RequestMapping("/about")
    public String aboutPage() {
        System.out.println("About Page loading");
        return "about";
    }

    @RequestMapping("/services")
    public String servicesPage() {
        System.out.println("Services Page loading");
        return "services";
    }

    // contact
    @GetMapping("/contact")
    public String contact() {
        System.out.println("Contact Page loading");
        return "contact";
    }

    // login
    @GetMapping("/login")
    public String login() {
        System.out.println("Login Page loading");
        return "login";
    }

    // register
    @GetMapping("/register")
    public String register(Model model) {
        System.out.println("Register Page loading");
        UserForm userForm = new UserForm();
        model.addAttribute("userForm", userForm);
        model.addAttribute("type", "success");
        return "register";
    }

    // processing the register

    @PostMapping("/do-register")
    public String processRegister(@Valid @ModelAttribute UserForm userForm, BindingResult rBindingResult,
            HttpSession session, Model model) {

        System.out.println("Processing Register Page loading");

        if (userService.isUserExistByEmail(userForm.getEmail())) {
            rBindingResult.rejectValue("email", "error.email", "Email already exists");
        }

        if (!emailVerifierService.isDeliverable(userForm.getEmail())) {
            rBindingResult.rejectValue("email", "error.email", "Email address is not reachable");
        }

        if (rBindingResult.hasErrors()) {
            model.addAttribute("userForm", userForm);
            return "register";
        }

        // Save user and send verification link
        User user = new User();
        user.setName(userForm.getName());
        user.setEmail(userForm.getEmail());
        user.setPassword(userForm.getPassword());
        user.setPhoneNumber(userForm.getPhoneNumber());
        user.setAbout(userForm.getAbout());
        user.setEnabled(false);
        user.setProfilePic("https://photos.app.goo.gl/hi6XfyxEh5GKJahR8");

        userService.saveUser(user);

        Message message = Message.builder()
                .content("Click on the verification Link sent to your email to complete registration.")
                .type(MessageType.green)
                .build();

        session.setAttribute("message", message);

        return "redirect:/register";
    }

}
