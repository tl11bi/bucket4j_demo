# Bucket4j Rate Limiting Demos

This repository contains two Spring Boot applications demonstrating different approaches to implementing rate limiting with Bucket4j.

## Projects Overview

### demo_api - Configuration-Based Rate Limiting
- **Approach**: Uses `bucket4j-spring-boot-starter` with YAML configuration
- **Port**: 8080
- **Rate Limiting**: Header-based (X-User-Id) with 2 requests per minute
- **Cache**: Caffeine with Spring Cache abstraction

### demo_api_2 - Code-Based Rate Limiting  
- **Approach**: Direct `bucket4j-core` implementation in controller
- **Port**: 8081
- **Rate Limiting**: Global limit of 5 requests per minute
- **Features**: Request logging, Swagger UI enabled

## Quick Start

### demo_api (Configuration-Based)
```bash
cd demo_api
mvn spring-boot:run
```
- API: http://localhost:8080/api/ping
- Swagger: http://localhost:8080/swagger-ui/index.html
- Rate limit: 2 requests per minute per X-User-Id header

**Test rate limiting:**
```bash
# These should work (first 2 requests)
curl -H "X-User-Id: test-user" http://localhost:8080/api/ping
curl -H "X-User-Id: test-user" http://localhost:8080/api/ping

# This should return 429 Too Many Requests
curl -H "X-User-Id: test-user" http://localhost:8080/api/ping
```

### demo_api_2 (Code-Based)
```bash
cd demo_api_2
mvn spring-boot:run
```
- API: http://localhost:8081/api/v1/area/rectangle
- Swagger: http://localhost:8081/swagger-ui.html
- Rate limit: 5 requests per minute globally

**Test rate limiting:**
```bash
# Send POST requests to calculate rectangle area
curl -X POST http://localhost:8081/api/v1/area/rectangle \
  -H "Content-Type: application/json" \
  -d '{"length": 5.0, "width": 3.0}'

# After 5 requests, you should get HTTP 429
```

**Example request body:**
```json
{
  "length": 5.0,
  "width": 3.0
}
```

## Key Differences

| Feature | demo_api | demo_api_2 |
|---------|----------|------------|
| **Implementation** | YAML configuration | Direct code implementation |
| **Rate Limit Scope** | Per user (X-User-Id header) | Global |
| **Limit** | 2 requests/minute | 5 requests/minute |
| **Cache** | Caffeine via Spring Cache | In-memory bucket |
| **Endpoints** | `/api/ping`, `/api/data` | `/api/v1/area/rectangle` |
| **Logging** | Header debugging | Headers + request body |

## Architecture Details

### demo_api Architecture
- **bucket4j-spring-boot-starter**: Provides filter-based rate limiting
- **Spring Cache**: Uses named cache "rate-limit-buckets"
- **Caffeine**: JSR-107 compliant caching implementation
- **Configuration**: All rate limiting configured via `application.yml`

### demo_api_2 Architecture  
- **bucket4j-core**: Direct bucket creation and management
- **Controller-level**: Rate limiting implemented in the REST controller
- **Springdoc OpenAPI**: Automatic API documentation generation
- **SLF4J Logging**: Request inspection and debugging

## Dependencies

### demo_api Dependencies
```xml
<dependency>
    <groupId>com.bucket4j</groupId>
    <artifactId>bucket4j-spring-boot-starter</artifactId>
    <version>0.10.1</version>
</dependency>
<!-- + Spring Cache, Caffeine, JSR-107 support -->
```

### demo_api_2 Dependencies
```xml
<dependency>
    <groupId>com.bucket4j</groupId>
    <artifactId>bucket4j-core</artifactId>
    <version>8.1.0</version>
</dependency>
<dependency>
    <groupId>org.springdoc</groupId>
    <artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>
    <version>2.1.0</version>
</dependency>
```

## Testing Rate Limits

### PowerShell Testing (Windows)
```powershell
# demo_api - Header-based rate limiting
for ($i=1; $i -le 5; $i++) {
    try {
        $response = Invoke-WebRequest -Uri "http://localhost:8080/api/ping" -Headers @{"X-User-Id"="test-user"} -Method Get
        Write-Host "Request $i : $($response.StatusCode)"
    } catch {
        Write-Host "Request $i : $($_.Exception.Response.StatusCode)"
    }
}

# demo_api_2 - Global rate limiting  
for ($i=1; $i -le 8; $i++) {
    try {
        $body = '{"length": 5.0, "width": 3.0}'
        $response = Invoke-WebRequest -Uri "http://localhost:8081/api/v1/area/rectangle" -Method Post -Body $body -ContentType "application/json"
        Write-Host "Request $i : $($response.StatusCode)"
    } catch {
        Write-Host "Request $i : $($_.Exception.Response.StatusCode)"
    }
}
```

## Configuration Files

### demo_api/src/main/resources/application.yml
- Bucket4j filter configuration with cache-key expressions
- Spring Cache with Caffeine configuration
- Debug logging for rate limiting

### demo_api_2/src/main/resources/application.yml  
- Springdoc OpenAPI configuration
- Swagger UI enablement
- Debug logging for request inspection

## Use Cases

**Choose demo_api when:**
- You need per-user or per-tenant rate limiting
- You want configuration-driven rate limiting
- You have complex rate limiting requirements
- You need distributed rate limiting (with Redis/Hazelcast)

**Choose demo_api_2 when:**
- You need simple global rate limiting
- You want direct control over bucket behavior
- You're learning Bucket4j basics
- You need custom rate limiting logic

## Troubleshooting

### Common Issues
1. **Port conflicts**: Make sure ports 8080 and 8081 are available
2. **Missing headers**: demo_api requires X-User-Id header
3. **Cache configuration**: demo_api needs proper Caffeine cache setup
4. **Maven build**: Run `mvn clean install` if you encounter dependency issues

### Logs to Check
- Rate limiting decisions (DEBUG level)
- Request headers and bodies
- Cache operations (demo_api)
- HTTP status codes (429 for rate limited requests)

## Next Steps

- **Distributed Rate Limiting**: Configure Redis cache for demo_api
- **Custom Rate Limiting**: Implement time-window based limits
- **Metrics**: Add rate limiting metrics with Micrometer
- **Error Handling**: Custom 429 error responses with retry information