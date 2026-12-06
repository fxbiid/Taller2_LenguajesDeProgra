package taller

import AritmeticaParser.*
import Sintaxis.*
import scala.compiletime.testing.typeChecks

object Pruebas:
  private var total = 0

  private def probar(nombre: String)(condicion: => Boolean): Unit =
    if !condicion then throw new AssertionError(nombre)
    total += 1
    println(s"OK  $nombre")

  def main(args: Array[String]): Unit =
    val validas = List(
      "0" -> "0", "12 + 9" -> "21", "2 - 7" -> "-5",
      "2 + 3 * 4" -> "14", "(2 + 3) * 4" -> "20",
      "10 - 3 - 2" -> "5", "24 / 4 / 2" -> "3",
      "7 / 2" -> "3", "-7 / 2" -> "-3", "3 * -2" -> "-6",
      "-(2 + 3)" -> "-5", "1--2" -> "3",
      "  12  +  3   " -> "15", "((2))" -> "2",
      "99999999999999999999 + 1" -> "100000000000000000000"
    )
    validas.foreach { case (s, valor) =>
      probar(s)(s.calcular == Right(BigInt(valor)))
    }
    List("", "   ", "2 +", "2 ** 3", "(3 + 1", "3)", "()", "12 34",
         "2a", "3.5", "2(3)", "+2").foreach { s =>
      probar(s"Rechazo de '$s'")(analizar(s).isLeft)
    }
    probar("Posición del operando ausente")("2 +".calcular.left.exists(_.startsWith("Posición 4:")))
    probar("División directa")("1/0".calcular == Left("División por cero"))
    probar("Divisor calculado")(analizar("8/(3-3)").isRight && "8/(3-3)".calcular == Left("División por cero"))
    probar("Propagación")("5 + 3 * (4 / 0)".calcular == Left("División por cero"))
    probar("Árbol de precedencia")(analizar("2+3*4") == Right(2.expr + 3.expr * 4))
    probar("Árbol de resta")(analizar("10-3-2") == Right((10.expr - 3) - 2))
    probar("32 niveles")((("(" * 32) + "1" + (")" * 32)).calcular == Right(BigInt(1)))
    probar("33 niveles")((("-" * 33) + "1").calcular.isLeft)
    probar("512 caracteres")(((" " * 511) + "7").calcular == Right(BigInt(7)))
    probar("513 caracteres")(((" " * 512) + "7").calcular.isLeft)
    probar("Macro y cálculo dinámico")("6*7".calcular == Right(Constante.calcularFijo("6*7")))
    probar("Expr por Int")(typeChecks("import taller.Sintaxis.*; 2.expr * 3"))
    probar("Expr por Expr")(typeChecks("import taller.Sintaxis.*; 2.expr * 3.expr"))
    probar("Sin instancia para String")(!typeChecks("""import taller.Sintaxis.*; 2.expr * "3" """))
    probar("Sin instancia para Boolean")(!typeChecks("import taller.Sintaxis.*; 2.expr * true"))
    probar("Sin instancia para Double")(!typeChecks("import taller.Sintaxis.*; 2.expr * 3.5"))
    probar("Método inexistente")(!typeChecks("taller.Expr.Numero(BigInt(2)).desconocido"))
    probar("Literal incompleto")(!typeChecks("""taller.Constante.calcularFijo("2 +")"""))
    probar("División inválida en macro")(!typeChecks("""taller.Constante.calcularFijo("1/0")"""))
    println(s"$total pruebas aprobadas")
