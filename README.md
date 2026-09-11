# SQL Visualizer Core API

A comprehensive Spring Boot REST API for SQL query analysis, visualization, and AI-powered assistance. This project provides real-time SQL parsing with Calcite, embedding-based similarity search, and AI integration for query optimization and documentation.

## 📋 Table of Contents

- [Overview](#overview)
- [Technology Stack](#technology-stack)
- [Project Structure](#project-structure)
- [Quick Start](#quick-start)
- [API Endpoints](#api-endpoints)
- [Configuration](#configuration)
- [Database Schema](#database-schema)
- [Development](#development)
- [Troubleshooting](#troubleshooting)
- [Future Enhancements](#future-enhancements)

## 🎯 Overview

**SQL Visualizer Core API** is a full-featured backend service designed to:

- **Analyze SQL Queries**: Parse and visualize SQL query structure using Apache Calcite
- **Track Query History**: Store and retrieve user query history with full-text search
- **AI Integration**: Leverage multiple LLM providers (OpenAI, Ollama, Vertex AI Gemini) for:
  - Query optimization suggestions
  - SQL documentation and explanations
  - Query complexity analysis
- **Embedding-Based Search**: Convert queries to embeddings for similarity-based retrieval
- **Text-to-Speech**: Generate audio descriptions of queries
- **User Management**: Complete user authentication, profiles, and preferences

### Key Features

✅ **18 Production-Ready REST Endpoints**
✅ **Multiple AI Provider Support** (OpenAI, Ollama, Vertex AI)
✅ **Real-time Query Analysis** with Calcite
✅ **Embedding Search** using byte array storage
✅ **User Authentication & Management**
✅ **Comprehensive Error Handling**
✅ **Pagination & Search** on all list endpoints
✅ **Java 25 Virtual Thread Ready**

## 🛠 Technology Stack

### Core Framework
- **Spring Boot 3.2.5** - Enterprise application framework
- **Spring Framework 6.1.6** - Dependency injection & core abstractions
- **Java 25 LTS** - Latest long-term support version

### Data & Persistence
- **Spring Data JPA 6.1.6** - Object-relational mapping
- **Hibernate 6.4.4** - JPA implementation
- **PostgreSQL 42.6.2** - Primary database
- **HikariCP 5.0.1** - Connection pooling

### AI & Language Models
- **Spring AI 1.0.0** - LLM integration framework
- **OpenAI Integration** - GPT models support
- **Ollama Support** - Local LLM models
- **Vertex AI Gemini** - Google's AI platform

### SQL Processing
- **Apache Calcite 1.36.0** - SQL parser & optimizer
- **PostgreSQL JDBC** - Database connectivity

### Additional Libraries
- **Lombok 1.18.30** - Boilerplate reduction
- **Jackson 2.17** - JSON serialization
- **Project Reactor** - Reactive streams (Flux)
- **SLF4J & Logback** - Logging framework

## 📁 Project Structure

```
sqlvisualizer-core-api/
├── src/main/java/com/app/sqlvisualizer_core_api/
│   ├── domain/
│   │   ├── user/                      # User management domain
│   │   │   ├── controller/            # REST endpoints
│   │   │   ├── service/               # Business logic
│   │   │   ├── entity/                # JPA entities
│   │   │   ├── repository/            # Data access
│   │   │   └── dto/                   # Request/Response DTOs
│   │   ├── analysis/                  # SQL analysis domain
│   │   │   ├── controller/
│   │   │   ├── service/
│   │   │   ├── entity/
│   │   │   ├── repository/
│   │   │   └── dto/
│   │   ├── history/                   # Query history domain
│   │   │   ├── controller/
│   │   │   ├── service/
│   │   │   ├── entity/
│   │   │   ├── repository/
│   │   │   └── dto/
│   │   └── ai/                        # AI/LLM domain
│   │       ├── controller/
│   │       ├── service/
│   │       ├── dto/
│   │       └── config/
│   ├── config/                        # Global configuration
│   │   ├── AiConfig.java             # AI provider configuration
│   │   └── ...
│   ├── security/                      # Authentication & authorization
│   └── SqlvisualizerCoreApiApplication.java
├── src/main/resources/
│   ├── application.properties         # Configuration
│   ├── application-dev.properties     # Development config
│   └── db/migration/                  # Flyway/Liquibase migrations
├── pom.xml                            # Maven dependencies
├── mvnw / mvnw.cmd                    # Maven wrapper
└── README.md                          # This file
```

## 🚀 Quick Start

### Prerequisites

- **Java 25 LTS** or higher
- **Maven 3.9+** (included via `mvnw`)
- **PostgreSQL 14+** running on `localhost:5432`
- **OpenAI API Key** (for AI features)

### Installation

1. **Clone the repository**
   ```bash
   git clone https://github.com/oscar20041998/sql-visualizer-core-api.git
   cd sqlvisualizer-core-api
   ```

2. **Set environment variables**
   ```bash
   # Linux/Mac
  export JAVA_HOME=/path/to/java-25
   export OPENAI_API_KEY=your_openai_key_here
   
   # Windows (PowerShell)
  $env:JAVA_HOME = 'C:\Program Files\Java\jdk-25'
   $env:OPENAI_API_KEY = 'your_openai_key_here'
   ```

3. **Configure database**
   
   Create PostgreSQL database and user:
   ```sql
   CREATE DATABASE sqlvisualizer;
   CREATE USER sqlvisualizer_user WITH PASSWORD 'secure_password';
   GRANT ALL PRIVILEGES ON DATABASE sqlvisualizer TO sqlvisualizer_user;
   ```

4. **Update application.properties**
   
   Edit `src/main/resources/application.properties`:
   ```properties
   spring.datasource.url=jdbc:postgresql://localhost:5432/sqlvisualizer
   spring.datasource.username=sqlvisualizer_user
   spring.datasource.password=secure_password
   spring.ai.openai.api-key=${OPENAI_API_KEY}
   ```

5. **Build and run**
   ```bash
   # Build
   ./mvnw clean install -DskipTests
   
   # Run
   ./mvnw spring-boot:run
   
   # Or run the JAR directly
   java -jar target/sqlvisualizer-core-api-0.0.1-SNAPSHOT.jar
   ```

6. **Verify the server**
   ```bash
   curl http://localhost:8080/api/health
   ```

## 📡 API Endpoints

### Authentication & User Management (5 endpoints)

#### 1. User Registration
```bash
POST /api/users/register
Content-Type: application/json

{
  "username": "john_doe",
  "email": "john@example.com",
  "password": "SecurePass123!"
}

Response: 201 Created
{
  "id": "550e8400-e29b-41d4-a716-446655440000",
  "username": "john_doe",
  "email": "john@example.com",
  "createdAt": "2026-09-01T12:10:27.000Z"
}
```

#### 2. User Login
```bash
POST /api/users/login
Content-Type: application/json

{
  "username": "john_doe",
  "password": "SecurePass123!"
}

Response: 200 OK
{
  "token": "eyJhbGc...",
  "expiresIn": 3600,
  "userId": "550e8400-e29b-41d4-a716-446655440000"
}
```

#### 3. Get User Profile
```bash
GET /api/users/profile
Authorization: Bearer {token}

Response: 200 OK
{
  "id": "550e8400-e29b-41d4-a716-446655440000",
  "username": "john_doe",
  "email": "john@example.com",
  "displayName": "John Doe",
  "avatarUrl": "https://...",
  "createdAt": "2026-09-01T12:10:27.000Z"
}
```

#### 4. Update User Profile
```bash
PATCH /api/users/profile
Authorization: Bearer {token}
Content-Type: application/json

{
  "displayName": "John D",
  "avatarUrl": "https://avatars.example.com/john.jpg"
}

Response: 200 OK
```

#### 5. Update User Settings
```bash
PATCH /api/users/settings
Authorization: Bearer {token}
Content-Type: application/json

{
  "locale": "en-US",
  "theme": "dark",
  "aiConfigJson": {
    "provider": "openai",
    "modelId": "gpt-4",
    "temperature": 0.7
  }
}

Response: 200 OK
```

### SQL Analysis (4 endpoints)

#### 6. Analyze SQL Query
```bash
POST /api/analysis/analyze
Authorization: Bearer {token}
Content-Type: application/json

{
  "sql": "SELECT u.id, u.name, COUNT(o.id) FROM users u LEFT JOIN orders o ON u.id = o.user_id GROUP BY u.id",
  "dialect": "POSTGRESQL"
}

Response: 200 OK
{
  "queryId": "550e8400-e29b-41d4-a716-446655440000",
  "complexity": "MEDIUM",
  "tableCount": 2,
  "joinCount": 1,
  "estimatedExecutionTime": 150,
  "suggestions": [
    "Add index on orders.user_id",
    "Consider materialized view for aggregation"
  ]
}
```

#### 7. Validate SQL Query
```bash
POST /api/analysis/validate
Authorization: Bearer {token}
Content-Type: application/json

{
  "sql": "SELECT * FROM users WHERE id = 1",
  "dialect": "POSTGRESQL"
}

Response: 200 OK
{
  "isValid": true,
  "errors": []
}
```

#### 8. Get Query Suggestions
```bash
GET /api/analysis/suggestions?complexity=HIGH
Authorization: Bearer {token}

Response: 200 OK
[
  {
    "id": "suggestion-1",
    "title": "Use EXPLAIN PLAN",
    "description": "Analyze query execution plan",
    "priority": "HIGH"
  }
]
```

#### 9. Parse SQL to AST
```bash
POST /api/analysis/parse
Authorization: Bearer {token}
Content-Type: application/json

{
  "sql": "SELECT * FROM users",
  "dialect": "POSTGRESQL"
}

Response: 200 OK
{
  "parseSuccess": true,
  "ast": {
    "type": "SELECT",
    "tables": ["users"],
    "columns": ["*"]
  }
}
```

### Query History (5 endpoints)

#### 10. Save Query to History
```bash
POST /api/history
Authorization: Bearer {token}
Content-Type: application/json

{
  "sql": "SELECT * FROM users",
  "dialect": "POSTGRESQL",
  "tableCount": 1,
  "joinCount": 0,
  "complexityLevel": "LOW"
}

Response: 201 Created
{
  "id": "550e8400-e29b-41d4-a716-446655440000",
  "sql": "SELECT * FROM users",
  "dialect": "POSTGRESQL",
  "createdAt": "2026-09-01T12:10:27.000Z"
}
```

#### 11. Search Query History
```bash
GET /api/history/search?query=SELECT&page=1&size=10
Authorization: Bearer {token}

Response: 200 OK
{
  "items": [
    {
      "id": "550e8400-e29b-41d4-a716-446655440000",
      "sql": "SELECT * FROM users WHERE id = 1",
      "complexity": "LOW",
      "createdAt": "2026-09-01T12:10:27.000Z"
    }
  ],
  "page": 1,
  "size": 10,
  "totalItems": 45,
  "totalPages": 5
}
```

#### 12. Get Query Details
```bash
GET /api/history/{id}
Authorization: Bearer {token}

Response: 200 OK
{
  "id": "550e8400-e29b-41d4-a716-446655440000",
  "sql": "SELECT * FROM users",
  "dialect": "POSTGRESQL",
  "tableCount": 1,
  "joinCount": 0,
  "complexityLevel": "LOW",
  "createdAt": "2026-09-01T12:10:27.000Z"
}
```

#### 13. Update Query Embedding
```bash
PATCH /api/history/{id}/embedding
Authorization: Bearer {token}
Content-Type: application/json

{
  "embedding": [0.1, 0.2, 0.3, ...],
  "embeddingModel": "openai-embed-v3"
}

Response: 200 OK
```

#### 14. Delete Query History
```bash
DELETE /api/history/{id}
Authorization: Bearer {token}

Response: 204 No Content
```

### AI/LLM Services (4 endpoints)

#### 15. Generate AI Response
```bash
POST /api/ai/generate
Authorization: Bearer {token}
Content-Type: application/json

{
  "provider": "openai",
  "modelId": "gpt-4",
  "messages": [
    {
      "role": "system",
      "content": "You are a SQL expert"
    },
    {
      "role": "user",
      "content": "Optimize this query: SELECT * FROM users"
    }
  ],
  "temperature": 0.7,
  "maxTokens": 500
}

Response: 200 OK
{
  "content": "Here's an optimized version of your query..."
}
```

#### 16. Stream AI Response
```bash
POST /api/ai/generate/stream
Authorization: Bearer {token}
Content-Type: application/json

{
  "provider": "openai",
  "modelId": "gpt-4",
  "messages": [...],
  "temperature": 0.7
}

Response: 200 OK (Server-Sent Events)
data: "Here's"
data: " an"
data: " optimized"
...
```

#### 17. Generate Text Embedding
```bash
POST /api/ai/embed
Authorization: Bearer {token}
Content-Type: application/json

{
  "text": "SELECT * FROM users WHERE id = 1",
  "provider": "openai",
  "modelId": "text-embedding-3-small"
}

Response: 200 OK
{
  "embedding": [0.123, 0.456, 0.789, ...]
}
```

#### 18. Get Documentation Context
```bash
POST /api/ai/docs-context
Authorization: Bearer {token}
Content-Type: application/json

{
  "question": "How do I optimize N+1 queries?"
}

Response: 200 OK
{
  "context": "N+1 queries occur when you fetch a parent and then in a loop fetch children...",
  "sources": ["PostgreSQL Docs", "Best Practices"]
}
```

## ⚙️ Configuration

### application.properties

```properties
# Server Configuration
server.port=8080
server.servlet.context-path=/

# Database Configuration
spring.datasource.url=jdbc:postgresql://localhost:5432/sqlvisualizer
spring.datasource.username=sqlvisualizer_user
spring.datasource.password=${DB_PASSWORD:password}
spring.datasource.hikari.maximum-pool-size=20
spring.datasource.hikari.minimum-idle=5

# JPA/Hibernate Configuration
spring.jpa.hibernate.ddl-auto=validate
spring.jpa.show-sql=false
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.PostgreSQLDialect
spring.jpa.properties.hibernate.format_sql=true

# Spring AI Configuration
spring.ai.openai.api-key=${OPENAI_API_KEY:sk-...}
spring.ai.openai.chat.options.model=gpt-4

# Logging
logging.level.root=INFO
logging.level.com.app.sqlvisualizer_core_api=DEBUG
logging.level.org.springframework.web=INFO

# Calcite Configuration
calcite.default.schema=postgresql
calcite.default.charset=UTF-8
```

### application-dev.properties

```properties
# Development overrides
spring.jpa.hibernate.ddl-auto=create-drop
spring.jpa.show-sql=true
logging.level.root=DEBUG
server.error.include-message=always
server.error.include-stacktrace=always
```

## 🗄️ Database Schema

### Core Tables

#### users
```sql
CREATE TABLE users (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  username VARCHAR(50) UNIQUE NOT NULL,
  email VARCHAR(100) UNIQUE NOT NULL,
  password_hash VARCHAR(255) NOT NULL,
  display_name VARCHAR(100),
  avatar_url TEXT,
  created_at TIMESTAMP(6) WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP(6) WITH TIME ZONE
);
```

#### query_history
```sql
CREATE TABLE query_history (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  user_id UUID NOT NULL REFERENCES users(id),
  sql_content TEXT NOT NULL,
  dialect VARCHAR(20),
  table_count INTEGER,
  join_count INTEGER,
  complexity_level VARCHAR(20),
  embedding BYTEA,
  embedding_model VARCHAR(100),
  created_at TIMESTAMP(6) WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE INDEX idx_query_history_user_id ON query_history(user_id);
CREATE INDEX idx_query_history_created_at ON query_history(created_at DESC);
```

#### dashboard_settings
```sql
CREATE TABLE dashboard_settings (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  user_id UUID UNIQUE NOT NULL REFERENCES users(id),
  locale VARCHAR(10) DEFAULT 'en-US',
  theme VARCHAR(20) DEFAULT 'light',
  ai_config_json JSONB,
  created_at TIMESTAMP(6) WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP(6) WITH TIME ZONE,
  FOREIGN KEY (user_id) REFERENCES users(id)
);
```

## 👨‍💻 Development

### Build Commands

```bash
# Clean build
./mvnw clean install

# Build without tests
./mvnw clean install -DskipTests

# Compile only
./mvnw compile

# Run tests
./mvnw test

# Run with live reload
./mvnw spring-boot:run
```

### Code Style & Conventions

- **Package Structure**: Organized by domain (feature), not layer
- **Naming**: Follow Java conventions (camelCase for methods/variables, PascalCase for classes)
- **Annotations**: Use Lombok `@Data`, `@Builder`, `@RequiredArgsConstructor`
- **DTOs**: Suffix with `DTO`, `Request`, `Response`
- **Entities**: Use JPA annotations, implement `Serializable`
- **Services**: Suffix with `Service`, contain business logic
- **Repositories**: Extend `JpaRepository`, add custom queries

### Key Development Files

- **AiService.java** - LLM integration with multiple providers
- **QueryHistoryService.java** - Query history management & embeddings
- **UserController.java** - User endpoints (registration, profile, settings)
- **QueryHistoryController.java** - Query history endpoints
- **AiAssistantController.java** - AI/LLM endpoints
- **AiConfig.java** - Spring AI configuration with @Primary bean selection

### Adding New Features

1. **Create domain folder** under `src/main/java/com/app/sqlvisualizer_core_api/domain/{feature}`
2. **Create sub-packages**: `controller`, `service`, `entity`, `repository`, `dto`
3. **Implement entity** with JPA annotations
4. **Extend JpaRepository** for data access
5. **Create service** with business logic
6. **Create controller** with REST endpoints
7. **Create DTOs** for request/response models

## 🐛 Troubleshooting

### Build Issues

#### Error: "release version 25 not supported"
```
Solution: Ensure Java 25 is configured
- Check: java -version
- Update JAVA_HOME to Java 25 path
```

#### Error: "type 'vector' does not exist"
```
Solution: pgvector extension not required - embeddings use BYTEA
- Database will auto-create schema with correct column types
- No additional PostgreSQL extensions needed
```

#### Error: "Multiple ChatModel beans found"
```
Solution: AiConfig.java marks OpenAI as @Primary
- Ensure AiConfig is in classpath
- Check Spring AI autoconfiguration
```

### Runtime Issues

#### Connection refused to PostgreSQL
```bash
# Check PostgreSQL is running
psql -U sqlvisualizer_user -d sqlvisualizer

# Verify connection string
# spring.datasource.url=jdbc:postgresql://localhost:5432/sqlvisualizer
```

#### OpenAI API key not recognized
```bash
# Set environment variable
export OPENAI_API_KEY=sk-your-key-here

# Or add to application.properties
spring.ai.openai.api-key=sk-your-key-here
```

#### Embedding conversion errors
```
Solution: Embeddings are converted Double → byte[]
- convertDoublesToBytes() converts List<Double> to byte[]
- convertBytesToDoubles() converts byte[] back to List<Double>
- All operations use consistent byte array format
```

## 📚 Related Documentation

### Getting Started
- **[API Endpoints & Flow](./docs/spring-backend-calcite/API_ENDPOINTS_AND_FLOW.md)** - Complete API specification and workflows
- **[Database Schema](./docs/spring-backend-calcite/DATABASE_SCHEMA.md)** - Detailed database structure and relationships

### Implementation Details
- **[Calcite Analyzer Design](./docs/spring-backend-calcite/CALCITE_ANALYZER_DESIGN.md)** - SQL parsing and analysis architecture
- **[Complexity Scoring Algorithm](./docs/spring-backend-calcite/COMPLEXITY_SCORING_ALGORITHM.md)** - Query complexity calculation logic

### API Domain Documentation
- **[User API](./docs/spring-backend-calcite/prompts/user-api.md)** - User management endpoints
- **[Authentication API](./docs/spring-backend-calcite/prompts/auth-api.md)** - Authentication and authorization
- **[Analysis API](./docs/spring-backend-calcite/prompts/analysis-api.md)** - SQL analysis endpoints
- **[History API](./docs/spring-backend-calcite/prompts/history-api.md)** - Query history management
- **[AI API](./docs/spring-backend-calcite/prompts/ai-api.md)** - LLM integration endpoints

### Recent Changes
- **[Build Fixes Summary](./BUILD_FIXES_SUMMARY.md)** - historical Java runtime fix, pgvector → BYTEA, ChatModel bean resolution
- **[Embedding Type Fix](./EMBEDDING_FIX_SUMMARY.md)** - Embedding byte array conversion and type consistency

### Knowledge Base
- **[SQL Optimization Knowhow (EN)](./docs/knowledge/MULTI_DIALECT_SQL_OPTIMIZATION_KNOWHOW_EN.md)** - SQL optimization best practices
- **[SQL Optimization Knowhow (VN)](./docs/knowledge/MUTI_DIALECT_SQL_OPTIMIZATION_KNOWHOW_VN.md)** - SQL optimization (Vietnamese)

## 🔮 Future Enhancements

- [ ] Add WebSocket support for real-time query collaboration
- [ ] Implement query caching layer with Redis
- [ ] Add GraphQL endpoint alongside REST API
- [ ] Support additional SQL dialects (MySQL, Oracle, T-SQL)
- [ ] Query performance benchmarking features
- [ ] Advanced analytics dashboard
- [ ] Query version control and diff analysis
- [ ] Team collaboration and sharing features
- [ ] Custom prompt templates for AI
- [ ] Webhook integrations for CI/CD

## 📄 License

This project is proprietary software. All rights reserved.

## 👥 Contributors

- **Oscar** - Project Lead & Development
- **AI Assistant** - API Generation & Fixes

## 📞 Support

For issues, questions, or suggestions:
1. Check existing [GitHub Issues](https://github.com/oscar20041998/sql-visualizer-core-api/issues)
2. Review [documentation files](./docs/)
3. Check [troubleshooting section](#-troubleshooting)

## 📝 Version History

**v0.0.1-SNAPSHOT** (Current)
- Initial release with 18 API endpoints
- OpenAI, Ollama, and Vertex AI Gemini support
- SQL analysis with Apache Calcite
- Query history with embedding search
- User authentication and profile management

---

**Last Updated**: September 1, 2026
**Java Version**: 25 LTS
**Spring Boot Version**: 3.2.5
