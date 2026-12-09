package fix

import scala.meta._
import scalafix.lint.LintSeverity
import scalafix.v1._

class VarargSplices extends SyntacticRule("VarargSplices") {
  override def fix(implicit doc: SyntacticDocument): Patch = {
    val size = 2
    doc.tree.collect { case t: Term.Repeated =>
      PartialFunction
        .condOpt(
          (
            t.tokens.takeRight(size),
            t.tokens.dropRight(size).dropRightWhile(_.is[Token.Whitespace]).lastOption
          )
        ) { case (Seq(x1: Token.Underscore, x2 @ Token.Ident("*")), Some(_: Token.Colon)) =>
          Patch.lint(
            Diagnostic(
              id = "",
              message = "https://docs.scala-lang.org/scala3/reference/changed-features/vararg-splices.html",
              position = Position.Range.exclusive(doc.input, x1.start, x2.end),
              severity = LintSeverity.Warning
            )
          )
        }
        .asPatch
    }.asPatch
  }
}
