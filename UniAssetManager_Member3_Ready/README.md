# UniAsset Manager, Member 3 Borrowing Module

This is a clean, isolated Java 25 + JavaFX 25 module prepared from the supplied Member 3 guide and ZIP.

## Run the logic verification
Open this folder in VS Code or IntelliJ. Ensure JDK 25 and Maven are installed.

```bash
mvn clean compile
java -cp target/classes BorrowingModuleTest
```

The smoke test uses a temporary file under your operating system's temp directory. It does not overwrite `data/borrowings.txt` or your team's project files.

## Run the JavaFX view
The view is `BorrowingView`. It expects the team's `BorrowingManager`, `AssetManager`, role, and student ID to be passed into its constructor. Your team's `MainApp` can create it after login.

## Important integration note
The uploaded main project currently contains incomplete skeletons for AssetManager, FileManager, UserManager and MainApp, and does not yet include Asset / status enum classes. This package includes small `Asset`, `AssetManager`, `AssetStatus`, `FileManager`, `IDGenerator`, and `BorrowingStatus` support classes so Member 3 logic can be compiled and tested independently.

When merging into the six-member repository, keep the team's authoritative versions of shared classes. Replace the small support classes here with the completed Member 2 and Member 5 implementations. The manager uses constructor injection for AssetManager, avoiding a hard-coded reference to a default-package MainApp.
