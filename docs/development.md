# Development Guide

## Getting Started

### Prerequisites

- Java 21+
- Maven 3.9+
- Node.js 18+ (for frontend)
- Git
- IDE (IntelliJ IDEA recommended)

### Clone and Build

```bash
git clone https://github.com/ossy/ossy.git
cd ossy
mvn clean install
```

### Running Locally

#### Backend

```bash
cd ossy-app
mvn spring-boot:run
```

The application will start on http://localhost:8080

#### Frontend

```bash
cd ossy-web
npm install
npm run dev
```

The frontend will start on http://localhost:3000

### Using H2 Console

Access H2 console at http://localhost:8080/h2-console

- JDBC URL: `jdbc:h2:file:./data/ossy`
- Username: `sa`
- Password: (empty)

## Project Structure

```
ossy/
├── ossy-core/          # Domain models, repositories, services
├── ossy-storage/       # Storage abstraction (filesystem, S3)
├── ossy-maven/         # Maven repository implementation
├── ossy-npm/           # NPM registry implementation
├── ossy-security/      # Authentication and authorization
├── ossy-api/           # REST API controllers
├── ossy-app/           # Main Spring Boot application
└── ossy-web/           # React frontend
```

## Development Workflow

### Creating a New Feature

1. Create a feature branch
```bash
git checkout -b feature/my-feature
```

2. Make changes and test
```bash
mvn test
```

3. Commit and push
```bash
git add .
git commit -m "feat: add my feature"
git push origin feature/my-feature
```

4. Create Pull Request

### Running Tests

```bash
# All tests
mvn test

# Specific module
cd ossy-core
mvn test

# Integration tests
mvn verify

# With coverage
mvn test jacoco:report
```

### Code Style

Format code with Maven:
```bash
mvn spotless:apply
```

### Debugging

#### IntelliJ IDEA

1. Open project
2. Set breakpoints
3. Run > Debug 'OssyApplication'

#### VS Code

Create `.vscode/launch.json`:
```json
{
  "version": "0.2.0",
  "configurations": [
    {
      "type": "java",
      "name": "Debug Ossy",
      "request": "launch",
      "mainClass": "io.ossy.OssyApplication",
      "projectName": "ossy-app"
    }
  ]
}
```

## Module Development

### Adding a New Repository Type

1. Add enum value in `RepositoryType.java`
2. Create service in new module (e.g., `ossy-docker`)
3. Create controller for HTTP endpoints
4. Register in main application
5. Add tests

### Adding Storage Backend

1. Implement `StorageService` interface
2. Add configuration properties
3. Use `@ConditionalOnProperty` for activation
4. Add integration tests

## Database

### Schema Changes

Using Hibernate auto-DDL in development:
```yaml
spring:
  jpa:
    hibernate:
      ddl-auto: update
```

For production, use migrations (Flyway):
```sql
-- V1__initial_schema.sql
CREATE TABLE repositories (
  id BIGSERIAL PRIMARY KEY,
  name VARCHAR(255) NOT NULL UNIQUE,
  ...
);
```

### Querying Data

```java
// Using Spring Data JPA
List<Repository> repos = repositoryRepository.findByType(RepositoryType.MAVEN_PROXY);

// Custom query
@Query("SELECT r FROM Repository r WHERE r.enabled = true")
List<Repository> findEnabledRepositories();
```

## API Development

### Adding New Endpoint

1. Create DTO
```java
@Data
public class MyDto {
    private String field;
}
```

2. Create controller method
```java
@GetMapping("/my-endpoint")
public Mono<ResponseEntity<MyDto>> getMyData() {
    return Mono.just(ResponseEntity.ok(new MyDto()));
}
```

3. Add tests
```java
@Test
void shouldReturnMyData() {
    webTestClient.get()
        .uri("/api/my-endpoint")
        .exchange()
        .expectStatus().isOk();
}
```

## Frontend Development

### Adding New Page

1. Create component in `src/pages/`
```jsx
function MyPage() {
  return <div>My Page</div>;
}
export default MyPage;
```

2. Add route in `App.jsx`
```jsx
<Route path="/my-page" element={<MyPage />} />
```

3. Add navigation link
```jsx
<Link to="/my-page">My Page</Link>
```

### API Integration

```javascript
// Add service method
export const myService = {
  getData: () => api.get('/my-endpoint')
};

// Use in component
const [data, setData] = useState([]);

useEffect(() => {
  myService.getData()
    .then(response => setData(response.data));
}, []);
```

## Testing

### Unit Tests

```java
@Test
void shouldCreateRepository() {
    Repository repo = Repository.builder()
        .name("test")
        .type(RepositoryType.MAVEN_HOSTED)
        .build();
    
    Repository saved = repositoryService.create(repo);
    
    assertThat(saved.getId()).isNotNull();
}
```

### Integration Tests

```java
@SpringBootTest
@AutoConfigureWebTestClient
class RepositoryControllerTest {
    
    @Autowired
    WebTestClient webTestClient;
    
    @Test
    void shouldGetRepositories() {
        webTestClient.get()
            .uri("/api/repositories")
            .exchange()
            .expectStatus().isOk()
            .expectBodyList(RepositoryDto.class);
    }
}
```

### Frontend Tests

```javascript
import { render, screen } from '@testing-library/react';
import Dashboard from './Dashboard';

test('renders dashboard', () => {
  render(<Dashboard />);
  expect(screen.getByText('Dashboard')).toBeInTheDocument();
});
```

## Troubleshooting

### Port Already in Use

```bash
# Find process
lsof -i :8080

# Kill process
kill -9 <PID>
```

### Build Failures

```bash
# Clean and rebuild
mvn clean install -U

# Skip tests
mvn clean install -DskipTests
```

### Database Issues

```bash
# Reset H2 database
rm -rf data/

# Check PostgreSQL connection
psql -U ossy -d ossy -h localhost
```

## Performance Profiling

### JVM Profiling

```bash
java -agentlib:jdwp=transport=dt_socket,server=y,suspend=n,address=5005 \
     -jar ossy-app.jar
```

### Memory Analysis

```bash
jmap -heap <pid>
jstat -gc <pid> 1000
```

## Useful Commands

```bash
# Build without tests
mvn clean package -DskipTests

# Run specific test
mvn test -Dtest=RepositoryServiceTest

# Generate dependency tree
mvn dependency:tree

# Check for updates
mvn versions:display-dependency-updates

# Create Docker image
docker build -t ossy:dev .

# Run with profile
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

## Resources

- [Spring Boot Documentation](https://spring.io/projects/spring-boot)
- [Spring WebFlux Guide](https://docs.spring.io/spring-framework/reference/web/webflux.html)
- [React Documentation](https://react.dev/)
- [Maven Repository Format](https://maven.apache.org/repository/layout.html)
- [NPM Registry API](https://github.com/npm/registry/blob/master/docs/REGISTRY-API.md)
