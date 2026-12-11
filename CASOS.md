# Diseño de casos de prueba

Nombre:

## Clases de equivalencia

Agregue las filas que necesite.

| Variable | Clase | Válida o inválida | Rango | Valor representativo |
|---|---|---|---|---|
| edad | | | | |
| edad | | | | |
| cantidad | | | | |
| cantidad | | | | |

## Valores límite

| Variable | Borde | Valores a probar |
|---|---|---|
| edad | | |
| cantidad | | |

## Casos de prueba

El esperado sale de las reglas del README, calculado a mano. No lo copie de lo que devuelve el sistema.

| ID | Sala | Cantidad | Edad | Día | Preferencial | Qué cubre | Esperado | Cálculo |
|---|---|---|---|---|---|---|---|---|
| C1 | DOS_D | 2 | 30 | THURSDAY | false | Edad y cantidad en clases del medio, sin descuentos | 24000 | 12.000 x 2 = 24.000 |
| C2 | VIP | 3 | 70 | TUESDAY | false | Adulto mayor con un valor del medio | 45000 | 25.000 - 40% = 15.000; 15.000 x 3 = 45.000 |
| C3 | TRES_D | 2 | 11 | FRIDAY | false | | | |
| C4 | TRES_D | 2 | 12 | FRIDAY | false | | | |
| C5 | TRES_D | 2 | 59 | FRIDAY | false | | | |
| C6 | TRES_D | 2 | 60 | FRIDAY | false | | | |
| C7 | DOS_D | 1 | 30 | FRIDAY | false | | | |
| C8 | DOS_D | 4 | 30 | WEDNESDAY | false | | | |
| C9 | DOS_D | 5 | 30 | FRIDAY | false | | | |
| C10 | DOS_D | 10 | 30 | FRIDAY | true | | | |
