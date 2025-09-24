package com.example.foodorder.service;

import com.example.foodorder.model.Role;
import com.example.foodorder.model.User;
import com.example.foodorder.repository.RoleRepository;
import com.example.foodorder.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;


    public User registerUser(String fullName, String email, String rawPassword) {
        if (userRepository.findByEmail(email).isPresent()) {
            throw new RuntimeException("Email već postoji!");
        }

        Role userRole = roleRepository.findByName("ROLE_USER")
                .orElseThrow(() -> new RuntimeException("ROLE_USER not found in database"));

        User user = new User(fullName, email, passwordEncoder.encode(rawPassword), userRole);

        return userRepository.save(user);
    }


    public User getByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Korisnik nije pronađen"));
    }


    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public User getUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Korisnik nije pronađen"));
    }

    public void updateUser(Long id, User updatedUser) {
        User existingUser = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Korisnik nije pronađen"));

        existingUser.setFullName(updatedUser.getFullName());
        existingUser.setEmail(updatedUser.getEmail());
        existingUser.setPassword(updatedUser.getPassword());


        Role role = roleRepository.findById(updatedUser.getRole().getId())
                .orElseThrow(() -> new RuntimeException("Rola nije pronađena"));

        existingUser.setRole(role);

        userRepository.save(existingUser);
    }

    public void deleteUser(Long id) {
        User user = getUserById(id);
        if (!user.getOrders().isEmpty()) {
            throw new RuntimeException("Korisnik ima narudžbine i ne može biti obrisan!");
        }
        userRepository.delete(user);
    }

}
