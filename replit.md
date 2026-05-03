# Workspace

## Overview

pnpm workspace monorepo using TypeScript. Each package manages its own dependencies.
Also includes a standalone Java/Spring Boot project for password reset API.

## Stack

- **Monorepo tool**: pnpm workspaces
- **Node.js version**: 24
- **Package manager**: pnpm
- **TypeScript version**: 5.9
- **API framework**: Express 5
- **Database**: PostgreSQL + Drizzle ORM
- **Validation**: Zod (`zod/v4`), `drizzle-zod`
- **API codegen**: Orval (from OpenAPI spec)
- **Build**: esbuild (CJS bundle)
- **Java**: GraalVM 22.3 + Maven

## Key Commands

- `pnpm run typecheck` — full typecheck across all packages
- `pnpm run build` — typecheck + build all packages
- `pnpm --filter @workspace/api-spec run codegen` — regenerate API hooks and Zod schemas from OpenAPI spec
- `pnpm --filter @workspace/db run push` — push DB schema changes (dev only)
- `pnpm --filter @workspace/api-server run dev` — run API server locally

See the `pnpm-workspace` skill for workspace structure, TypeScript setup, and package details.

## Java / Spring Boot — Password Reset API

Located at `java-password-reset/`. Standalone Maven project.

### Running

Workflow: **Spring Boot - Password Reset API** (port 8090)

```bash
cd java-password-reset && mvn spring-boot:run
```

### Endpoints

| Method | Path | Description |
|--------|------|-------------|
| POST | `/api/auth/forgot-password` | Recebe e-mail e envia link de recuperação |
| POST | `/api/auth/reset-password` | Redefine a senha com token + nova senha |
| GET | `/api/auth/validate-token?token=` | Valida se o token ainda é válido |

### Configuring SMTP (required for email sending)

Set these environment variables or update `application.properties`:

- `MAIL_USERNAME` — e-mail SMTP (ex: `seuemail@gmail.com`)
- `MAIL_PASSWORD` — senha de app do Gmail (não a senha normal)
- `FRONTEND_URL` — URL base do frontend (ex: `https://meusite.com`)

**Gmail setup:** Enable 2FA → Google Account → Security → App Passwords → generate one.

### Running tests

```bash
cd java-password-reset && mvn test
```
