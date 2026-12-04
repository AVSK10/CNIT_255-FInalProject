CNIT 25501 | FINAL PAIR PROJECT | MILESTONE 3
Board Game Library
Aryan Kondapalli and Lakulish Saini

OVERVIEW
This version adds a Swing graphical interface and a controller to the
Milestone 2 model. It stores games in memory, not in a database.
Changes are lost when you close the application. Persistence is planned
for Milestone 4.

MILESTONE 3 SOURCE FILES
boardgamelibrary/
  Main.java
  model/
    Game.java
    GameRepository.java
    InMemoryGameRepository.java
  view/
    GameView.java
    GameTableModel.java
  controller/
    GameController.java
    GameInputValidator.java

REQUIREMENTS
- A Java Development Kit (JDK), version 8 or later.
- A desktop environment that supports Java Swing.

COMPILE AND RUN
Open a terminal in this Milestone 3 directory (the folder containing
the boardgamelibrary directory), then run:

  javac -d out boardgamelibrary/model/*.java boardgamelibrary/view/*.java boardgamelibrary/controller/*.java boardgamelibrary/Main.java
  java -cp out boardgamelibrary.Main

For Windows Command Prompt, use the equivalent Java compilation command
with individual source files or a build tool if wildcard expansion is
not supported.

USING THE APPLICATION
1. Create: enter title, publisher, price and expansion status, then
   select Create. The repository assigns the ID automatically.
2. Read: view all games in the table. Select a row to load its details.
3. Update: select a row, edit the form, then select Update.
4. Delete: select a row, select Delete and confirm the dialog.
5. Clear: select Clear to reset the form without deleting any games.

VALIDATION
- Title and publisher cannot be blank.
- Price must be numeric, finite, and nonnegative.
- Update and Delete require a selected game.
- Errors are shown in the status area rather than silently ignored.

DESIGN
- model/: entity, CRUD interface, and ArrayList implementation.
- view/: Swing window and read-only table model, without storage logic.
- controller/: routes user actions to the repository and updates the view.
- Main: builds Swing components using SwingUtilities.invokeLater.
- The controller depends on GameRepository, not on the concrete
  InMemoryGameRepository class.
- Replacing the repository in Main is reserved for Milestone 4.

MILESTONE 3 BOUNDARY
This submission intentionally does not contain OracleGameRepository,
database configuration, seed data, or persistence. Those belong to the
final milestone.

TEAM DOCUMENTATION
Each partner should review the implementation and record actual work,
code reviews, and any AI assistance in their course contribution log.
