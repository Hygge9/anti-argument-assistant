package com.antiargument.assistant.controller;

import com.antiargument.assistant.model.RebuttalRequest;
import com.antiargument.assistant.model.RebuttalResponse;
import com.antiargument.assistant.service.RebuttalService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class RebuttalController {

    private final RebuttalService rebuttalService;

    @PostMapping("/rebuttal")
    public RebuttalResponse getRebuttal(@Valid @RequestBody RebuttalRequest request) {
        return rebuttalService.generateRebuttal(request);
    }
}
