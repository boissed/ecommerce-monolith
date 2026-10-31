package com.ecommerce.customer.api;

import com.ecommerce.customer.application.*;
import com.ecommerce.shared.domain.CustomerId;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@RequestMapping("/api/customers")
@RequiredArgsConstructor
public class CustomerController {

    private final CustomerApplicationService customerService;

    @PostMapping
    public ResponseEntity<CustomerRegistrationResponse> registerCustomer(
            @Valid @RequestBody RegisterCustomerRequest request
    ) {
        CustomerId customerId = customerService.registerCustomer(
                new RegisterCustomerCommand(request.email(), request.fullName())
        );

        URI location = URI.create("/api/customers/" + customerId.value());
        return ResponseEntity.created(location)
                .body(new CustomerRegistrationResponse(customerId.value()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<CustomerResponseDto> getCustomerById(@PathVariable Long id) {
        CustomerResponse customerResponse = customerService.getCustomerById(
                new GetCustomerByIdQuery(new CustomerId(id))
        );
        return ResponseEntity.ok(CustomerResponseDto.from(customerResponse));
    }

    @GetMapping
    public ResponseEntity<CustomerResponseDto> getCustomerByEmail(@RequestParam String email) {
        CustomerResponse customerResponse = customerService.getCustomerByEmail(
                new GetCustomerByEmailQuery(email)
        );
        return ResponseEntity.ok(CustomerResponseDto.from(customerResponse));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Void> updateCustomerProfile(
            @PathVariable Long id,
            @Valid @RequestBody UpdateCustomerProfileRequest request
    ) {
        customerService.updateCustomerProfile(
                new UpdateCustomerProfileCommand(new CustomerId(id), request.email(), request.fullName())
        );
        return ResponseEntity.noContent().build();
    }
}