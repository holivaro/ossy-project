# Contributing to Ossy

Thank you for your interest in contributing to Ossy! This document provides guidelines and instructions for contributing.

## Code of Conduct

Be respectful, inclusive, and professional in all interactions.

## How to Contribute

### Reporting Bugs

1. Check if the bug has already been reported in [Issues](https://github.com/ossy/ossy/issues)
2. If not, create a new issue with:
   - Clear title and description
   - Steps to reproduce
   - Expected vs actual behavior
   - Environment details (OS, Java version, etc.)
   - Logs and error messages

### Suggesting Features

1. Check existing feature requests
2. Create a new issue with:
   - Clear use case
   - Proposed solution
   - Alternative approaches considered

### Pull Requests

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Make your changes
4. Write/update tests
5. Ensure all tests pass (`mvn test`)
6. Commit with clear messages
7. Push to your fork
8. Open a Pull Request

## Development Setup

### Prerequisites

- Java 21+
- Maven 3.9+
- Git
- IDE (IntelliJ IDEA recommended)

### Setup Steps

```bash
# Clone your fork
git clone https://github.com/YOUR_USERNAME/ossy.git
cd ossy

# Add upstream remote
git remote add upstream https://github.com/ossy/ossy.git

# Build project
mvn clean install

# Run tests
mvn test

# Run application
cd ossy-app
mvn spring-boot:run
```

## Coding Standards

### Java Style Guide

Follow Google Java Style Guide:

```bash
# Format code
mvn spotless:apply
```

### Code Quality

- Write clean, readable code
- Add comments for complex logic
- Keep methods small and focused
- Follow SOLID principles
- Use meaningful variable names

### Testing

- Write unit tests for new features
- Maintain >80% code coverage
- Write integration tests for controllers
- Test edge cases and error conditions

Example test:

```java
@Test
void shouldCreateRepository() {
    Repository repo = Repository.builder()
        .name("test-repo")
        .type(RepositoryType.MAVEN_HOSTED)
        .enabled(true)
        .build();
    
    Repository saved = repositoryService.create(repo);
    
    assertThat(saved.getId()).isNotNull();
    assertThat(saved.getName()).isEqualTo("test-repo");
}
```

## Project Structure

```
ossy/
├── ossy-core/          # Domain models and services
├── ossy-storage/       # Storage abstraction
├── ossy-maven/         # Maven implementation
├── ossy-npm/           # NPM implementation
├── ossy-security/      # Security and auth
├── ossy-api/           # REST API
└── ossy-app/           # Main application
```

## Commit Messages

Follow conventional commits:

```
type(scope): subject

body

footer
```

Types:
- `feat`: New feature
- `fix`: Bug fix
- `docs`: Documentation
- `style`: Formatting
- `refactor`: Code restructuring
- `test`: Adding tests
- `chore`: Maintenance

Examples:

```
feat(maven): add support for snapshot repositories

Implements snapshot repository handling with proper
metadata generation and version resolution.

Closes #123
```

```
fix(storage): handle S3 connection timeout

Added retry logic and better error handling for
S3 connection failures.

Fixes #456
```

## Branch Naming

- `feature/description` - New features
- `fix/description` - Bug fixes
- `docs/description` - Documentation
- `refactor/description` - Code refactoring

## Pull Request Guidelines

### Before Submitting

- [ ] Code follows style guidelines
- [ ] All tests pass
- [ ] New tests added for new features
- [ ] Documentation updated
- [ ] Commit messages are clear
- [ ] No merge conflicts

### PR Description Template

```markdown
## Description
Brief description of changes

## Type of Change
- [ ] Bug fix
- [ ] New feature
- [ ] Breaking change
- [ ] Documentation update

## Testing
How has this been tested?

## Checklist
- [ ] Tests pass
- [ ] Documentation updated
- [ ] No breaking changes (or documented)
```

## Review Process

1. Automated checks run (build, tests, linting)
2. Code review by maintainers
3. Address feedback
4. Approval and merge

## Development Workflow

### Adding a New Feature

1. Create issue for discussion
2. Get approval from maintainers
3. Create feature branch
4. Implement feature with tests
5. Update documentation
6. Submit PR

### Fixing a Bug

1. Create issue (if not exists)
2. Create fix branch
3. Write failing test
4. Fix bug
5. Verify test passes
6. Submit PR

## Module-Specific Guidelines

### ossy-core

- Keep domain models clean
- No external dependencies
- Focus on business logic

### ossy-storage

- Implement StorageService interface
- Handle errors gracefully
- Add integration tests

### ossy-maven / ossy-npm

- Follow repository format specifications
- Handle edge cases (corrupted files, network errors)
- Cache aggressively

### ossy-security

- Never log sensitive data
- Use secure defaults
- Follow OWASP guidelines

## Documentation

Update documentation for:
- New features
- API changes
- Configuration options
- Breaking changes

Documentation locations:
- `README.md` - Overview and quick start
- `docs/` - Detailed documentation
- Javadoc - Code documentation
- OpenAPI - API documentation

## Release Process

Maintainers handle releases:

1. Update version in POMs
2. Update CHANGELOG.md
3. Create release tag
4. Build and publish artifacts
5. Update documentation
6. Announce release

## Getting Help

- GitHub Issues - Bug reports and features
- GitHub Discussions - Questions and ideas
- Documentation - guides and references

## Recognition

Contributors are recognized in:
- CHANGELOG.md
- GitHub contributors page
- Release notes

Thank you for contributing to Ossy!
