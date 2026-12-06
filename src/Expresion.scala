//> using scala "3.3.6"
package taller

enum Expr:
  case Numero(valor: BigInt)
  case Negativo(hijo: Expr)
  case Suma(izq: Expr, der: Expr)
  case Resta(izq: Expr, der: Expr)
  case Producto(izq: Expr, der: Expr)
  case Division(izq: Expr, der: Expr)

  def evaluar: Either[String, BigInt] = this match
    case Numero(n)    => Right(n)
    case Negativo(e)  => e.evaluar.map(n => -n)
    case Suma(a,b)    => combinar(a,b)(_ + _)
    case Resta(a,b)   => combinar(a,b)(_ - _)
    case Producto(a,b) => combinar(a,b)(_ * _)
    case Division(a,b) =>
      for
        x <- a.evaluar
        y <- b.evaluar
        r <- Either.cond(y != 0, x / y, "División por cero")
      yield r

  private def combinar(a: Expr, b: Expr)(f: (BigInt, BigInt) => BigInt): Either[String, BigInt] =
    for
      x <- a.evaluar
      y <- b.evaluar
    yield f(x, y)

// Solo se admiten operandos con una conversión definida hacia el árbol.
trait Operando[A]:
  def arbol(valor: A): Expr

object Operando:
  given deEntero: Operando[Int] with
    def arbol(valor: Int): Expr = Expr.Numero(BigInt(valor))

  given deExpr: Operando[Expr] with
    def arbol(valor: Expr): Expr = valor

object Sintaxis:
  extension (izq: Expr)
    def +[A](der: A)(using op: Operando[A]): Expr = Expr.Suma(izq, op.arbol(der))
    def -[A](der: A)(using op: Operando[A]): Expr = Expr.Resta(izq, op.arbol(der))
    def *[A](der: A)(using op: Operando[A]): Expr = Expr.Producto(izq, op.arbol(der))
    def /[A](der: A)(using op: Operando[A]): Expr = Expr.Division(izq, op.arbol(der))

  extension (n: Int)
    def expr: Expr = Expr.Numero(BigInt(n))
