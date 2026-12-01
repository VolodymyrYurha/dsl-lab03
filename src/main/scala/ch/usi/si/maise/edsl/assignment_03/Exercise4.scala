package ch.usi.si.maise.edsl.assignment_03

import model.AssertionModel.*
import model.ProcessModel.ProcessResult

trait ProcessAssertionBonusDSL extends ProcessAssertionDSL:

  // Keep the last or-alternative separate so that a following and extends it.
  private case class Disjunction(prefix: ResultPredicate, last: ResultPredicate)
      extends ResultPredicate:
    val combined: ResultPredicate = prefix || last
    val fun: ProcessResult => Boolean = combined.fun
    val description: String = combined.description
    def failureMessage(result: ProcessResult): String =
      combined.failureMessage(result)

  extension (left: ResultPredicate)
    infix def and(right: ResultPredicate): ResultPredicate = left match
      case Disjunction(prefix, last) => Disjunction(prefix, last && right)
      case _ => left && right

    infix def or(right: ResultPredicate): ResultPredicate =
      Disjunction(left, right)

  // Plain left parentheses and a left-associated infix chain make the same
  // calls in Scala. grouped marks an entire predicate as one operand.
  def grouped(predicate: ResultPredicate): ResultPredicate = predicate match
    case disjunction: Disjunction => disjunction.combined
    case _ => predicate

  // Scala groups the alphabetic operators to the left of each new operand,
  // so an inline chain can continue after with has created the assertion.
  extension (assertion: ProcessExitsWithResultPredicateAssertion)
    infix def and(right: ResultPredicate): ProcessExitsWithResultPredicateAssertion =
      assertion.copy(resultPredicate = assertion.resultPredicate.and(right))

    infix def or(right: ResultPredicate): ProcessExitsWithResultPredicateAssertion =
      assertion.copy(resultPredicate = assertion.resultPredicate.or(right))

class Exercise4_Example extends ProcessAssertionBonusDSL:
  import CommandDSL.{given, *}
  import ProcessDSL.{given, *}

  val git = cmd("git")

  "git --version" should "satisfy the first alternative" += eventually (
    git(--("version"))
  ) should exit `with` exitStatus == 0 or exitStatus == 1 and (stderr containing "error")

  "git --version" should "satisfy both parts of the second alternative" += eventually (
    git(--("version"))
  ) should exit `with` exitStatus == 1 or exitStatus == 0 and (stdout containing "git version")

  "git --version" should "match the grouped alternatives and stdout" += eventually (
    git(--("version"))
  ) should exit `with` grouped(exitStatus == 0 or exitStatus == 1) and (stdout containing "git version")

  run()

@main def exercise4 = Exercise4_Example()
