package com.maaz.ecommerce.service;

import com.maaz.ecommerce.model.User;
import com.maaz.ecommerce.repo.UserRepository;
import com.maaz.ecommerce.security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public UserService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public User registerUser(User user) {
        String phone = user.getPhoneNumber();
        phone = phone == null ? "" : phone.replaceAll("[\\s()-]", "");
        if (phone.matches("[6-9][0-9]{9}")) {
            phone = "+91" + phone;
        }
        if (!phone.matches("[+][1-9][0-9]{7,14}") ||
                (phone.startsWith("+91") && !phone.matches("[+]91[6-9][0-9]{9}"))) {
            throw new IllegalArgumentException("Enter a 10-digit Indian mobile number or include your country code.");
        }
        user.setPhoneNumber(phone);
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        return userRepository.save(user);
    }

    public String loginUser(String email, String password) {
        User user = userRepository.findByEmail(email);

        if (user != null && passwordEncoder.matches(password, user.getPassword())) {
            return jwtService.generateToken(
                    user.getEmail(),
                    user.getRole().name()
            );
        }

        return null;
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }
}
