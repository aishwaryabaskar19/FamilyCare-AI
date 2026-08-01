package com.familyai.controller;

import com.familyai.model.ChatRequest;
import com.familyai.service.AiService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ai")
@CrossOrigin(origins = "*")
public class AiController {

  @Autowired
  private AiService aiService;

  @PostMapping("/chat")
  public String chat(@RequestBody ChatRequest request) {
    return aiService.processMessage(request.getMessage());
  }
}
