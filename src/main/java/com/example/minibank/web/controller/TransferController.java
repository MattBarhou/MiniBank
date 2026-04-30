package com.example.minibank.web.controller;

import com.example.minibank.service.TransferService;
import com.example.minibank.web.dto.TransferDtos;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/transfers")
public class TransferController {
    private final TransferService transferService;

    public TransferController(TransferService transferService) {
        this.transferService = transferService;
    }

    @PostMapping
    public TransferDtos.TransferResponse transfer(@Valid @RequestBody TransferDtos.TransferRequest request, Authentication authentication) {
        return transferService.transfer(authentication.getName(), request);
    }
}
