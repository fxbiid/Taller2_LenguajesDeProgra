package taller

import Sintaxis.*
import scala.util.control.NoStackTrace

object AritmeticaParser:
  private case class Fallo(detalle: String) extends Exception(detalle) with NoStackTrace

  def analizar(texto: String): Either[String, Expr] =
    if texto.length > 512 then Left("Máximo 512 caracteres")
    else
      try Right(new Lector(texto).leer())
      catch case Fallo(mensaje) => Left(mensaje)

  extension (texto: String)
    def calcular: Either[String, BigInt] = analizar(texto).flatMap(_.evaluar)

  private class Lector(texto: String):
    private var pos = 0

    private def error(motivo: String): Nothing =
      throw Fallo(s"Posición ${pos + 1}: $motivo")

    private def espacios(): Unit =
      while pos < texto.length && texto(pos).isWhitespace do pos += 1

    private def aceptar(c: Char): Boolean =
      espacios()
      if pos < texto.length && texto(pos) == c then
        pos += 1
        true
      else false

    def leer(): Expr =
      val arbol = expresion(0)
      espacios()
      if pos < texto.length then error(s"Símbolo inesperado '${texto(pos)}'")
      arbol

    // El acumulador conserva la asociación a la izquierda en restas y divisiones.
    private def cadena(siguiente: => Expr, operadores: String)
                      (unir: (Expr, Char, Expr) => Expr): Expr =
      var izq = siguiente
      espacios()
      while pos < texto.length && operadores.contains(texto(pos)) do
        val signo = texto(pos)
        pos += 1
        val der = siguiente
        izq = unir(izq, signo, der)
        espacios()
      izq

    private def expresion(nivel: Int): Expr =
      cadena(termino(nivel), "+-") { (a, op, b) =>
        if op == '+' then a + b else a - b
      }

    private def termino(nivel: Int): Expr =
      cadena(factor(nivel), "*/") { (a, op, b) =>
        if op == '*' then a * b else a / b
      }

    private def factor(nivel: Int): Expr =
      if nivel > 32 then error("Más de 32 niveles de anidación")
      if aceptar('-') then Expr.Negativo(factor(nivel + 1))
      else if aceptar('(') then
        val interior = expresion(nivel + 1)
        if !aceptar(')') then error("Falta ')'")
        interior
      else
        val inicio = pos
        while pos < texto.length && texto(pos) >= '0' && texto(pos) <= '9' do pos += 1
        if inicio == pos then error("Se esperaba un número, '-' o '('")
        Expr.Numero(BigInt(texto.substring(inicio, pos)))
