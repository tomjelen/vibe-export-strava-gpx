# Development Principles

## Configuration Management

Configuration variables should be centralized in `build.gradle` using `buildConfigField` rather than scattered as hardcoded strings throughout the codebase.

## OAuth Distribution Model

Use single app model: developer creates one Strava API application that all users authorize, rather than requiring each user to create their own API app.

## Documentation Organization

Keep main project documentation (README.md, SPECIFICATION.md) focused on core requirements. Use claude-notes/ for implementation context and lessons learned.