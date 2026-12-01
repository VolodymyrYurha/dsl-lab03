package ch.usi.si.maise.edsl.assignment_03

import model.*
import model.CommandModel.*

object CommandDSL:

  // Implement the DSL below.

  case class Executable(name: String):
    def apply(arguments: Argument*): Command =
      Command(name, arguments.toList)

  def cmd(name: String): Executable = Executable(name)

  given Conversion[String, Argument] =
    (value: String) => Positional(value)

  given [A](using Numeric[A]): Conversion[A, Argument] =
    (value: A) => Positional(value.toString)

  extension (name: String)
    def unary_- : ShortFlag = ShortFlag(name)

  def --(name: String): LongFlag = LongFlag(name)

  extension (flag: Flag)
    def :=[A](value: A)(using Numeric[A]): OptionWithValue =
      OptionWithValue(flag, value.toString)

    def :=(value: String): OptionWithValue = OptionWithValue(flag, value)

end CommandDSL

@main def exercise1() =
  // DO NOT touch this
  import CommandDSL.{given, *}

  // Uncomment the lines below.

  // the first word of a command, to be reused.
  val git = cmd("git")

  // a command with no arguments, equivalent to: git
  val noArguments = git()
  println(noArguments)

  /** A command with a positional argument and a flag, equivalent to:
    * git status -s
    */
  val status = git("status", -"s")
  println(status)

  val status2 = git("status", -"s", --("long_par"))
  println(status2)

  /** A more complex example, equivalent to:
    * git log --oneline -n 3 --author neo
    */
  val log = git(
    "log",
    --("oneline"),
    -"n" := 3,
    --("author") := "neo"
  )
  println(log)

  // An option can take a numeric value: head -c 16 README.md
  val head = cmd("head")(-"c" := 16, "README.md")
  println(head)

  // Numbers can also be positional arguments: seq 1 0.5 3
  val sequence = cmd("seq")(1, 0.5, 3)
  println(sequence)

  /** The executable does not need to be named first: java -version */
  val javaVersion = cmd("java")(-"version")
  println(javaVersion)

end exercise1
