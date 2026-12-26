package fix

import scala.meta.Tree
import scala.meta.Type
import scala.meta.XtensionTreeTraversalOps
import scala.meta.tokens.Token
import scalafix.Patch
import scalafix.v1.SyntacticDocument
import scalafix.v1.SyntacticRule

class WildcardType extends SyntacticRule("WildcardType") {
  override def fix(implicit doc: SyntacticDocument): Patch = {
    var patch = Patch.empty
    val replace: Tree => Unit = {
      // in Scala 3, `_` in the bounds of a wildcard can be a `Type.AnonymousParam`
      case t @ (_: Type.Wildcard | _: Type.AnonymousParam) =>
        t.tokens.headOrNull match {
          case x: Token.Underscore => patch += Patch.replaceToken(x, "?")
          case _ =>
        }
      case _ =>
    }
    val visit: Tree => Boolean = {
      case t: Type.Wildcard =>
        t.bfs(replace)
        false
      case _ => true
    }
    doc.tree.bfsIf(visit)
    patch
  }
}
