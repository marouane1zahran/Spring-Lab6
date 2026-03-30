package com.example.Thymeleaf.controller;


import com.example.Thymeleaf.model.User;
import com.example.Thymeleaf.repository.UserRepository;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/utilisateurs")
public class UserController {

    private final UserRepository repository;

    public UserController(UserRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public String fetchAllUsers(Model uiModel) {
        uiModel.addAttribute("listeUtilisateurs", repository.findAll());
        return "index";
    }

    @GetMapping("/nouveau")
    public String renderCreationForm(Model uiModel) {
        uiModel.addAttribute("personne", new User());
        return "add-user";
    }

    @PostMapping("/enregistrer")
    public String persistUser(@Valid @ModelAttribute("personne") User person, BindingResult validationResult) {
        if (validationResult.hasErrors()) {
            return "add-user";
        }
        repository.save(person);
        return "redirect:/utilisateurs";
    }

    @GetMapping("/editer/{id}")
    public String renderUpdateForm(@PathVariable("id") Long userId, Model uiModel) {
        User existingRecord = repository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Identifiant invalide : " + userId));
        uiModel.addAttribute("personne", existingRecord);
        return "update-user";
    }

    @PostMapping("/modifier/{id}")
    public String applyUpdate(@PathVariable("id") Long userId, @Valid @ModelAttribute("personne") User person, BindingResult validationResult) {
        if (validationResult.hasErrors()) {
            person.setId(userId);
            return "update-user";
        }
        person.setId(userId);
        repository.save(person);
        return "redirect:/utilisateurs";
    }

    @GetMapping("/supprimer/{id}")
    public String deleteUser(@PathVariable("id") Long userId) {
        User targetUser = repository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Identifiant invalide : " + userId));
        repository.delete(targetUser);
        return "redirect:/utilisateurs";
    }
}