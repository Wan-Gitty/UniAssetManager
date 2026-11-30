# Member 3 Borrowing Management Draft

This is the standalone draft of Member 3's Borrowing Management module. It is kept separate from the team's main source tree because the current main project does not yet provide the shared Asset model, AssetManager API, and package contracts required for safe integration.

## Requirements
- JDK 21
- Maven
- JavaFX 21.0.2

## Verify
Run from this directory:
```powershell
mvn clean compile
java -cp target/classes BorrowingModuleTest
```

## Integration status
The standalone module was compiled with Java 21 and its BorrowingModuleTest passed. This does not establish full application integration. Before moving classes into the main project, align the Asset model, AssetManager methods, shared enums, FileManager and IDGenerator APIs, and Java package declarations with the team's agreed interfaces.

## Contents
- Borrowing.java
- BorrowingManager.java
- BorrowingStatus.java
- BorrowingView.java
- Asset.java and AssetManager.java test support
- FileManager.java and IDGenerator.java standalone support
- BorrowingModuleTest.java
