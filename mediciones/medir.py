"""Mide la compilación del mismo árbol con constructores y con extensiones."""
from pathlib import Path
from statistics import median
from tempfile import TemporaryDirectory
from time import perf_counter
import csv
import os
import subprocess
import sys

raiz = Path(__file__).resolve().parents[1]
lib = Path(sys.argv[1]).resolve() / "lib"
jars = [str(j) for j in sorted(lib.glob("*.jar"))]
if not jars:
    sys.exit("Indique la carpeta scala3-3.3.6 que contiene lib.")
java = os.environ.get("JAVA_CMD", "java")
cp = os.pathsep.join(jars)


def compilar(fuente, salida, clases):
    orden = [java, "-cp", cp, "dotty.tools.dotc.Main", "-encoding", "UTF-8",
             "-classpath", os.pathsep.join([cp, str(clases)]), "-d", str(salida), str(fuente)]
    inicio = perf_counter()
    subprocess.run(orden, check=True)
    return round((perf_counter() - inicio) * 1000)


with TemporaryDirectory() as carpeta:
    base = Path(carpeta)
    compilar(raiz / "src/Expresion.scala", base, base)
    fuentes = {
        "directa": "Expr.Suma(Expr.Numero(2), Expr.Producto(Expr.Numero(3), Expr.Numero(4)))",
        "extension": "2.expr + 3.expr * 4.expr"
    }
    archivo = base / "Ejemplo.scala"
    datos = []
    for ronda in range(6):
        for modo in (list(fuentes) if ronda % 2 == 0 else list(reversed(fuentes))):
            codigo = "package taller\nimport Sintaxis.*\nobject Ejemplo:\n"
            codigo += "".join(f"  def e{i}: Expr = {fuentes[modo]}\n" for i in range(100))
            archivo.write_text(codigo, encoding="utf-8")
            salida = base / f"{modo}{ronda}"
            salida.mkdir()
            ms = compilar(archivo, salida, base)
            print(ronda, modo, ms, "ms", flush=True)
            if ronda:
                datos.append((ronda, modo, ms))
    with (raiz / "mediciones/tiempos.csv").open("w", newline="") as f:
        csv.writer(f).writerows([("ronda", "variante", "ms"), *datos])
    for modo in fuentes:
        print(modo, "mediana", median(t for _, m, t in datos if m == modo), "ms")
