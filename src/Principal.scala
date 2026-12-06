package taller

import AritmeticaParser.*
import Sintaxis.*
import Constante.calcularFijo

object Principal:
  def main(args: Array[String]): Unit =
    if args.isEmpty then
      val fijo = calcularFijo("2 + 3 * 4")
      val manual = 2.expr + 3.expr * 4
      println(s"Macro: $fijo")
      println(s"Operadores: ${manual.evaluar}")
      List("2 + 3 * 4", "(2 + 3) * 4", "10 - 3 - 2", "2 +", "8 / (3 - 3)").foreach(mostrar)
    else mostrar(args.mkString(" "))

  private def mostrar(texto: String): Unit =
    println(s"Entrada: $texto")
    analizar(texto) match
      case Left(motivo) => println(s"Error de sintaxis: $motivo")
      case Right(arbol) =>
        println(s"AST: $arbol")
        arbol.evaluar match
          case Left(motivo) => println(s"Error de evaluación: $motivo")
          case Right(n) => println(s"Resultado: $n")
