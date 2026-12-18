Team 6 - ShelfWise Library Management System
CSCI 1202: Programming Principles II (Fall 2026)

Team Members
- Sofiya Budagova - Student ID: 17228
- Leyla Safarova  - Student ID: 23395 
- Ayaz Ganiyev  - Student ID: 23208 

Requirements
- JDK 17 or later (standard Java library only, no external libraries)

How to Compile and Run (from the project root)

1. Compile all Java source files:
   javac -d out $(find src -name "*.java")

2. Run with default catalog and budget:
   java -cp out shelfwise.ui.Main

3. Run and load a saved state file:
   java -cp out shelfwise.ui.Main library_save.txt

Included Files
- src/              All Java source files organized by package
- Report.pdf        Project report
- README.txt        Team information and compile/run instructions
- library_save.txt  Sample save file for testing CLI state loading
