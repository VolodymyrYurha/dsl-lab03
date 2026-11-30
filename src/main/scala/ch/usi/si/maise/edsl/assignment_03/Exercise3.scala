package ch.usi.si.maise.edsl.assignment_03

import scala.Conversion.into
import scala.concurrent.Future
import model.ProcessModel.*
import model.AssertionModel.*
import model.AssertionExecutor

trait ProcessAssertionDSL extends AssertionExecutor:

  // Do not touch this import
  import model.AsyncContext.*

  // Write your DSL below

  object exitStatus:
    def ==(status: Int): ResultPredicate = compare(Comparison.EqualTo, status)
    def <(status: Int): ResultPredicate = compare(Comparison.LessThan, status)
    def <=(status: Int): ResultPredicate =
      compare(Comparison.LessThanOrEqualTo, status)
    def >(status: Int): ResultPredicate = compare(Comparison.GreaterThan, status)
    def >=(status: Int): ResultPredicate =
      compare(Comparison.GreaterThanOrEqualTo, status)

    private def compare(comparison: Comparison, status: Int): ResultPredicate =
      ResultHasExitStatusPredicate(comparison, status)
  end exitStatus

  sealed trait OutputText:
    protected def predicate(matcher: TextMatcher): ResultPredicate

    def ==(text: String): ResultPredicate = predicate(TextEqualsTo(text))

    infix def containing(fragment: String): ResultPredicate =
      predicate(TextContains(fragment))
  end OutputText

  object stdout extends OutputText:
    protected def predicate(matcher: TextMatcher): ResultPredicate =
      ResultHasStandardOutputPredicate(matcher)

  object stderr extends OutputText:
    protected def predicate(matcher: TextMatcher): ResultPredicate =
      ResultHasStandardErrorPredicate(matcher)

  extension (left: ResultPredicate)
    def &(right: ResultPredicate): ResultPredicate = left && right
    def |(right: ResultPredicate): ResultPredicate = left || right

  extension (subject: String)
    infix def should(expectedBehavior: String): AssertionDescription =
      AssertionDescription(subject, expectedBehavior)

  extension (description: AssertionDescription)
    def +=(assertion: ExecutableAssertion): Unit =
      namedAssertions =
        namedAssertions :+ AssertionWithDescription(description, assertion)

  def eventually(process: => into[Future[ProcessResult]]): ProcessUnderTest =
    ProcessUnderTest(() => process)

  sealed trait ExitKeyword
  object exit extends ExitKeyword

  sealed trait FailKeyword
  object fail extends FailKeyword

  case class ProcessUnderTest(process: () => Future[ProcessResult]):
    infix def should(keyword: ExitKeyword): ExitExpectation =
      ExitExpectation(process)

    infix def should(keyword: FailKeyword): ExecutableAssertion =
      ProcessWillFailAssertion(process)
  end ProcessUnderTest

  case class ExitExpectation(process: () => Future[ProcessResult]):
    infix def `with`(predicate: ResultPredicate): ExecutableAssertion =
      ProcessExitsWithResultPredicateAssertion(process, predicate)

    infix def `with`(output: OutputText): OutputExpectation =
      OutputExpectation(process, output)
  end ExitExpectation

  case class OutputExpectation(
      process: () => Future[ProcessResult],
      output: OutputText
  ):
    infix def containing(fragment: String): ExecutableAssertion =
      ProcessExitsWithResultPredicateAssertion(
        process,
        output containing fragment
      )
  end OutputExpectation

end ProcessAssertionDSL

class Exercise3_Example extends ProcessAssertionDSL:

  // Do not touch this
  import CommandDSL.{given, *}
  import ProcessDSL.{given, *}
  import model.AsyncContext.{given, *}

  // Exercise 3: exit/fail assertions
  // uncomment below

  val java = cmd("java")
  val git = cmd("git")

  "java -version" should "exit with 0" += eventually (
    java(-"version")
  ) should exit `with` exitStatus == 0

  "java --version" should "print on the standard output only" += eventually (
    java(--("version"))
  ) should exit `with` exitStatus == 0 & stderr == ""

  "hashing hello" should "print the id of the blob" += eventually (
    git("hash-object", --("stdin")) `with` stdin == "hello\n"
  ) should exit `with` stdout == "ce013625030ba8dba906f756967f9e9ca394464a"

  "the author identity" should "come from the environment" += eventually (
    git("var", "GIT_AUTHOR_IDENT") `with` env == (
      "GIT_AUTHOR_NAME" -> "Neo",
      "GIT_AUTHOR_EMAIL" -> "neo@nebuchadnezzar.org"
    )
  ) should exit `with` stdout containing "Neo <neo@nebuchadnezzar.org>"

  "git outside a repository" should "exit with 128 or 129" += eventually (
    git("rev-parse", --("show-toplevel")) `with` workdir == tmp and env == (
      "LC_ALL" -> "C"
    )
  ) should exit `with` exitStatus == 128 | exitStatus == 129 & (stderr containing "not a git repository")

  "an unknown git command" should "exit with an error and complain" += eventually (
    git("teleport")
  ) should exit `with` exitStatus > 0 & exitStatus < 128 & (stderr containing "is not a git command")

  "a program that does not exist" should "fail" += eventually (
    cmd("gti")("status")
  ) should fail

  "a command in a directory that does not exist" should "fail" += eventually (
    git("status", -"s") `with` workdir == root / "no" / "such" / "directory"
  ) should fail

  "an unknown git command" should "exit with a status between 1 and 127" += eventually (
    git("teleport")
  ) should exit `with` exitStatus >= 1 & exitStatus <= 127

  "hashing hello from the parent directory" should "print the same blob id" += eventually (
    git("hash-object", --("stdin")) `with` workdir == `..` and stdin == "hello\n"
  ) should exit `with` stdout == "ce013625030ba8dba906f756967f9e9ca394464a" | stdout == ""

  "a command in a missing folder of the home directory" should "fail" += eventually (
    git("status") `with` workdir == ~"no-such-edsl-folder"
  ) should fail

  "java -version (wrong expectation on purpose)" should "be reported as a failure" += eventually (
    java(-"version")
  ) should exit `with` exitStatus == 1

  // do ** NOT ** remove this
  run()
end Exercise3_Example

@main def exercise3 = Exercise3_Example()
