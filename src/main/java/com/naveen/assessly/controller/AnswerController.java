package com.naveen.assessly.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/answers")
public class AnswerController {

    @PostMapping
    public ResponseEntity<String> submitAnswer(
            @RequestBody String answer) {

        return ResponseEntity.ok("Answer received successfully!");
    }
}