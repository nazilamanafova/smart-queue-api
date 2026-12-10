package com.example.smartqueueapi.dto.response;

import com.example.smartqueueapi.enums.QueueStatus;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class CustomerResponse {
    private Long id;
    private String name;
    private LocalDateTime createdAt;
    private QueueStatus status;
}
