# RazorpayCLONE
## Overview

RazorpayCLONE is a full-stack payment gateway application inspired by the 
architecture and workflow of modern payment platforms like Razorpay.
The goal of this project is to simulate a real-world online payment 
ecosystem while building production-style backend systems and scalable 
software architecture.
Unlike a simple CRUD application, RazorpayClone aims to replicate how a 
payment gateway processes transactions between merchants, customers, and 
banks. To keep the project self-contained, it will initially use mock banking 
services that simulate bank behavior instead of integrating with real financial 
institutions. These mock banks are planned for a later phase of development.
The project is currently being developed as a monolithic Spring Boot application 
to establish the core business logic and payment workflows. Once the platform is 
stable, it will be gradually migrated into a microservices' architecture.

## Planned Features

### Merchant Dashboard
A web dashboard where merchants can:

* Manage their account
* Create and manage payment orders
* View payment history
* Monitor transaction status
* Manage API credentials
* Access analytics and reports

## Client SDK
A client-side SDK that allows applications to integrate the payment gateway with 
minimal configuration. The SDK will handle payment initialization, order creation, 
and secure communication with the backend.

### Supported Payment Methods
The platform is designed to support multiple payment methods, including:
* Credit Cards
* Debit Cards
* UPI
* Digital Wallets
* Net Banking

## Technology Stack
* Java
* Spring-Boot
* Spring Security
* JWT Authentication
* PostgreSQL
* Maven
## Frontend 
* (To be added as development progresses)
## Current Project Status
> **Project Status:** This project is under active development. Features and documentation will evolve as development progresses.
Development Progress: Approximately 15% Complete
### Implemented
* Project setup
* Core backend foundation
## Project Vision
The objective of RazorpayClone is not merely to copy an existing payment gateway 
but to understand and implement the engineering principles behind modern financial
systems, including secure authentication, payment orchestration, scalable architecture, 
event-driven communication, and distributed services.

This project serves as a learning platform for building production-style
backend systems while following software engineering best practices and preparing
for a future transition from a monolithic architecture to a cloud-native microservices 
ecosystem.

### Check [Docs](docs/introduction.md) for more info