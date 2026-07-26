# Entity
The `entity` package contains the application's JPA entities.

These classes represent database tables and define the domain model 
of the payment gateway.

Each entity is responsible for storing business data and maintaining 
relationships with other entities through JPA mappings.

### Entities Include
- [BaseEntity](#baseentity)
- [Money](#money)

## BaseEntity
The `BaseEntity` is an abstract mapped superclass that provides 
automatic timestamp auditing for all JPA entities across the 
application.
### Features
* Automated Timestamps: Tracks creation and modification times automatically using Spring Data JPA.
* Code Reusability: Prevents duplicate createdAt and updatedAt field declarations across entity models.

### Field Overview
* createdAt (LocalDateTime): Marked with @CreatedDate. Automatically populated when the entity is first persisted.
* updatedAt (LocalDateTime): Marked with @LastModifiedDate. Automatically updated whenever the entity record is modified.

### Usage
Extend `BaseEntity` in any entity class:

## Money
An @Embeddable domain value object representing a monetary amount and its 
currency. It enforces basic currency safety for financial operations.
### Features
* JPA Embeddable: Can be embedded directly into any entity without creating a separate database table.
* Currency Validation: Guarantees that addition and subtraction operations only occur between matching currencies.
* Convenience Factory Methods: Easily instantiate instances with Money.of(...) or defaults like Money.INR(...).
### Usage
In an Entity:
```java
@Entity
public class Payment extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Embedded
    private Money amount; // Persists amountUnits and currency columns
} 
```

### Operations
```java
Money price = Money.INR(500);
Money tax = Money.INR(90);

Money total = price.add(tax); // Money(590, "INR")
Money discounted = total.subtract(Money.INR(50)); // Money(540, "INR")

// Throws IllegalArgumentException:
price.add(Money.of(100, "USD"));
```

