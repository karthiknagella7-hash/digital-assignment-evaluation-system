# DAES Java source code snippets

This prototype demonstrates the upload and grading rules from the Digital Assignment Evaluation System (DAES) Software Requirements Specification.

- **Upload validation (FR05–FR06):** Checks enrolment, assignment status, file extension, and size. A receipt time exactly at the deadline is on time. Later uploads are accepted only when the assignment is open and late uploads are allowed.
- **Marks validation (FR08):** Accepts marks from zero through the assignment maximum. For a 20-mark assignment, the demo rejects 21 and accepts 18 as a valid draft score.

## Run the demo

From this folder, run the following with Java 17 or newer. No external dependencies are needed.

```sh
java DaesPrototype.java
```

The demo uses sample data. It checks the filename extension and file size supplied to it. It does not authenticate users, inspect or store uploaded files, write submission records, publish grades, or expose an HTTP API. The full application would confirm submission only after saving the file and its record.

Java is used for this standalone prototype. The SRS proposes Django and PostgreSQL for a full implementation.
