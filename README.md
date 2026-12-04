# Swim School Admin System (Java 8)

A Java 8 console application for running a swim school's weekly group lessons. It manages students, instructors, classes, qualifications and waiting lists, all through a text menu.

## Features

- Manage students, instructors and scheduled classes
- Assign students to lessons and check availability
- Record qualifications and move students up a level
- Keep waiting lists for new or progressing students
- View class, student and instructor details

## How the School Works

**Swim levels**
- Novice
- Improver
- Advanced

**Schedule**
- Lessons run on Monday, Wednesday and Friday
- Time slots run from 17:00 to 19:30, every 30 minutes

**Instructors**
- Qualified to teach every level
- Can take several lessons a week

**Students**
- Attend one lesson a week
- Move up a level after an instructor's assessment
- Go on a waiting list if no place is free

## Project Structure

```
swim-school-admin-system/
├── src/swimschool/   # Java source code (Main is the entry point)
├── test/swimschool/  # JUnit 4 tests
├── lib/              # put JUnit jars here for ant test
├── nbproject/     # NetBeans project settings
├── build.xml      # Ant build script
├── manifest.mf    # JAR manifest
└── LICENSE
```

## Getting Started

### Requirements

- Java 8 (JDK) or later
- Apache Ant, or NetBeans

### Run in NetBeans

1. **File → Open Project** and select the folder.
2. Press **Run** (F6).

### Run from the command line

```bash
ant jar
java -jar dist/Task2.jar
```

Or just `ant run`. To run the tests, put `junit-4.13.2.jar` and `hamcrest-core-1.3.jar` in `lib/`, then `ant test`.

### Run without Ant (e.g. GitHub Codespaces)

Only a JDK is needed. From the project folder:

```bash
mkdir -p out && javac -d out src/swimschool/*.java && java -cp out swimschool.Main
```

To try it in the browser: on GitHub click **Code → Codespaces → Create codespace on main**, then paste the command above into the terminal.

## Notes

- All data is hard-coded in Java. The program uses no files or database.
- Anything you add while it runs is lost when you exit.

## License

MIT License. See [LICENSE](LICENSE).
