/*
rule = CatsMapN
 */
package fix

trait CatsMapNTest[A] {
  def g: (Int, Int) => A

  def f1(x1: List[Int], x2: List[Int]): List[A] = {
    for {
      a1 <- x1
      a2 <- x2
    } yield g(a1, a2)
  }

  def f2(x1: List[Int], x2: List[Int]): List[A] = {
    for {
      a1 <- x1
      a2 <- x2
    } yield g(a2, a1)
  }

  def f3(x1: List[Int], x2: List[Int]): List[A] = {
    for {
      a1 <- x1
      if a1 == 2
      a2 <- x2
    } yield g(a1, a2)
  }

  def f4(x1: List[Int], x2: List[Int]): List[A] = {
    for {
      a1 <- x1
      a2 <- x2
    } yield {
      println((a1, a2))
      g(a1, a2)
    }
  }

  def f5(x1: List[Int], x2: List[Int]): List[A] = {
    for {
      a1 <- x1
      a2 <- x2
    } yield {
      g(a1, a2)
    }
  }

  def f6(x1: List[Int], x2: List[Int]): List[A] = {
    for {
      a1 <- x1
      a2 <- x2.map(_ + a1)
    } yield g(a1, a2)
  }

  def f7(x1: List[Int], n: Int => Int): List[Int] =
    for {
      a1 <- x1
    } yield n(a1)
}
