package fix

import scala.meta._
import scala.meta.contrib._
import scalafix.v1._

class CatsMapN extends SyntacticRule("CatsMapN") {
  override def fix(implicit doc: SyntacticDocument): Patch = {
    doc.tree.collect {
      case t @ Term.ForYield.After_4_9_9(
            _,
            CatsMapN.SingleBlockOr(
              Term.Apply.After_4_6_0(
                function,
                Term.ArgClause(
                  body,
                  None
                )
              )
            )
          ) if t.enumsBlock.stats.size >= 2 =>
        val enums = t.enumsBlock.stats.collect {
          case Enumerator.Generator(
                Pat.Var(x: Term.Name),
                y
              ) =>
            (x, y)
        }
        val bodyValues = body.collect { case x: Term.Name => x }
        if (
          enums.tails.forall {
            case x :: xs =>
              xs.map(_._2)
                .forall(_.forall {
                  case Term.Name(n) =>
                    n != x._1.value
                  case _ =>
                    true
                })
            case _ =>
              true
          } &&
          (enums.lengthCompare(bodyValues.size) == 0) &&
          (enums.lengthCompare(t.enumsBlock.stats.size) == 0) &&
          (bodyValues.lengthCompare(body.size) == 0) &&
          enums.map(_._1).zip(bodyValues).forall { case (x1, x2) => x1.value == x2.value }
        ) {
          Seq(
            Patch.replaceTree(
              t,
              enums.map(_._2).mkString("(", ", ", s").mapN($function)")
            ),
            if (
              doc.tree.collect { case p: Pkg.Body =>
                p.stats.collect {
                  case Import(
                        Importer(
                          Term.Select(
                            Term.Select(
                              Term.Name("cats"),
                              Term.Name("syntax")
                            ),
                            Term.Name("all")
                          ),
                          Importee.Wildcard() :: Nil
                        ) :: Nil
                      ) =>
                    ()
                }
              }.flatten.isEmpty
            ) {
              Patch.addGlobalImport(importer"cats.syntax.apply._")
            } else {
              Patch.empty
            }
          ).asPatch
        } else {
          Patch.empty
        }
    }.asPatch
  }
}

object CatsMapN {
  private object SingleBlockOr {
    def unapply(value: Term): Option[Stat] = PartialFunction.condOpt(value) {
      case Term.Block(x :: Nil) => x
      case x => x
    }
  }
}
