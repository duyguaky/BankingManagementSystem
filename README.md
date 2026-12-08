# Banking Management System

Advanced Object Oriented Programming final project — Banking domain.

## Features
- Open checking and savings accounts; find and list accounts.
- Deposit, withdraw, transfer, freeze accounts, view transaction history and apply monthly interest.
- Checking: 0.5% monthly interest, minimum balance 0.
- Savings: 2% monthly interest, minimum balance 100.
- Frozen accounts reject monetary operations. Interest cannot be applied twice in the same month or for an earlier month.

## Design
Java domain classes only; no main method, menu or UI. Monetary values use BigDecimal and dates are supplied by callers. Account uses Template Method; AccountFactory and its implementations provide polymorphic factory methods. Custom unchecked exceptions extend BankingException. Customer fields reject null or blank values; missing and duplicate account numbers have dedicated exceptions.

## Run tests
1. Open the repository folder in VS Code with JDK 22 and Extension Pack for Java installed.
2. Ensure lib/junit-platform-console-standalone-1.11.4.jar is present.
3. Open the Testing view and select Run All Tests.

The latest confirmed suite contains 145 passing JUnit tests across eight test classes.

## Structure
- src/main/java/com/bank/model — domain classes
- src/main/java/com/bank/factory — account factories
- src/main/java/com/bank/exception — exception hierarchy
- src/test/java/com/bank/model — JUnit tests

## UML
![Domain class diagram](banking-uml.png)

![Exception hierarchy](exception-uml.png)

## Limitations
In-memory, single-threaded educational model; no persistence, authentication, real banking integration or concurrency guarantees. The rates and minimum balances are illustrative project rules. Email format and monetary scale are not enforced.
