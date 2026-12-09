# PropertyFlow - Bug Log

Team: Javeria Lodhi and Minahil Khurshid Chaudhry

Course: Software Construction (SEL-311)

Nine real faults found while building and testing PropertyFlow. Each row records what happened, the cause, how it was found, the fix and the commit.

| # | What happened | Cause | How we found it | Fix | Commit |
|---|---------------|-------|-----------------|-----|--------|
| 1 | Opening /clients/9999/matches (a client ID that does not exist) showed a Whitelabel error page | No handler turned the missing-record exception into a user page | Manual test 17 in the browser | Added a global exception handler that shows a "Record not found" page with links back | 3cd036a |
| 2 | Opening an unknown address such as /properties/9999/edit showed a Whitelabel error page | Spring raised NoResourceFoundException, which had no handler | Typing a wrong address while testing error pages | Added a handler for NoResourceFoundException that shows a "Page not found" page | 3cd036a |
| 3 | The match score column looked empty on the matches page | The badge colours were not applied by the stylesheet, so the number was invisible | Visual check of the matches page with a real client | Replaced the badge with an inline-styled green pill | 3cd036a |
| 4 | The add property page broke when the map script loaded | Thymeleaf treats double square brackets as inline expressions, so the map bounds array was parsed as a template | Browser console and a Thymeleaf template error on the property form | Rewrote the call with L.latLng and L.latLngBounds, which has no double brackets | 54ef7d9 |
| 5 | The admin account was missing when the project was run on a second computer | The admin password is read from app.admin.password in a local file that is not in Git | Login failed on the second device | Created local.properties with app.admin.password on each computer; seeding logic stays in AdminInitializer | 820300b |
| 6 | Many cannot find symbol errors for getters, setters and builders | Annotation processing was off in IntelliJ, so Lombok did not generate code | Red errors in the IDE and a failing build | Enabled annotation processing in the IntelliJ settings | - (IDE setting) |
| 7 | VisitService tests failed with UnfinishedStubbingException and then a NullPointerException | A stubbing call was nested inside another thenReturn, and the Visit constructor reads property.getStatus(), which was null on the mock | Test run output in IntelliJ | Created the visit in a variable before stubbing, and stubbed getStatus() on the mocked property | 0314a89 |
| 8 | Saving a client or a property returned "Database problem" (HTTP 500) | Every live notification stream kept a database connection open, so the pool of 10 connections ran out | Console showed a HikariPool exhausted error | Set connection handling to release after the transaction and raised the pool to 20 | c5e6cda |
| 9 | Several browser tabs stayed on "Loading..." | Each tab opened its own live stream and Chrome allows only 6 connections per host | Opened 6 or more tabs at once and watched the Network tab | One tab keeps the stream and shares messages with the others through BroadcastChannel; polling every 30 seconds as a fallback | c5e6cda |