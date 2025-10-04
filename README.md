# Simple Frontend + Backend (Spring Boot + Postgres + HTMX)

Public-ready repository for a small Spring Boot app that:
- Shows a button to load products from Postgres and displays them in a nice table
- Lets you add a new product via a form (HTMX partial update)
- Schedules a background job to fetch products from https://famme.no/products.json (max 50)
- Uses Flyway for DB migrations, JSONB for variants, and HTTP Basic auth for modifying actions

See HELP.md for detailed run instructions, environment configuration, and tooling tips.

## How to publish this project as a public GitHub repository

Follow these steps once, from the project root directory.

1) Initialize git (if not already) and make the initial commit

```
# If repository is not already initialized
git init

# Add everything (we already provide a .gitignore)
git add .

git commit -m "Initial public release: Spring Boot + Postgres + HTMX app"
```

2) Create a new public repository on GitHub
- Go to https://github.com/new
- Repository name: simple_frontend_backend (or any name you prefer)
- Visibility: Public
- Do NOT add a README, .gitignore, or license (we already have them locally)
- Click "Create repository"

3) Connect local repo and push

```
# Replace <YOUR_GITHUB_USERNAME> and <REPO_NAME> accordingly

git branch -M main

git remote add origin https://github.com/<YOUR_GITHUB_USERNAME>/<REPO_NAME>.git

# or use SSH if you prefer
# git remote add origin git@github.com:<YOUR_GITHUB_USERNAME>/<REPO_NAME>.git

git push -u origin main
```

That’s it — your project is now public on GitHub. Share the URL with reviewers.

## CI (GitHub Actions)
This repository includes a basic CI workflow that builds and tests the project on push and PR to `main`.
- File: `.github/workflows/ci.yml`
- Uses Temurin JDK 21 and Maven cache

## Quick start
- Local Postgres: copy `.env.example` to `.env`, adjust DB_* if needed, start DB via Docker or use your existing Postgres, then run: `mvn spring-boot:run`
- Everything in Docker: `docker compose -f docker-compose.app.yml up --build`
- Open http://localhost:8080

More details in HELP.md, including how to use IntelliJ’s HTTP client and DB tools.

## License
MIT License (see LICENSE)
