package com.example.demo.controller;

import com.example.demo.dto.UserDTO;
import com.example.demo.dto.Request.RegistrationRequestDTO;
import com.example.demo.entities.User;
import com.example.demo.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "http://localhost:5173") // ✅ CORRECTION: 4200 → 5173
public class UserController {
    
    @Autowired
    private UserService userService;

    @GetMapping("/all")
    public List<UserDTO> getAllUsers() {
        System.out.println("✅ Endpoint /api/users/all appelé"); // ✅ AJOUT LOG
        return userService.findAll();
    }

    @GetMapping("/getById/{id}")
    public UserDTO getUserById(@PathVariable Long id) {
        return userService.findById(id);
    }

    @PostMapping("/save")
    public void createUser(@RequestBody UserDTO userDTO) {
        userService.save(userDTO);
    }

    @PutMapping("/update")
    public void updateUser(@RequestBody UserDTO userDTO) {
        userService.update(userDTO);
    }

    @DeleteMapping("/delete/{id}")
    public void deleteUser(@PathVariable Long id) {
        userService.deleteById(id);
    }
    
    @PostMapping("/register")
    public User register(@RequestBody RegistrationRequestDTO request) {
        return userService.registerUser(request);
    }
    
}