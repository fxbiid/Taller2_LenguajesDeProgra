package taller

import scala.quoted.*

object Constante:
  inline def calcularFijo(inline texto: String): BigInt = ${expandir('texto)}

  private def expandir(texto: scala.quoted.Expr[String])(using Quotes): scala.quoted.Expr[BigInt] =
    val entrada = texto.valueOrAbort
    AritmeticaParser.analizar(entrada).flatMap(_.evaluar) match
      case Left(motivo) => quotes.reflect.report.errorAndAbort(motivo, texto)
      case Right(n) =>
        val cifras = scala.quoted.Expr(n.toString)
        '{ BigInt($cifras) }
