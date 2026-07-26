# Domain Enums Reference
This document provides a summary of all core enumeration types used across the RazorPayM ecosystem to enforce strict domain typing and state management.

## Merchant & User Domain
- [BusinessType](BusinessType.md) — Defines the legal or operational classification of a merchant.
- [MerchantStatus](MerchantStatus.md) — Tracks the merchant onboarding and verification lifecycle.
- [UserRole](UserRole.md) — Defines user access control levels and authorization rights across the platform.
- [EnvironmentType](EnvironmentType.md) — Specifies the API environment when generating merchant credentials or executing requests.
## Order & Payment Core
- [OrderStatus](OrderStatus.md) — Tracks the status of a checkout order session.
- [PaymentStatus](PaymentStatus.md) — Represents the state of an individual transaction attempt.
- [PaymentMethod](PaymentStatus.md) — Specifies the payment instrument used to process a transaction.
## Event Tracking
- [PaymentActor](PaymentActor.md) — Identifies the entity initiating or executing an action.
- [PaymentEvent](PaymentEvent.md) — Defines discrete lifecycle events emitted during payment processing.
## Post-Processing & Integration
- [RefundStatus](RefundStatus.md) — Tracks the processing lifecycle of merchant refund requests.
- [SettlementStatus](SettlementStatus.md) — Tracks merchant payout and fund clearing states to bank accounts.
- [WebhookEventStatus](WebhookEventStatus.md) — Represents the delivery state of outgoing webhook notifications to merchant endpoints.