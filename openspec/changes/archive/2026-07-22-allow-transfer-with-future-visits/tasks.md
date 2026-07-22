# Tasks: Allow transfer with future visits

## 1. OpenAPI contract

- [x] 1.1 Add the `futureVisitsAffected` field to the `PetTransfer` response schema
- [x] 1.2 Remove the `409` not-allowed response from the transfer operation

## 2. Entity and persistence

- [x] 2.1 Add `futureVisitsAffected` to the `PetTransfer` entity
- [x] 2.2 Add the `future_visits_affected` column to the HSQLDB schema
- [x] 2.3 Add the `future_visits_affected` column to the H2 schema
- [x] 2.4 Add the `future_visits_affected` column to the MySQL schema
- [x] 2.5 Add the `future_visits_affected` column to the PostgreSQL schema

## 3. Service

- [x] 3.1 Drop the future-visit guard so transfers with future visits succeed
- [x] 3.2 Compute the count of future visits and persist it on the audit record
- [x] 3.3 Keep the transfer idempotent (repeat request creates no second audit row)

## 4. Cleanup

- [x] 4.1 Remove `PetTransferNotAllowedException`
- [x] 4.2 Remove its `409` `@ExceptionHandler` advice

## 5. Tests

- [x] 5.1 Replace the guard test with `shouldTransferPetWithFutureVisitAndReportCount`
- [x] 5.2 Keep audit, idempotency, and API tests green
- [x] 5.3 Run `./mvnw clean test` and confirm the suite is green
