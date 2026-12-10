package com.example.smartqueueapi.service;

import com.example.smartqueueapi.dto.request.CustomerRequest;
import com.example.smartqueueapi.dto.response.CustomerResponse;
import com.example.smartqueueapi.dto.response.QueuePositionResponse;
import com.example.smartqueueapi.enums.QueueStatus;
import com.example.smartqueueapi.exception.ResourceNotFoundException;
import com.example.smartqueueapi.model.Customer;
import com.example.smartqueueapi.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class QueueService {

    private final CustomerRepository customerRepository;

    @Transactional
    public CustomerResponse addCustomer(CustomerRequest request) {
        Customer customer = Customer.builder()
                .name(request.getName())
                .status(QueueStatus.Waiting)
                .build();

        Customer saved = customerRepository.save(customer);
        return mapToResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<CustomerResponse> getWaitingCustomers() {
        return customerRepository.findAllByStatusOrderByCreatedAtAscIdAsc(QueueStatus.Waiting)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public QueuePositionResponse getCustomerPosition(Long id) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + id));

        if (customer.getStatus() == QueueStatus.Waiting) {
            long aheadCount = customerRepository.countAheadInQueue(
                    QueueStatus.Waiting, customer.getCreatedAt(), customer.getId());
            int position = (int) aheadCount + 1;
            return QueuePositionResponse.builder()
                    .id(customer.getId())
                    .name(customer.getName())
                    .status(customer.getStatus())
                    .position(position)
                    .message("You are currently at position " + position + " in the queue.")
                    .build();
        }

        return QueuePositionResponse.builder()
                .id(customer.getId())
                .name(customer.getName())
                .status(customer.getStatus())
                .position(0)
                .message("Customer is no longer waiting (Current status: " + customer.getStatus() + ").")
                .build();
    }

    @Transactional
    public CustomerResponse callNextCustomer() {
        customerRepository.findFirstByStatusOrderByCreatedAtAscIdAsc(QueueStatus.Serving)
                .ifPresent(current -> {
                    current.setStatus(QueueStatus.Completed);
                    customerRepository.save(current);
                });

        Customer nextCustomer = customerRepository.findFirstByStatusOrderByCreatedAtAscIdAsc(QueueStatus.Waiting)
                .orElseThrow(() -> new ResourceNotFoundException("Növbədə gözləyən müştəri yoxdur"));

        nextCustomer.setStatus(QueueStatus.Serving);
        Customer updated = customerRepository.save(nextCustomer);
        return mapToResponse(updated);
    }

    @Transactional
    public void deleteCustomer(Long id) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No waiting customers in the queue"));
        customerRepository.delete(customer);
    }

    private CustomerResponse mapToResponse(Customer customer) {
        return CustomerResponse.builder()
                .id(customer.getId())
                .name(customer.getName())
                .createdAt(customer.getCreatedAt())
                .status(customer.getStatus())
                .build();
    }
}
