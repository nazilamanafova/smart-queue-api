package com.example.smartqueueapi.dto.response;

import com.example.smartqueueapi.enums.QueueStatus;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class QueuePositionResponse {
    private Long id;
    private String name;
    private QueueStatus status;
    private Integer position;
    private String message;
}
