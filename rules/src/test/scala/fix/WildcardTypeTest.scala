package fix

import org.scalatest.funsuite.AnyFunSuite
import scala.meta.inputs.Input
import scalafix.internal.config.ScalaVersion
import scalafix.internal.patch.PatchInternals
import scalafix.v1.SyntacticDocument

class WildcardTypeTest extends AnyFunSuite {
  private def fixed(code: String, scalaVersion: ScalaVersion): String = {
    val x = new WildcardType
    val in = SyntacticDocument.fromInput(Input.String(code), scalaVersion)
    PatchInternals.syntactic(Map(x.name -> x.fix(in)), in, suppress = false).fixed
  }

  private def check(tpe: String)(scala2: String, scala3: String): Unit = test(tpe) {
    assert(fixed(s"trait A { type T = $tpe }", ScalaVersion.scala2) == s"trait A { type T = $scala2 }")
    assert(fixed(s"trait A { type T = $tpe }", ScalaVersion.scala3) == s"trait A { type T = $scala3 }")
  }

  private def checkScala3(code: String)(expected: String): Unit = test(code) {
    assert(fixed(code, ScalaVersion.scala3) == expected)
  }

  check("List[List[_]]")(
    scala2 = "List[List[?]]",
    scala3 = "List[List[_]]",
  )

  check("List[? <: List[_]]")(
    scala2 = "List[? <: List[??]]",
    scala3 = "List[? <: List[?]]",
  )

  check("List[_ <: List[_]]")(
    scala2 = "List[? <: List[?]]",
    scala3 = "List[? <: List[_]]",
  )

  check("List[? >: List[_] <: Seq[_]]")(
    scala2 = "List[? >: List[??] <: Seq[?]]",
    scala3 = "List[? >: List[?] <: Seq[_]]",
  )

  check("List[? <: Map[_, _]]")(
    scala2 = "List[? <: Map[??, ?]]",
    scala3 = "List[? <: Map[?, _]]",
  )

  check("Map[_ <: List[_], ? <: Set[_]]")(
    scala2 = "Map[? <: List[?], ? <: Set[??]]",
    scala3 = "Map[? <: List[_], ? <: Set[?]]",
  )

  check("List[? <: List[? <: List[_]]]")(
    scala2 = "List[? <: List[? <: List[???]]]",
    scala3 = "List[? <: List[? <: List[??]]]",
  )

  check("List[? <: (List[_] => Set[_])]")(
    scala2 = "List[? <: (List[??] => Set[?])]",
    scala3 = "List[? <: (List[?] => Set[_])]",
  )

  check("List[? <: { type A[_]; def x: List[_] }]")(
    scala2 = "List[? <: { type A[?]; def x: List[?] }]",
    scala3 = "List[? <: { type A[?]; def x: List[_] }]",
  )

  checkScala3("type T[F[_[_]]] = List[? <: F[Either[Int, *]]]")(
    "type T[F[_[_]]] = List[? <: F[Either[Int, *]]]"
  )

  checkScala3("type T[A] = A match { case List[? <: Map[_, _]] => Int }")(
    "type T[A] = A match { case List[? <: Map[?, _]] => Int }"
  )

  checkScala3("def f(x: Any) = x match { case _: List[? <: List[_]] => 1 }")(
    "def f(x: Any) = x match { case _: List[? <: List[??]] => 1 }"
  )
}
