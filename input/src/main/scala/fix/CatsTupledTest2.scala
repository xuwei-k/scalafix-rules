/*
rule = CatsTupled
 */
package fix

import cats.syntax.all._

object CatsTupledTest2 {
  def f1(x1: List[Int], x2: List[String]): List[(Int, String)] = {
    for {
      a1 <- x1
      a2 <- x2
    } yield (a1, a2)
  }
}
