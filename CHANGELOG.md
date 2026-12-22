# Changelog

All notable changes to this project are documented here.
The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/).

## [Unreleased]
### Added
- Base Spring Boot project with H2, Liquibase, Swagger UI and a JaCoCo coverage gate.
- P1 Items and Orders API: manage prasadam items and place orders whose total the server calculates (#2).
- P2 Order Search: paged search of a temple's orders by collection date, status and phone, backed by indexes (#4).
- P3 Daily Limits: optional per-item daily limit per collection date, enforced with a database row lock (#6).
- P4 Cancellation and Daily Collection: staff can cancel orders (frees the daily limit); daily collection report per temple in IST (#8).
- GitHub Actions CI: build, tests and the coverage gate run on every push and pull request to main (#10).
- Bruno collection in `bruno/` that replays the P1–P4 flows with tests (#12).
