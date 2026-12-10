package com.example.smartqueueapi.controller;

import com.example.smartqueueapi.dto.request.CustomerRequest;
import com.example.smartqueueapi.dto.response.CustomerResponse;
import com.example.smartqueueapi.dto.response.QueuePositionResponse;
import com.example.smartqueueapi.service.QueueService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/queue")
@RequiredArgsConstructor
public class QueueController {
    private final QueueService queueService;

    @PostMapping
    public ResponseEntity<CustomerResponse> addCustomer(@Valid @RequestBody CustomerRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(queueService.addCustomer(request));
    }

    @GetMapping
    public ResponseEntity<List<CustomerResponse>> getWaitingCustomers() {
        return ResponseEntity.ok(queueService.getWaitingCustomers());
    }

    @GetMapping("/{id}")
    public ResponseEntity<QueuePositionResponse> getCustomerPosition(@PathVariable Long id) {
        return ResponseEntity.ok(queueService.getCustomerPosition(id));
    }

    @PostMapping("/next")
    public ResponseEntity<CustomerResponse> callNextCustomer() {
        return ResponseEntity.ok(queueService.callNextCustomer());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCustomer(@PathVariable Long id) {
        queueService.deleteCustomer(id);
        return ResponseEntity.noContent().build();
    }
}
