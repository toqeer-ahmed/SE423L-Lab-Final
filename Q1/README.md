# Online Examination System

A Java 17 Maven application that accepts student submissions and scores multiple-choice answers. The evaluator uses the exam's answer key. It is a deterministic demonstration and does not use a trained AI model.

## Run

From the project root in PowerShell, set up Java and Maven if needed.

```powershell
$env:JAVA_HOME = 'C:\Program Files\Java\jdk-17'
$env:MAVEN_HOME = (Resolve-Path '.tools\apache-maven-3.9.9').Path
$env:Path = "$env:JAVA_HOME\bin;$env:MAVEN_HOME\bin;$env:Path"
Set-Location Q1
mvn.cmd verify
java -cp target/classes local.exam.Main
```

On a machine with Java 17 and Maven already installed, run `mvn verify` from Q1. The first build downloads dependencies.

## How it works

- StudentService and ExaminationService look up registered students and exams.
- SubmissionService checks deadlines and uses a lock to accept each student/exam pair once.
- A blocking queue connects submission producers to a consumer. The consumer dispatches work to a fixed thread pool.
- CompletableFuture carries each result or evaluation error back to the caller.
- ResultService uses ScoreCalculator through the AnswerEvaluator interface. Another evaluator can be supplied without changing the queue.

The demo submits six answers and rejects a duplicate. Worker names show which pool threads handled the results. Scheduling and output order can vary.

## Verification

See [verification notes](docs/verification.md) for the local test results and the TDD example. Checkstyle runs during `verify`. The repository workflow is at `../.github/workflows/q1.yml`.

The GitHub repository link and a successful hosted pipeline screenshot require a GitHub repository and an actual workflow run. Neither has been created here.

This is an in-memory teaching example. Accepted submission IDs are retained for the lifetime of the service.
