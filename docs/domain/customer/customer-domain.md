# Customer Aggregate - Business Rules

**Bounded Context:** Customer  
**Aggregate Root:** Customer
---

## Overview

The Customer aggregate represents an individual registered user/customer in the e-commerce system.
It encapsulates personal identification and contact information, mapping directly to the Oracle `CUSTOMERS` table.

---

## Database Schema Mapping (`CUSTOMERS`)

| Column Name | DB Type | Domain Representation | Nullable | Description |
| :--- | :--- | :--- | :--- | :--- |
| `CUSTOMER_ID` | `NUMBER` | `CustomerId` | PK (Auto) | Unique customer identifier (Shared Kernel) |
| `EMAIL_ADDRESS` | `VARCHAR2(255)` | `EmailAddress` / `String` | NO (Unique) | Customer's unique email address |
| `FULL_NAME` | `VARCHAR2(255)` | `String` | NO | Full name of the customer |

---

## Business Rules

### Category 1: Customer Creation & Reconstitution

#### Rule 1.1: Valid Customer Creation
**As a** customer registration system  
**I want to** create a customer with a valid email and full name  
**So that** the customer account is registered and can place orders

- ✅ Customer can be created without an ID (for new entities to be persisted)
- ✅ Customer can be created with a pre-assigned `CustomerId`
- ✅ Customer can be reconstituted with an existing `CustomerId`
- ❌ Reconstitution with null `CustomerId` throws `CustomerValidationException`

**Test:** `should_create_customer_with_valid_attributes()`

---

#### Rule 1.2: Email Address Invariant
**As a** system  
**I want to** reject invalid, blank, or excessively long email addresses  
**So that** all customer email addresses are properly formatted and valid for communication

- ❌ Email address cannot be null or blank
- ❌ Email address must match standard email pattern (`^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$`)
- ❌ Email address cannot exceed 255 characters
- ❌ Throws `CustomerValidationException`

**Test:** `should_throw_exception_when_email_is_invalid()`

---

#### Rule 1.3: Full Name Invariant
**As a** system  
**I want to** reject blank or excessively long full names  
**So that** customer identity data remains clean and valid

- ❌ Full name cannot be null or blank
- ❌ Full name cannot exceed 255 characters
- ❌ Throws `CustomerValidationException`

**Test:** `should_throw_exception_when_full_name_is_invalid()`

---

### Category 2: Customer Profile Management

#### Rule 2.1: Update Customer Profile
**As a** customer  
**I want to** update my email address and full name  
**So that** my profile information remains up to date

- ✅ Email and full name are updated to new valid values
- ❌ Invariant validations (Rule 1.2 & Rule 1.3) apply to profile updates
- ❌ Throws `CustomerValidationException` if email or full name is invalid

**Test:** `should_update_customer_profile()`

---

### Category 3: Customer Identity & Equality

#### Rule 3.1: Aggregate Equality by CustomerId
**As a** system  
**I want** customer equality and hashcode to be based on `CustomerId`  
**So that** entities representing the same customer are treated as equal

- ✅ Two `Customer` instances with the same `CustomerId` are equal
- ✅ Two `Customer` instances without `CustomerId` are compared by instance identity

**Test:** `should_verify_customer_equality()`

---

## Invariants (Always True)

1. `CustomerId` is positive and non-null when retrieved from persistence.
2. `emailAddress` is never null or blank, ≤ 255 characters, and conforms to valid email format regex.
3. `fullName` is never null or blank and ≤ 255 characters.

---

## Implementation Status

| Rule | Status | Test Case | Target / Implementation |
| :--- | :---: | :--- | :--- |
| **Category 1: Creation & Reconstitution** | | | |
| 1.1 - Valid Customer Creation | 🟢 Done | ✅ `should_create_customer_with_valid_attributes()`<br>✅ `should_create_customer_with_pre_assigned_id()`<br>✅ `should_reconstitute_customer()`<br>✅ `should_throw_exception_when_reconstituting_with_null_id()` | `Customer.create(...)`<br>`Customer.reconstitute(...)` |
| 1.2 - Email Address Invariant | 🟢 Done | ✅ `should_throw_exception_when_email_is_invalid()` | `EmailAddress` / `Customer` validation |
| 1.3 - Full Name Invariant | 🟢 Done | ✅ `should_throw_exception_when_full_name_is_invalid()` | `Customer` name validation |
| **Category 2: Profile Management** | | | |
| 2.1 - Update Profile | 🟢 Done | ✅ `should_update_customer_profile()`<br>✅ `should_throw_exception_when_updating_profile_with_invalid_attributes()` | `Customer.updateProfile(...)` |
| **Category 3: Identity & Equality** | | | |
| 3.1 - Customer Equality | 🟢 Done | ✅ `should_verify_customer_equality()` | `Customer.equals()` & `Customer.hashCode()` |

*Legend: 🔴 TODO | 🟡 In Progress | 🟢 Done*

---

## Future Improvements / Nice to Have

- **EmailAddress Value Object:** Consider refactoring `String email` into a dedicated Java Record Value Object (`public record EmailAddress(String value)`) to encapsulate email regex/invariants and prevent primitive obsession across all layers.
---

## Related Documentation
- [Customer Application Layer](customer-application.md) *(Upcoming)*
- [Customer Infrastructure Layer](customer-infrastructure.md) *(Upcoming)*
- [Customer API Layer](customer-api.md) *(Upcoming)*