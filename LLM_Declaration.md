# Declaration on the Use of LLMs - Assignment 03

Fill in this file and include it in your submission, **even if you did not
use any LLM**. See the "Policy for the use of LLMs" section of the assignment
description. Undeclared or unjustified use of AI assistants is considered
plagiarism.

## Group

| Name      | Surname | USI email     |
| --------- | ------- | ------------- |
| Ruşen Ali | Yılmaz  | yilmar@usi.ch |
| Volodymyr | Yurha   | yurhav@usi.ch |

## Did you use an LLM?

- [ ] No, we did not use any LLM for this assignment (you can skip the rest of
      this file, but sign the acknowledgement at the end).
- [x] Yes, we used one or more LLMs (fill in all the sections below).

## Which LLMs

List every tool you used, with the model when you know it (e.g., GitHub
Copilot with GPT-6-luna in VS Code, Claude Sonnet 5.5 in the Claude app,
ChatGPT with GPT-6-luna).

| Tool   | Model       | Used by (student) |
| ------ | ----------- | ----------------- |
| Codex  | GPT Sol 6.1 | Ruşen Ali Yılmaz  |
| Claude | Opus 5.5    | Yurha Volodymyr   |

## How you used them

For each exercise, describe what you asked and what you did with the
answer (e.g., explaining a compiler error, explaining how an expression
is parsed, suggesting a method that you then modified, autocompletion while
typing, generating additional examples). Write "Not used" if you did not use an
LLM for that exercise.

### Exercise 1 - A DSL for commands

### Exercise 2 - Paths and Processes

### Exercise 3 - Assertions on Processes

### Exercise 4 - Bonus

### Other (examples, documentation, ...)

Ruşen Ali Yılmaz: I had trouble understanding the assignment at first, for which I used GPT 6.1. I've attached the interraction as interraction 1.
Ruşen Ali Yılmaz: I've also used GPT 6.1 Sol during excersize1 with the "--()" operator as I had trouble understanding why we needed the parantheses.

Volodymyr: I asked Claude for a step-by-step plan for this lab, and structure parts by complexity. Also for explanations of apply, prefix operators (unary\_-) and given conversions etc. I wrote the code myself and asked Claude to check it and explain the compiler errors (e.g., Argument being a trait, the missing "=" in the unary method). Also I used Claude for a precedence/associativity summary, mock oral-exam questions and fixing VS Code/Metals and sbt setup issues.

## Interactions (optional)

Interraction 1:
Ruşen Ali: "What is this assignment, can you explain thoroughly please?"
Codex: "Assignment 03 is about designing Scala APIs that read like the task they describe. You build three small itnernal domain-specific languages, or DSLs. The first describes a terminal command, the second configures and runs it, and the third checks what happened. The course template supplied the model classes, the process runner, the assertion executor. Your job is to make the required Scala expressions build and use these objects." Then the AI went on to explain excersises one by one, here is Exercise 1, I've omitted the rest so its not too long.
"Exercise 1 — Describe a command · 20 points
Suppose you want to represent this terminal command:
git log --oneline -n 3 --author neo
The assignment wants you to be able to write it in Scala like this:
val git = cmd("git")
val log = git("log", --("oneline"), -"n" := 3, --("author") := "neo")
cmd("git") gives you a reusable way to construct Git commands. Calling git(...) builds a Command containing the executable name and the ordered arguments.
Scala expression What it represents
"log" A positional argument
-"s" A flag with one dash
--("oneline") A flag with two dashes
-"n" := 3 A flag followed by a value
git() A command with zero arguments

    At this stage, log is a value you can inspect or print. Building it launches no process. The Scala lesson is that ordinary methods can look like custom syntax. For example, -"n" := 3 first applies the unary - method to build a short flag, then calls := on that flag with 3."

You may share the interactions with the LLM, e.g., as links to the
conversations, or as exported files in an `llm-interactions/` folder.

## Acknowledgement

By writing our names below, we declare that:

- the information in this file is complete and correct;
- we did not feed the assignment description, a lecture document, or a
  repository in its entirety to an LLM to obtain a complete solution;
- we take full ownership of the submitted solution, and we are able to
  explain and motivate every part of it during the discussion.

Names:
