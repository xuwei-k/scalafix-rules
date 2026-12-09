/*
rule = VarargSplices
 */
package fix

// format: off
object VarargSplicesTest {
  def f1[A](xs: List[A]): Vector[A] = Vector(xs: _*) // assert: VarargSplices
  def f2[A](xs: List[A]): Vector[A] = Vector(xs:_*) // assert: VarargSplices
  def f3[A](xs: List[A]): Vector[A] = Vector(xs:_* ) // assert: VarargSplices
  def f4[A](xs: List[A]): Vector[A] = Vector(xs ::: xs : _*) // assert: VarargSplices

  def g1[A](xs: List[A]): Vector[A] = Vector(xs*)
}
