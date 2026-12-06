# Taller 2 de Lenguajes de Programación

**Fabian Diaz Navarrete, Martin Trujillo Guzman e Itzel Acuña**

Ejemplo 4.1.5 de la guía. El analizador construye un árbol de sintaxis abstracta (AST) y evalúa expresiones aritméticas con enteros. Se implementó un combinador propio para manejar las cadenas de operadores del mismo nivel.

## Ejecución

Abrir la carpeta raíz del proyecto en WebStorm y usar la terminal integrada. Se necesita Java 17 y [Scala CLI](https://scala-cli.virtuslab.org/install/). La primera ejecución descarga Scala 3.3.6.

```sh
scala-cli run src --main-class taller.Principal
scala-cli run src --main-class taller.Principal -- "(2 + 3) * 4"
scala-cli run src pruebas --main-class taller.Pruebas
```

El primer comando muestra los ejemplos. El segundo imprime el árbol y el resultado de una expresión propia. El último ejecuta las pruebas y termina con error si falla alguna.

### Alternativa con la distribución de Scala 3.3.6 en Windows

Descargar [Scala 3.3.6](https://github.com/scala/scala3/releases/download/3.3.6/scala3-3.3.6.zip), descomprimir y ajustar la ruta de la primera línea si corresponde. Ejecutar en PowerShell con Java 17 en el PATH.

```powershell
$scala = "$HOME\Downloads\scala3-3.3.6"
New-Item -ItemType Directory -Force out | Out-Null
$archivos = (Get-ChildItem src,pruebas -Filter *.scala).FullName
& "$scala\bin\scalac.bat" -encoding UTF-8 -d out @archivos
java -cp "out;$scala\lib\*" taller.Principal "2 + 3 * 4"
java -cp "out;$scala\lib\*" taller.Pruebas
```

## Ejemplos

| Entrada | Resultado |
| --- | --- |
| `2 + 3 * 4` | 14 |
| `(2 + 3) * 4` | 20 |
| `10 - 3 - 2` | 5 |
| `-7 / 2` | -3 |
| `2 +` | Falta el operando en la posición 4 |
| `8 / (3 - 3)` | División por cero |

Se permite un máximo de 512 caracteres y 32 niveles entre paréntesis y negaciones. La división entera trunca hacia cero. Las posiciones comienzan en 1.

## Organización

- `src/Expresion.scala` define el árbol, su evaluación, los operadores y las instancias de Operando.
- `src/AritmeticaParser.scala` contiene el lector, el combinador cadena y la extensión calcular.
- `src/Constante.scala` evalúa literales en compilación.
- `src/Principal.scala` muestra la ejecución por consola.
- `pruebas/Pruebas.scala` comprueba valores, árboles, diagnósticos y tipos.

## Medición

Con Python 3 y el directorio de Scala descomprimido, ejecutar `python mediciones/medir.py RUTA_A_SCALA`. La ruta debe contener la carpeta lib. El script compila primero el modelo y luego compara dos archivos de 100 métodos cada uno. Se descarta la ronda inicial y se alterna el orden de las variantes en las cinco rondas siguientes. El CSV se guarda en mediciones/tiempos.csv.

También se puede consultar la [ejecución en GitHub Actions](https://github.com/fxbiid/Taller2_LenguajesDeProgra/actions/runs/47706557706).
