# Contribution log: Milestone 3 (Board Game Library)

Team: Aryan Kondapalli and Lakulish Saini
Milestone: M3, View and Controller on the in-memory repository (due December 4, 2026)

Laid out like brief Form C. We completed M3 together, working side by side.
Every class still has one primary author and a different reviewer, as brief 3.1 requires.

## Who wrote what

| Class | Package | Primary author | Reviewer | Notes |
|---|---|---|---|---|
| Item | model | Aryan Kondapalli | Lakulish Saini | Entity and setter validation from M2; renamed from Game to match brief 2.1 / guide Table 6 |
| ItemRepository | model | Aryan Kondapalli | Lakulish Saini | CRUD interface from M2, renamed |
| InMemoryItemRepository | model | Aryan Kondapalli | Lakulish Saini | ArrayList storage from M2, renamed |
| ItemTableModel | view | Aryan Kondapalli | Lakulish Saini | Check box column (getColumnClass) added in M3 |
| ItemView | view | Lakulish Saini | Aryan Kondapalli | Aryan built the layout; Lakulish wrote the listener, input and status methods |
| ItemController | controller | Lakulish Saini | Aryan Kondapalli | Create, Update, Delete, Clear, row selection, seed data |
| ItemInputValidator | controller | Aryan Kondapalli | Lakulish Saini | Price parsing used by ItemController.readForm |
| Main | top | Aryan Kondapalli | Lakulish Saini | Swing launcher using invokeLater; has the M4 one-line swap comment |
| ConsoleMain | top | Aryan Kondapalli | Lakulish Saini | M2 console demo, renamed from Main |

Primary classes per package (brief 3.1):

| Package | Aryan | Lakulish |
|---|---|---|
| model | Item, ItemRepository, InMemoryItemRepository | none yet: will be primary on the persistent repository in M4 |
| view | ItemTableModel | ItemView |
| controller | ItemInputValidator | ItemController |

## Who owned each operation, end to end

| Operation | Owned by | How it was tested |
|---|---|---|
| Create | Aryan Kondapalli | Guide step 8, tests 3-6: empty price, letters, negative, then a valid save that gets #11 and clears the form |
| Read | Aryan Kondapalli | Startup shows the 10 seed games; test 7 selects a row and the form fills in |
| Update | Lakulish Saini | Test 8: changes #10 and the row count stays the same; test 1: Update with nothing selected |
| Delete | Lakulish Saini | Tests 9-10: No cancels, Yes deletes #5; test 2: Delete with nothing selected |
| Clear | Both | Test 11: fields empty, row deselected, stored data unchanged |

## AI assistance

Claude Code (Anthropic) was used during M3:
- to compare the code with the M3 guide and brief
- to run the step 8 tests automatically
- to draft the changes listed above: Item* rename, ConsoleMain, seed data, status colours and messages, check box column, ItemInputValidator

Both partners reviewed the result.

## Sign-off

We both agree this is an accurate account of who did what.

Partner 1: /s/ Aryan Kondapalli (read and signed December 4, 2026)
Partner 2: /s/ Lakulish Saini (read and signed December 4, 2026)
Date: December 4, 2026
