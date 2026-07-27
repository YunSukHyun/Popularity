package com.example.popularity.controller;

import com.example.popularity.service.FirebaseStorageService;
import com.google.firebase.FirebaseApp;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/test")
public class TestFirebaseController {

    private final FirebaseApp firebaseApp;
    private final FirebaseStorageService firebaseStorageService;

    @GetMapping("/firebase")
    public String testFirebase() {
        return "Firebase app name: " + firebaseApp.getName();
    }


}