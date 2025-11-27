package com.example.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import com.example.service.UserService;
import com.example.model.User;

@Controller
@RequestMapping("/users")
public class UserController {

    @Autowired
    private UserService userService;

    // Daftar Pengguna
    @GetMapping
    public String listUsers(Model model) {
        model.addAttribute("users", userService.findAll());
        return "users/list";
    }

    // Formulir Tambah atau Edit Pengguna
    @GetMapping("/form")
    public String formUser(@RequestParam(value = "id", required = false) Long id, Model model) {
        User user = (id != null) ? userService.findById(id) : new User();
        model.addAttribute("user", user);
        return "users/form";
    }

    // Metode baru untuk menangani klik tombol Edit
    @GetMapping("/edit/{id}")
    public String editUser(@PathVariable("id") Long id, Model model) { // <-- Menambahkan ("id")
        // Redirect ke metode formUser dengan id sebagai parameter
        return "redirect:/users/form?id=" + id;
    }

    // Simpan Pengguna
    @PostMapping("/save")
    public String saveUser(@ModelAttribute User user) {
        userService.save(user);
        return "redirect:/users";
    }

    // Hapus Pengguna
    @GetMapping("/delete/{id}")
    public String deleteUser(@PathVariable("id") Long id) { // <-- Menambahkan ("id")
        userService.delete(id);
        return "redirect:/users";
    }
}