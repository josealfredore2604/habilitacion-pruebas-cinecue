# Casos de prueba de la calculadora

Nombre:

El esperado sale de las reglas del README, calculado a mano. No lo copie de lo que devuelve el sistema.

| ID | Sala | Cantidad | Edad | Día | Preferencial | Qué prueba | Esperado | Cálculo |
|---|---|---|---|---|---|---|---|---|
| C1 | DOS_D | 2 | 30 | THURSDAY | false | Caso sin descuentos | 24000 | 12.000 x 2 = 24.000 |
| C2 | VIP | 3 | 70 | TUESDAY | false | Adulto mayor | 45000 | 25.000 - 40% = 15.000; 15.000 x 3 = 45.000 |
| C3 | TRES_D | 2 | 11 | FRIDAY | false | | | |
| C4 | TRES_D | 2 | 60 | FRIDAY | false | | | |
| C5 | DOS_D | 4 | 30 | WEDNESDAY | false | | | |
| C6 | VIP | 1 | 8 | SATURDAY | true | | | |
| C7 | | | | | | Borde de R5: menor cantidad con 1 cortesía | | |
| C8 | | | | | | Borde de R5: menor cantidad con 2 cortesías | | |
| C9 | | | | | | Miércoles, descuento por edad y silla preferencial | | |
