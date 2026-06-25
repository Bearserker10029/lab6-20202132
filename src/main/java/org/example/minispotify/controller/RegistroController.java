package org.example.minispotify.controller;

import jakarta.validation.Valid;
import org.example.minispotify.entity.Role;
import org.example.minispotify.entity.User;
import org.example.minispotify.repository.RoleRepository;
import org.example.minispotify.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/registro")
public class RegistroController {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    public RegistroController(UserRepository userRepository,
                              RoleRepository roleRepository,
                              PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping("")
    public String form(Model model) {
        model.addAttribute("usuario", new User());
        return "registro";
    }

    @PostMapping("/guardar")
    public String guardar(@Valid @ModelAttribute("usuario") User usuario,
                          BindingResult bindingResult,
                          Model model) {

        if (bindingResult.hasErrors()) {
            return "registro";
        }

        if (userRepository.findByUsername(usuario.getUsername()) != null) {
            model.addAttribute("error", "El nombre de usuario ya está registrado.");
            return "registro";
        }

        // Todo registro público es USER. Para crear ADMIN hacerlo directo en BD.
        Role rolUser = roleRepository.findByName("ROLE_USER");
        usuario.setRole(rolUser);
        usuario.setEnabled(true);
        usuario.setPassword(passwordEncoder.encode(usuario.getPassword()));

        userRepository.save(usuario);

        return "redirect:/login?registro=ok";
    }
}