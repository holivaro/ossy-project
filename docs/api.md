# API Documentation

## Base URL

```
http://localhost:8080
```

## Authentication

Most endpoints require authentication using JWT tokens or Basic Auth.

### Login

```http
POST /api/auth/login
Content-Type: application/json

{
  "username": "admin",
  "password": "admin"
}
```

Response:
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "username": "admin"
}
```

Use the token in subsequent requests:
```http
Authorization: Bearer <token>
```

## Repository Management API

### List All Repositories

```http
GET /api/repositories
Authorization: Bearer <token>
```

Response:
```json
[
  {
    "id": 1,
    "name": "maven-central-proxy",
    "type": "MAVEN_PROXY",
    "remoteUrl": "https://repo.maven.apache.org/maven2",
    "enabled": true,
    "config": {},
    "createdAt": "2024-01-01T00:00:00",
    "updatedAt": "2024-01-01T00:00:00"
  }
]
```

### Get Repository by ID

```http
GET /api/repositories/{id}
Authorization: Bearer <token>
```

### Create Repository

```http
POST /api/repositories
Authorization: Bearer <token>
Content-Type: application/json

{
  "name": "my-maven-repo",
  "type": "MAVEN_HOSTED",
  "enabled": true,
  "config": {}
}
```

### Update Repository

```http
PUT /api/repositories/{id}
Authorization: Bearer <token>
Content-Type: application/json

{
  "name": "my-maven-repo",
  "type": "MAVEN_HOSTED",
  "remoteUrl": null,
  "enabled": true,
  "config": {}
}
```

### Delete Repository

```http
DELETE /api/repositories/{id}
Authorization: Bearer <token>
```

## Maven Repository API

### Download Artifact

```http
GET /repository/{repoName}/{path}
```

Example:
```http
GET /repository/maven-central-proxy/org/springframework/spring-core/6.0.0/spring-core-6.0.0.jar
```

### Upload Artifact

```http
PUT /repository/{repoName}/{path}
Authorization: Basic <base64(username:password)>
Content-Type: application/octet-stream

<binary data>
```

Example:
```http
PUT /repository/maven-releases/com/example/myapp/1.0.0/myapp-1.0.0.jar
Authorization: Basic YWRtaW46YWRtaW4=
```

### Maven Settings Configuration

```xml
<settings>
  <servers>
    <server>
      <id>ossy</id>
      <username>admin</username>
      <password>admin</password>
    </server>
  </servers>
  
  <mirrors>
    <mirror>
      <id>ossy</id>
      <mirrorOf>central</mirrorOf>
      <url>http://localhost:8080/repository/maven-central-proxy</url>
    </mirror>
  </mirrors>
  
  <profiles>
    <profile>
      <id>ossy</id>
      <repositories>
        <repository>
          <id>ossy-releases</id>
          <url>http://localhost:8080/repository/maven-releases</url>
        </repository>
      </repositories>
    </profile>
  </profiles>
  
  <activeProfiles>
    <activeProfile>ossy</activeProfile>
  </activeProfiles>
</settings>
```

### Maven POM Configuration

```xml
<distributionManagement>
  <repository>
    <id>ossy</id>
    <url>http://localhost:8080/repository/maven-releases</url>
  </repository>
</distributionManagement>
```

Deploy with:
```bash
mvn deploy
```

## NPM Registry API

### Get Package Metadata

```http
GET /npm/{repoName}/{packageName}
```

Example:
```http
GET /npm/npmjs-proxy/express
```

Response:
```json
{
  "name": "express",
  "version": "4.18.2",
  "description": "Fast, unopinionated, minimalist web framework",
  ...
}
```

### Download Package Tarball

```http
GET /npm/{repoName}/{packageName}/-/{tarball}
```

Example:
```http
GET /npm/npmjs-proxy/express/-/express-4.18.2.tgz
```

### Publish Package

```http
PUT /npm/{repoName}/{packageName}
Authorization: Basic <base64(username:password)>
Content-Type: application/json

{
  "name": "my-package",
  "version": "1.0.0",
  ...
}
```

### NPM Configuration

Set registry:
```bash
npm config set registry http://localhost:8080/npm/npmjs-proxy/
```

Login:
```bash
npm login --registry=http://localhost:8080/npm/npmjs-proxy/
```

Publish:
```bash
npm publish --registry=http://localhost:8080/npm/npm-releases/
```

## Health and Monitoring

### Health Check

```http
GET /actuator/health
```

Response:
```json
{
  "status": "UP",
  "components": {
    "db": {
      "status": "UP"
    },
    "diskSpace": {
      "status": "UP"
    }
  }
}
```

### Metrics

```http
GET /actuator/metrics
```

### Prometheus Metrics

```http
GET /actuator/prometheus
```

## Error Responses

### 400 Bad Request

```json
{
  "timestamp": "2024-01-01T00:00:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Invalid request body"
}
```

### 401 Unauthorized

```json
{
  "timestamp": "2024-01-01T00:00:00",
  "status": 401,
  "error": "Unauthorized",
  "message": "Invalid credentials"
}
```

### 404 Not Found

```json
{
  "timestamp": "2024-01-01T00:00:00",
  "status": 404,
  "error": "Not Found",
  "message": "Artifact not found"
}
```

### 500 Internal Server Error

```json
{
  "timestamp": "2024-01-01T00:00:00",
  "status": 500,
  "error": "Internal Server Error",
  "message": "An unexpected error occurred"
}
```

## Rate Limiting

Currently not implemented. Consider adding rate limiting for production deployments.

## API Versioning

Current version: v1 (implicit)

Future versions will use URL versioning:
```
/api/v2/repositories
```

## OpenAPI/Swagger

Interactive API documentation available at:
```
http://localhost:8080/swagger-ui.html
```

OpenAPI specification:
```
http://localhost:8080/v3/api-docs
```

## Examples

### cURL Examples

#### Login
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin"}'
```

#### List Repositories
```bash
curl http://localhost:8080/api/repositories \
  -H "Authorization: Bearer <token>"
```

#### Download Maven Artifact
```bash
curl -O http://localhost:8080/repository/maven-central-proxy/org/springframework/spring-core/6.0.0/spring-core-6.0.0.jar
```

#### Upload Maven Artifact
```bash
curl -X PUT http://localhost:8080/repository/maven-releases/com/example/myapp/1.0.0/myapp-1.0.0.jar \
  -u admin:admin \
  --data-binary @myapp-1.0.0.jar
```

### JavaScript Examples

```javascript
// Login
const response = await fetch('http://localhost:8080/api/auth/login', {
  method: 'POST',
  headers: { 'Content-Type': 'application/json' },
  body: JSON.stringify({ username: 'admin', password: 'admin' })
});
const { token } = await response.json();

// List repositories
const repos = await fetch('http://localhost:8080/api/repositories', {
  headers: { 'Authorization': `Bearer ${token}` }
}).then(r => r.json());
```

### Python Examples

```python
import requests

# Login
response = requests.post('http://localhost:8080/api/auth/login',
    json={'username': 'admin', 'password': 'admin'})
token = response.json()['token']

# List repositories
repos = requests.get('http://localhost:8080/api/repositories',
    headers={'Authorization': f'Bearer {token}'}).json()
```

## Best Practices

1. **Always use HTTPS in production**
2. **Store tokens securely** (not in localStorage for sensitive apps)
3. **Implement token refresh** for long-running applications
4. **Use appropriate timeouts** for large artifact downloads
5. **Handle rate limiting** gracefully
6. **Validate checksums** after downloading artifacts
7. **Use connection pooling** for multiple requests

## Support

For issues or questions:
- GitHub Issues: https://github.com/ossy/ossy/issues
- Documentation: https://github.com/ossy/ossy/docs
