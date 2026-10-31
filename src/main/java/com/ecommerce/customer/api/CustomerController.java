package com.ecommerce.customer.api;

import com.ecommerce.customer.application.CustomerApplicationService;
import com.ecommerce.customer.application.CustomerResponse;
import com.ecommerce.customer.application.GetCustomerByIdQuery;
import com.ecommerce.customer.application.RegisterCustomerCommand;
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
}