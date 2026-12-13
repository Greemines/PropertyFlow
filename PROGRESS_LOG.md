# PropertyFlow - Progress Log

Team: Javeria Lodhi and Minahil Khurshid Chaudhry

Course: Software Construction (SEL-311)

| Week | Date | Work done | Done by | Problem faced | Next step | Commit |
|------|------|-----------|---------|---------------|-----------|--------|
| 1 | 2026-11-18 | Project proposal and GitHub repository created, README with team details | Both | Choosing the project scope | Write SRS | 2483d2a, 03e4e15 |
| 2 | 2026-11-28 | Initial Spring Boot setup and database configuration | Minahil | Setup was pushed directly to main; reviewed afterwards, PR workflow followed from now on | Write SDS | ef2b502 |
| 3 | 2026-11-29 | SRS v1.0 written (agent and admin scope, client portal kept as future work) | Javeria | Keeping SRS aligned with the proposal | Write SDS | fb4032f |
| 3 | 2026-11-29 | SDS v1.0 with UML and ER diagrams | Javeria | Making diagrams consistent with the domain model | Low-fidelity prototype | 2f72813 |
| 3 | 2026-11-29 | Low-fidelity prototype (login, dashboard, map view) | Javeria | None | Entities and repositories | d5523a4 |
| 4 | 2026-12-02 | Authentication: User entity, Role enum, Spring Security, login page, BCrypt registration, admin seeding and agent approval | Javeria | The admin account was not created on a second device until the admin password was set in local.properties | Property management | 7292efb, 48c75a3, 077d200, 37ac030, 820300b |
| 4 | 2026-12-02 | Property management: abstract Property with Residential, Commercial and Plot subclasses, service, controller, form with map picker, status actions, search and filters | Javeria | Thymeleaf rejected a map script that used double square brackets | Deals and commission | b95e409, 5900e69, 235f2c2, edf6ba3, 2368469, 4b82eda, bc472e3, 2c8c5e3, c95398a |
| 4 | 2026-12-03 | Deals: Deal entity, DealService (reserve, approve, reject), admin approval pages, commission first with if-else, then refactored to polymorphism (CommissionRates, commissionRate in the Property subclasses) | Javeria | None | UI design | fd11ecd, ce4ce7f, e89c1bd, cc43d9b, 0f7f29d, 4e2a7dc, b260a3a, 16a27c8, 237ed1a |
| 4 | 2026-12-03 | UI: design system stylesheet, shared sidebar layout, restyled login, register, properties, deal form and agents pages, dashboard statistics | Javeria | Long text wrapped badly in buttons and tables, fixed | Clients and leads | 94b13e3, fd656f0, bfcb92b, 20f3246, b37771b, 92c3260, b0b1483, 54ef7d9 |
| 4 | 2026-12-04 | Clients and leads: Client and Lead models, lead stages (BR3), repositories, services with ownership rule (BR6), controllers and pages | Minahil | The client form needed a fix after the leads list was added | Visit scheduling | 4deec82, 18cbefb, 6f0c7c2, 69fcd4e, 877f8ce, 58b3107, 5b2c79d, e40bd35, c9a19e7, 1062bb0 |
| 4 | 2026-12-04 | Visit model with booking rules, visit status and conflict exception | Minahil | None | Visit service | 6f9b984, 52a5543 |
| 4 | 2026-12-05 | Visit scheduling: repository overlap queries, VisitService (BR1, BR2), controller, pages and sidebar link | Minahil | The overlap rule had to cover both the agent and the property | Matching and notifications | c6965b0, b67712e, f5f4e87, 561c8d4, 5491957 |
| 4 | 2026-12-05 | Client matching (BR7), error pages, notifications API with live bell (SSE), visit notifications, follow-up reminders, match alerts, REST APIs and dashboard numbers | Minahil | Unknown record URLs showed a Whitelabel error page instead of a clear message | Unit tests | 3cd036a, 09fbeee, 954b3c5 |
| 4 | 2026-12-05 | Unit tests for MatchingService, LeadStage and VisitService (17 tests) | Minahil | Mockito UnfinishedStubbingException and a null status in the Visit constructor | Pull request review | 1c8aa76, 0314a89 |
| 4 | 2026-12-06 | Pull request 7 reviewed and merged; fixed a 500 error caused by an exhausted database connection pool; shared one live stream across browser tabs; property edit with agent ownership checks (BR6) | Javeria | Many open tabs held database connections, so saving failed, and Chrome allows only 6 connections per host | Map view and commission settings | bedcc0b, c5e6cda, 18f3b20 |
| 5 | 2026-12-06 | Property map view with a fallback message when a property has no pin | Javeria | None | Commission settings | 48bc943 |
| 5 | 2026-12-09 | Manual test 8 passed: an overlapping visit on the same property by a second agent is refused with the clashing slot named | Minahil | My local branch was 25 commits behind main, so I switched to main and pulled | Bug log, DealService and AreaConverter tests | f7b5a7d |
| 5 | 2026-12-09 | Bug log with nine real faults found and fixed during development | Minahil | Remembering the exact cause of older bugs | Commission settings | 8d9d4f4 |
| 5 | 2026-12-10 | Admin commission settings: model, service, controller and page for the agent and agency split and the marla size (BR5, BR8) | Javeria | None | API endpoints | a23ebf5, 9715385 |
| 5 | 2026-12-10 | REST endpoints for the map and for deal approval, and README with setup steps, business rules and API list | Javeria | None | Unit tests and manual tests | 80ff2a2, 0ee517e |
| 5 | 2026-12-13 | Unit tests for DealService (6 tests) and AreaConverter (11 tests) in pull request 14 | Minahil | The test files were not committed at first, and the push was rejected after a commit message edit; resolved by choosing merge, not rebase | Manual tests | PR 14 |
| 5 | 2026-12-13 | Manual tests 7, 8, 9, 10, 14, 15, 16 and 17 passed with screenshots: visit overlap, sold property, lead stage order, 403 on another agent's lead, empty matches and record not found | Minahil | Test 9 needed a Sold property, but the edit form has no status field, so a deal was created and approved to make one | Low-fidelity screens and diagrams | - |

## Notes

- Documents were prepared with AI assistance and reviewed by both authors.
- All further work is done on feature branches and merged through pull requests reviewed by the other member.