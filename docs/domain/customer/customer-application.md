# Customer Application Layer - Use Cases

**Bounded Context:** Customer  
**Layer:** Application Layer
---

## Overview

The Customer Application Layer coordinates customer-related use cases such as registration, customer lookup, and profile management. It acts as the boundary between external delivery mechanisms, such as REST controllers, and the internal Customer domain model.

This layer does not contain business invariants that belong to the domain model. Instead, it orchestrates domain behavior, repository access, application-level checks, transaction boundaries, and response mapping.

---

## Application Layer Responsibilities

- **Use Case Orchestration**: Coordinates customer registration, retrieval, and profile update flows.
- **Repository Access**: Uses the `CustomerRepository` abstraction to persist and load `Customer` aggregates.
- **Transaction Management**: Defines transactional boundaries around state-changing customer operations.
- **Application Validation**: Performs application-level checks such as customer email uniqueness.
- **Exception Translation**: Raises application/domain-specific exceptions for duplicate emails or missing customers.
- **Data Transformation**: Maps domain aggregates to application response DTOs where needed.

---

## Use Cases

### UC-1: Register Customer

**Description:** Registers a new customer account with a unique email address and full name.

**Command:**

```java
RegisterCustomerCommand {
    String email
    String fullName
}
```

**Query Result:**

```java
CustomerId customerId
```

**Flow:**

1. Receive `RegisterCustomerCommand`.
2. Check whether the email is already used via `CustomerRepository.existsByEmail(email)`.
3. If email already exists, throw a duplicate email exception.
4. Create a new customer using `Customer.create(email, fullName)`.
5. Save the customer via `CustomerRepository.save(customer)`.
6. Return the saved customer's `CustomerId`.

**Exception Scenarios:**

- Duplicate email exception if the email address is already registered.
- `CustomerValidationException` if email or full name violates domain invariants.

---

### UC-2: Get Customer by ID

**Description:** Retrieves an existing customer by `CustomerId`.

**Query:**

```java
GetCustomerByIdQuery {
    CustomerId customerId
}
```

**Query Result:**

```java
CustomerResponse {
    CustomerId id
    String email
    String fullName
}
```

**Flow:**

1. Receive `GetCustomerByIdQuery`.
2. Load customer from `CustomerRepository.findById(customerId)`.
3. If not found, throw `CustomerNotFoundException`.
4. Map `Customer` aggregate to `CustomerResponse`.
5. Return response.

**Exception Scenarios:**

- `CustomerNotFoundException` if customer with specified ID does not exist.

---

### UC-3: Get Customer by Email

**Description:** Retrieves an existing customer by email address.

**Query:**

```java
GetCustomerByEmailQuery {
    String email
}
```

**Query Result:**

```java
CustomerResponse {
    CustomerId id
    String email
    String fullName
}
```

**Flow:**

1. Receive `GetCustomerByEmailQuery`.
2. Load customer from `CustomerRepository.findByEmail(email)`.
3. If not found, throw `CustomerNotFoundException`.
4. Map `Customer` aggregate to `CustomerResponse`.
5. Return response.

**Exception Scenarios:**

- `CustomerNotFoundException` if customer with specified email does not exist.

---

### UC-4: Update Customer Profile

**Description:** Updates an existing customer's email address and full name.

**Command:**

```java
UpdateCustomerProfileCommand {
    CustomerId customerId
    String email
    String fullName
}
```

**Query Result:**

```java
void
```

**Flow:**

1. Receive `UpdateCustomerProfileCommand`.
2. Load existing customer from `CustomerRepository.findById(customerId)`.
3. If not found, throw `CustomerNotFoundException`.
4. If the email has changed, check whether the new email is already used.
5. If the new email is used by another customer, throw a duplicate email exception.
6. Call domain behavior: `customer.updateProfile(email, fullName)`.
7. Save updated customer via `CustomerRepository.save(customer)`.

**Exception Scenarios:**

- `CustomerNotFoundException` if customer with specified ID does not exist.
- Duplicate email exception if the new email address is already used by another customer.
- `CustomerValidationException` if email or full name violates domain invariants.

---

## Application Service Interface

```java
public interface CustomerApplicationService {
    // Commands
    CustomerId registerCustomer(RegisterCustomerCommand command);
    void updateCustomerProfile(UpdateCustomerProfileCommand command);

    // Queries
    CustomerResponse getCustomerById(GetCustomerByIdQuery query);
    CustomerResponse getCustomerByEmail(GetCustomerByEmailQuery query);
}
```

---

## Repository Contract

The Customer Application Layer depends on the domain repository abstraction:

```java
public interface CustomerRepository {
    Customer save(Customer customer);
    Optional<Customer> findById(CustomerId customerId);
    Optional<Customer> findByEmail(String email);
    boolean existsByEmail(String email);
}
```

The concrete persistence implementation will be provided in the Customer Infrastructure Layer.

---

## Implementation Status

| Use Case | Status | Test Case | Target / Implementation |
| :--- | :---: | :--- | :--- |
| **Category 1: Customer Registration** | | | |
| APP-1.1 - Register Customer | 🟢 Done | ✅ `should_register_customer()` | `CustomerApplicationService.registerCustomer(...)` |
| APP-1.2 - Reject Duplicate Email During Registration | 🔴 TODO | ⬜ `should_throw_exception_when_registering_with_existing_email()` | `CustomerApplicationService.registerCustomer(...)` |
| **Category 2: Customer Retrieval** | | | |
| APP-2.1 - Get Customer by ID | 🔴 TODO | ⬜ `should_get_customer_by_id()` | `CustomerApplicationService.getCustomerById(...)` |
| APP-2.2 - Reject Missing Customer by ID | 🔴 TODO | ⬜ `should_throw_exception_when_customer_id_not_found()` | `CustomerApplicationService.getCustomerById(...)` |
| APP-2.3 - Get Customer by Email | 🔴 TODO | ⬜ `should_get_customer_by_email()` | `CustomerApplicationService.getCustomerByEmail(...)` |
| APP-2.4 - Reject Missing Customer by Email | 🔴 TODO | ⬜ `should_throw_exception_when_customer_email_not_found()` | `CustomerApplicationService.getCustomerByEmail(...)` |
| **Category 3: Customer Profile Management** | | | |
| APP-3.1 - Update Customer Profile | 🔴 TODO | ⬜ `should_update_customer_profile()` | `CustomerApplicationService.updateCustomerProfile(...)` |
| APP-3.2 - Reject Profile Update for Missing Customer | 🔴 TODO | ⬜ `should_throw_exception_when_updating_missing_customer()` | `CustomerApplicationService.updateCustomerProfile(...)` |
| APP-3.3 - Reject Duplicate Email During Profile Update | 🔴 TODO | ⬜ `should_throw_exception_when_updating_profile_with_existing_email()` | `CustomerApplicationService.updateCustomerProfile(...)` |

*Legend: 🔴 TODO | 🟡 In Progress | 🟢 Done*

---

## Related Documentation

- [Customer Domain Business Rules](customer-domain.md)
- [Customer Infrastructure Layer](customer-infrastructure.md) *(Upcoming)*
- [Customer API Layer](customer-api.md) *(Upcoming)*