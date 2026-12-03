# Scientific Calculator — Java

A Java Swing desktop calculator for arithmetic, scientific functions, algebra and geometry. No external dependencies. Requires a JDK, Java 17 or newer.

## Run

```sh
java Calculator.java
```

Or compile and run:

```sh
mkdir -p out
javac -d out Calculator.java
java -cp out Calculator
```

## Features

- Expressions with parentheses, standard precedence, right-associative powers and unary signs.
- sin, cos, tan, sqrt, log (base 10), ln, abs, pi and e. Degrees or radians.
- Linear and quadratic equations, including complex roots and degenerate equations.
- Circle, rectangle, triangle, right triangle, sphere and cylinder calculations.
- Calculation history, keyboard entry and input/domain error messages.

Examples: `sin(30)`, `sqrt(81)+2^3`, `2*(3+4)`, `1e-3`.
Use explicit multiplication: `2*pi`, not `2pi`. Percent divides the immediately preceding value by 100: `50%*200` equals 100.
Algebra uses coefficient fields, not arbitrary symbolic equations. Geometry assumes consistent units; area uses square units and volume cubic units. Results use floating-point arithmetic and 12 significant digits; this is not a symbolic algebra system or an official Casio product.

## Checks

```sh
java Calculator.java --test
```

The checks cover precedence, angle modes, domain errors, equations and geometry.
