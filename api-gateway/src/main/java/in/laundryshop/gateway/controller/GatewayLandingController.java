package in.laundryshop.gateway.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.net.URI;

@RestController
public class GatewayLandingController {

    @GetMapping(value = "/", produces = MediaType.TEXT_HTML_VALUE)
    public Mono<String> getLandingPage() {
        String html = """
            <!DOCTYPE html>
            <html lang="en">
            <head>
              <meta charset="UTF-8">
              <meta name="viewport" content="width=device-width, initial-scale=1.0">
              <title>Laundry Shop LMS — Microservices API Gateway</title>
              <link href="https://fonts.googleapis.com/css2?family=Plus+Jakarta+Sans:wght@400;500;600;700;800&family=JetBrains+Mono:wght@400;500&display=swap" rel="stylesheet">
              <style>
                :root {
                  --primary: #0284c7;
                  --primary-dark: #0369a1;
                  --accent: #f59e0b;
                  --bg: #0f172a;
                  --card-bg: rgba(30, 41, 59, 0.7);
                  --card-border: rgba(255, 255, 255, 0.08);
                  --text: #f8fafc;
                  --text-muted: #94a3b8;
                  --success: #10b981;
                }
                * { box-sizing: border-box; margin: 0; padding: 0; }
                body {
                  font-family: 'Plus Jakarta Sans', sans-serif;
                  background-color: var(--bg);
                  color: var(--text);
                  min-height: 100vh;
                  display: flex;
                  flex-direction: column;
                  background-image: 
                    radial-gradient(at 0% 0%, rgba(2, 132, 199, 0.15) 0px, transparent 50%),
                    radial-gradient(at 100% 100%, rgba(245, 158, 11, 0.1) 0px, transparent 50%);
                  background-attachment: fixed;
                }
                .container {
                  max-width: 1100px;
                  margin: 0 auto;
                  padding: 2.5rem 1.5rem;
                  width: 100%;
                }
                header {
                  text-align: center;
                  margin-bottom: 2.5rem;
                }
                .badge {
                  display: inline-flex;
                  align-items: center;
                  gap: 0.5rem;
                  background: rgba(16, 185, 129, 0.15);
                  color: #34d399;
                  border: 1px solid rgba(16, 185, 129, 0.3);
                  padding: 0.35rem 0.85rem;
                  border-radius: 9999px;
                  font-size: 0.825rem;
                  font-weight: 600;
                  margin-bottom: 1rem;
                }
                .badge-dot {
                  width: 8px;
                  height: 8px;
                  background: #10b981;
                  border-radius: 50%;
                  box-shadow: 0 0 8px #10b981;
                }
                h1 {
                  font-size: 2.5rem;
                  font-weight: 800;
                  letter-spacing: -0.03em;
                  margin-bottom: 0.75rem;
                  background: linear-gradient(135deg, #ffffff 30%, #94a3b8 100%);
                  -webkit-background-clip: text;
                  -webkit-text-fill-color: transparent;
                }
                p.lead {
                  color: var(--text-muted);
                  font-size: 1.1rem;
                  max-width: 650px;
                  margin: 0 auto 1.5rem;
                  line-height: 1.6;
                }
                .nav-buttons {
                  display: flex;
                  justify-content: center;
                  gap: 1rem;
                  flex-wrap: wrap;
                }
                .btn {
                  display: inline-flex;
                  align-items: center;
                  gap: 0.5rem;
                  padding: 0.75rem 1.5rem;
                  border-radius: 0.75rem;
                  font-size: 0.95rem;
                  font-weight: 600;
                  text-decoration: none;
                  transition: all 0.2s ease;
                }
                .btn-primary {
                  background: var(--primary);
                  color: #ffffff;
                  box-shadow: 0 4px 14px rgba(2, 132, 199, 0.35);
                }
                .btn-primary:hover {
                  background: var(--primary-dark);
                  transform: translateY(-2px);
                }
                .btn-secondary {
                  background: rgba(255, 255, 255, 0.05);
                  color: var(--text);
                  border: 1px solid var(--card-border);
                }
                .btn-secondary:hover {
                  background: rgba(255, 255, 255, 0.1);
                  transform: translateY(-2px);
                }
                .section-title {
                  font-size: 1.25rem;
                  font-weight: 700;
                  margin-bottom: 1.25rem;
                  display: flex;
                  align-items: center;
                  gap: 0.5rem;
                }
                .grid {
                  display: grid;
                  grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
                  gap: 1.25rem;
                  margin-bottom: 3rem;
                }
                .card {
                  background: var(--card-bg);
                  backdrop-filter: blur(12px);
                  border: 1px solid var(--card-border);
                  border-radius: 1rem;
                  padding: 1.5rem;
                  transition: all 0.25s ease;
                  display: flex;
                  flex-direction: column;
                  justify-content: space-between;
                }
                .card:hover {
                  border-color: rgba(2, 132, 199, 0.4);
                  transform: translateY(-4px);
                  box-shadow: 0 12px 24px -10px rgba(0, 0, 0, 0.5);
                }
                .card-header {
                  display: flex;
                  justify-content: space-between;
                  align-items: flex-start;
                  margin-bottom: 0.75rem;
                }
                .service-name {
                  font-size: 1.15rem;
                  font-weight: 700;
                }
                .port-badge {
                  font-family: 'JetBrains Mono', monospace;
                  font-size: 0.75rem;
                  padding: 0.25rem 0.5rem;
                  background: rgba(2, 132, 199, 0.2);
                  color: #38bdf8;
                  border-radius: 0.375rem;
                  border: 1px solid rgba(56, 189, 248, 0.2);
                }
                .service-desc {
                  color: var(--text-muted);
                  font-size: 0.875rem;
                  line-height: 1.5;
                  margin-bottom: 1.25rem;
                }
                .card-actions {
                  display: flex;
                  gap: 0.5rem;
                }
                .btn-sm {
                  padding: 0.5rem 0.875rem;
                  font-size: 0.825rem;
                  border-radius: 0.5rem;
                }
                .code-block {
                  background: rgba(15, 23, 42, 0.8);
                  border: 1px solid var(--card-border);
                  border-radius: 0.5rem;
                  padding: 0.6rem 0.85rem;
                  font-family: 'JetBrains Mono', monospace;
                  font-size: 0.8rem;
                  color: #cbd5e1;
                  margin-bottom: 1rem;
                  word-break: break-all;
                }
                footer {
                  text-align: center;
                  padding: 2rem 0;
                  color: var(--text-muted);
                  font-size: 0.85rem;
                  border-top: 1px solid var(--card-border);
                  margin-top: auto;
                }
              </style>
            </head>
            <body>
              <div class="container">
                <header>
                  <div class="badge">
                    <span class="badge-dot"></span>
                    <span>API Gateway Online — Port 8080</span>
                  </div>
                  <h1>Laundry Shop Microservices Hub</h1>
                  <p class="lead">Central entrypoint for the operational platform. Routes all frontend, admin, and customer portal requests with unified CORS and rate limiting.</p>
                  <div class="nav-buttons">
                    <a href="http://localhost:5173" class="btn btn-primary" target="_blank">
                      🖥️ Open Admin Frontend (Port 5173)
                    </a>
                    <a href="http://localhost:8083/swagger-ui/index.html" class="btn btn-secondary" target="_blank">
                      📘 Catalog Service Swagger (Port 8083)
                    </a>
                  </div>
                </header>

                <div class="section-title">
                  <span>⚡ Available Microservices & Swagger Documentation</span>
                </div>

                <div class="grid">
                  <!-- Catalog Service -->
                  <div class="card">
                    <div>
                      <div class="card-header">
                        <div class="service-name">👕 Catalog Service</div>
                        <span class="port-badge">:8083</span>
                      </div>
                      <p class="service-desc">Manages 67 garments, categories, piece units, turnaround times & pricing seeded from www.laundryshop.in.</p>
                      <div class="code-block">GET /api/v1/catalog</div>
                    </div>
                    <div class="card-actions">
                      <a href="http://localhost:8083/swagger-ui/index.html" class="btn btn-primary btn-sm" target="_blank">Open Swagger UI</a>
                      <a href="http://localhost:8083/v3/api-docs" class="btn btn-secondary btn-sm" target="_blank">OpenAPI JSON</a>
                    </div>
                  </div>

                  <!-- Order Service -->
                  <div class="card">
                    <div>
                      <div class="card-header">
                        <div class="service-name">📦 Order Service</div>
                        <span class="port-badge">:8084</span>
                      </div>
                      <p class="service-desc">Single source of truth for POS orders, customer orders, and the 12-state order lifecycle machine.</p>
                      <div class="code-block">POST /api/v1/orders/walk-in</div>
                    </div>
                    <div class="card-actions">
                      <a href="http://localhost:8084/swagger-ui/index.html" class="btn btn-primary btn-sm" target="_blank">Open Swagger UI</a>
                      <a href="http://localhost:8084/v3/api-docs" class="btn btn-secondary btn-sm" target="_blank">OpenAPI JSON</a>
                    </div>
                  </div>

                  <!-- Auth Service -->
                  <div class="card">
                    <div>
                      <div class="card-header">
                        <div class="service-name">🔐 Auth Service</div>
                        <span class="port-badge">:8081</span>
                      </div>
                      <p class="service-desc">Issues JWT tokens and manages role-based permissions (Super Admin, Store Staff, Delivery Agent).</p>
                      <div class="code-block">POST /api/v1/auth/login</div>
                    </div>
                    <div class="card-actions">
                      <a href="http://localhost:8081/swagger-ui/index.html" class="btn btn-primary btn-sm" target="_blank">Open Swagger UI</a>
                      <a href="http://localhost:8081/v3/api-docs" class="btn btn-secondary btn-sm" target="_blank">OpenAPI JSON</a>
                    </div>
                  </div>

                  <!-- Customer Service -->
                  <div class="card">
                    <div>
                      <div class="card-header">
                        <div class="service-name">👥 Customer Service</div>
                        <span class="port-badge">:8082</span>
                      </div>
                      <p class="service-desc">Walk-in and registered customer profiles, phone lookup, multiple delivery addresses & CRM history.</p>
                      <div class="code-block">GET /api/v1/customers/search</div>
                    </div>
                    <div class="card-actions">
                      <a href="http://localhost:8082/swagger-ui/index.html" class="btn btn-primary btn-sm" target="_blank">Open Swagger UI</a>
                      <a href="http://localhost:8082/v3/api-docs" class="btn btn-secondary btn-sm" target="_blank">OpenAPI JSON</a>
                    </div>
                  </div>

                  <!-- Delivery Service -->
                  <div class="card">
                    <div>
                      <div class="card-header">
                        <div class="service-name">🚚 Delivery Service</div>
                        <span class="port-badge">:8085</span>
                      </div>
                      <p class="service-desc">Field agent dispatch, task coordination, pickup/drop routing & delivery person portal.</p>
                      <div class="code-block">GET /api/v1/delivery-tasks/agent/{id}</div>
                    </div>
                    <div class="card-actions">
                      <a href="http://localhost:8085/swagger-ui/index.html" class="btn btn-primary btn-sm" target="_blank">Open Swagger UI</a>
                      <a href="http://localhost:8085/v3/api-docs" class="btn btn-secondary btn-sm" target="_blank">OpenAPI JSON</a>
                    </div>
                  </div>

                  <!-- Payment Service -->
                  <div class="card">
                    <div>
                      <div class="card-header">
                        <div class="service-name">💳 Payment Service</div>
                        <span class="port-badge">:8086</span>
                      </div>
                      <p class="service-desc">Payment links, Razorpay/Cashfree webhook verification, idempotency ledger & audit settlements.</p>
                      <div class="code-block">POST /api/v1/payments/generate-link</div>
                    </div>
                    <div class="card-actions">
                      <a href="http://localhost:8086/swagger-ui/index.html" class="btn btn-primary btn-sm" target="_blank">Open Swagger UI</a>
                      <a href="http://localhost:8086/v3/api-docs" class="btn btn-secondary btn-sm" target="_blank">OpenAPI JSON</a>
                    </div>
                  </div>
                </div>
              </div>

              <footer>
                <p>Laundry Shop Management Platform — LMS-OS Microservices Architecture</p>
              </footer>
            </body>
            </html>
            """;
        return Mono.just(html);
    }

    @GetMapping("/swagger-ui.html")
    public Mono<ResponseEntity<Void>> redirectToSwagger() {
        return Mono.just(ResponseEntity.status(HttpStatus.FOUND)
                .location(URI.create("http://localhost:8083/swagger-ui/index.html"))
                .build());
    }

    @GetMapping("/swagger")
    public Mono<ResponseEntity<Void>> redirectToSwaggerRoot() {
        return Mono.just(ResponseEntity.status(HttpStatus.FOUND)
                .location(URI.create("http://localhost:8083/swagger-ui/index.html"))
                .build());
    }
}
