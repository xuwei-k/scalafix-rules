package fix

import cats.syntax.all._

object CatsTupledTest2 {
  def f1(x1: List[Int], x2: List[String]): List[(Int, String)] = {
    (x1, x2).tupled
  }
}
