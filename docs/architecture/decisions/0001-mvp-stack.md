# ADR 0001: MVP stack

## Decision
Use Java 17 + Spring Boot 3.2 + React/Vite + H2/Postgres.

## Context
Specs prefer Java 21; the available toolchain is JDK 17 and Maven 3.6.1. Spring Boot 3.2 supports Java 17 LTS and works with the local Maven version.

## Consequences
Document Java 21 as a future upgrade. Avoid APIs that require 21+.
