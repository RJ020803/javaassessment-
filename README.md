# GitHub Access Report Service

This is a Spring Boot application that generates a report of user access to repositories within a GitHub organization.

## Features

- Authenticates with GitHub using a Personal Access Token (PAT)
- Retrieves all repositories of a given organization
- Determines which users have access to each repository, including their permissions (admin, push, pull)
- Generates an aggregated view mapping users to the repositories they can access
- Exposes a REST API endpoint returning the report in JSON format

## Prerequisites

- Java 17 or higher
- Maven 3.6+
- A GitHub Personal Access Token with `read:org` and `read:user` permissions

## Setup

1. Clone this repository
2. Set the GitHub token as an environment variable (recommended):
   ```powershell
   $env:GITHUB_TOKEN = "your_github_token_here"
   ```
   Or set it in `src/main/resources/application.properties`:
   ```properties
   github.token=your_github_token_here
   ```

   **Important:** The application will refuse to start if the token is missing or invalid, and it will log a clear error message explaining the missing token.

## Running the Application

1. Build the project:
   ```bash
   mvn clean install
   ```

2. Run the application:
   ```bash
   mvn spring-boot:run
   ```

The application will start on port 8080.

## API Usage

### Get Access Report

**Endpoint:** `GET /api/report/{organization}`

**Example:**
```bash
curl -H "Accept: application/json" http://localhost:8080/api/report/your-org-name
```

**Response:**
```json
{
  "user1": [
    {
      "repoName": "repo1",
      "permissions": {
        "admin": true,
        "push": true,
        "pull": true
      }
    },
    {
      "repoName": "repo2",
      "permissions": {
        "admin": false,
        "push": true,
        "pull": true
      }
    }
  ],
  "user2": [
    {
      "repoName": "repo1",
      "permissions": {
        "admin": false,
        "push": false,
        "pull": true
      }
    }
  ]
}
```

## Design Decisions

- Used Spring WebFlux for reactive programming to handle concurrent API calls efficiently
- Implemented parallel processing of repository collaborator retrievals with a concurrency limit of 10
- Used GitHub REST API v3 for simplicity and wide support
- Assumed organizations with up to 100 repositories and 100 collaborators per repository for initial implementation
- Error handling for GitHub API errors (4xx/5xx status codes)

## Assumptions

- The GitHub token has sufficient permissions to read organization repositories and collaborators
- The organization exists and is accessible
- For scalability, pagination is noted but not fully implemented; in production, full pagination support would be added
- Rate limiting is handled by GitHub; for high-scale usage, consider implementing rate limit handling

## Scalability Considerations

For organizations with more than 100 repositories or collaborators:
- Implement full pagination for API calls
- Add caching mechanisms
- Consider using GitHub's GraphQL API for batch queries
- Implement retry logic with exponential backoff for rate limits
- Add database storage for large reports if needed

## Testing

Run tests with:
```bash
mvn test
```