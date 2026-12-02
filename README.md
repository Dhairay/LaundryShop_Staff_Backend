# LaundryShop_Staff_Backend

Spring Boot multi-module microservices backend for the **Laundry Management & Admin Platform (LMS-OS)**.

## Modules & Service Ports

| Module | Port | Responsibility |
| :--- | :--- | :--- |
| `api-gateway` | `8080` | Spring Cloud Gateway routing & CORS configuration |
| `auth-service` | `8081` | Authentication, JWT, users (Super Admin / Admin / Staff), and branches |
| `customer-service` | `8082` | Customer CRM directory & address management |
| `catalog-service` | `8083` | Laundry services/pricing catalog, inventory master items, branch stock & warehouse transfers |
| `order-service` | `8084` | Walk-in & online orders, status history, and promo/super coupons |
| `delivery-service` | `8085` | Delivery agents roster and pickup/drop task dispatch |
| `payment-service` | `8086` | Payments ledger and branch expenses / P&L analytics |
| `notification-service` | `8087` | Customer notification templates and logs |
| `common-library` | — | Shared DTOs, exceptions, security utilities, and enums |

## Database Schema

- Full PostgreSQL DDL for all 27 tables, constraints, indexes, and foreign keys is available in [`schema.sql`](./schema.sql).
- Visual Entity-Relationship Diagram (Mermaid ERD + constraint summary) is available in [`database_erd.md`](./database_erd.md).

