/*
rule = CatsTupled
 */
package fix

object CatsTupledTest {
  def f1(x1: List[Int], x2: List[String]): List[(Int, String)] = {
    for {
      a1 <- x1
      a2 <- x2
    } yield (a1, a2)
  }

  def f2(x1: List[Int], x2: List[Int]): List[(Int, Int)] = {
    for {
      a1 <- x1
      a2 <- x2
    } yield (a2, a1)
  }

  def f3(x1: List[Int], x2: List[Int]): List[(Int, Int)] = {
    for {
      a1 <- x1
      if a1 == 2
      a2 <- x2
    } yield (a1, a2)
  }

  def f4(x1: List[Int], x2: List[Int]): List[(Int, Int)] = {
    for {
      a1 <- x1
      a2 <- x2
    } yield {
      println((a1, a2))
      (a1, a2)
    }
  }

  def f5(x1: List[Int], x2: List[Int]): List[(Int, Int)] = {
    for {
      a1 <- x1
      a2 <- x2
    } yield {
      (a1, a2)
    }
  }

  def f6(x1: List[Int], x2: List[Int]): List[(Int, Int)] = {
    for {
      a1 <- x1
      a2 <- x2.map(_ + a1)
    } yield (a1, a2)
  }

  def f7(x1: List[Int]): List[Int] =
    for {
      a1 <- x1
    } yield a1
}
