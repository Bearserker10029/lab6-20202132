package org.example.lab620202132.controller;

import org.example.lab620202132.repository.UserRepository;
import org.springframework.security.web.authentication.SavedRequestAwareAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class LoginController {

    @Component
    public static class RoleBasedSuccessHandler extends SavedRequestAwareAuthenticationSuccessHandler {

        private final UserRepository usuarioRepository;

        public RoleBasedSuccessHandler(UserRepository usuarioRepository) {
            this.usuarioRepository = usuarioRepository;
        }
    }
}
