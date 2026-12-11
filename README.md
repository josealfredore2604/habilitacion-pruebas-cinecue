# Habilitación: CineCUE

Asignatura: Pruebas de Software, Ingeniería de Software, V semestre

Fecha: ____ de diciembre de 2026

Duración: 2 horas

Nota: de 0.0 a 5.0

Usted recibe un sistema que ya funciona: el cálculo del valor de las boletas de un cine y el servicio que registra las ventas. Su trabajo es diseñar casos de prueba y escribir las pruebas. Es la misma estructura del preparcial, con otro sistema y otras reglas.

## Reglas

Habilitación individual: el uso de IA está prohibido por las reglas del curso.

- El trabajo es individual. No se permite compartir código ni recibir ayuda de otras personas.
- Está prohibido usar herramientas de IA: ChatGPT, Copilot, Claude, Gemini, Cursor, Codeium y extensiones del editor que completen código con IA. Desactívelas antes de empezar.
- Puede consultar la documentación oficial de JUnit, AssertJ y Mockito y el material del curso.
- No modifique el código del sistema (`src/main/`). La única excepción es la clase nueva de la parte 3, `CalculadoraPuntos.java`.
- No modifique `pom.xml`, `AGENTS.md`, `CLAUDE.md`, `GEMINI.md`, `.github/` ni `.cursor/`.
- No borre las pruebas guía que trae el proyecto.
- El docente revisa el historial de commits y habrá sustentación. Si no sustenta un punto, ese punto vale 0.

## Requisitos

- JDK 21. Verifíquelo con `java -version`: debe mostrar `21`.
- Git. Verifíquelo con `git --version`.

No necesita instalar Maven: el proyecto trae el Maven Wrapper (`mvnw` y `mvnw.cmd`).

## Cómo empezar

1. Abra el repositorio de la habilitación: https://github.com/josealfredore2604/habilitacion-pruebas-cinecue
2. Haga clic en "Use this template" y luego en "Create a new repository".
3. Póngale de nombre `habilitacion-pruebas-<apellido>-<nombre>`, por ejemplo `habilitacion-pruebas-gomez-ana`, y márquelo como público.
4. Clone su repositorio nuevo, no el del docente:

   ```bash
   git clone https://github.com/<su-usuario>/habilitacion-pruebas-<apellido>-<nombre>.git
   cd habilitacion-pruebas-<apellido>-<nombre>
   ```

5. Ejecute las pruebas una vez para ver que todo funciona (ver la sección siguiente).
6. Haga commits a medida que avanza y súbalos con `git push`.

## Cómo ejecutar las pruebas

Mac / Linux:

```bash
./mvnw test
./mvnw test -Dtest=CalculadoraBoletasTest
./mvnw test -Dtest=ServicioVentasTest
```

Windows (PowerShell):

```powershell
.\mvnw.cmd test
.\mvnw.cmd test "-Dtest=CalculadoraBoletasTest"
.\mvnw.cmd test "-Dtest=ServicioVentasTest"
```

La primera vez Maven descarga las dependencias y puede tardar unos minutos. Con el proyecto recién clonado deben pasar 2 pruebas.

## El sistema

CineCUE vende boletas de cine. El proyecto tiene dos partes:

- `CalculadoraBoletas`: calcula el total de una compra. No usa la fecha del día: el día de la semana entra como parámetro.
- `ServicioVentas`: registra una venta. Busca la función, calcula el total con la calculadora, cobra con la pasarela de pago, descuenta las sillas y envía la confirmación al correo.

```text
src/main/java/co/edu/cue/cinecue/
├── CalculadoraBoletas.java            Cálculo del total de una compra (reglas R1 a R6)
├── TipoSala.java                      DOS_D (2D), TRES_D (3D) y VIP
├── ServicioVentas.java                Registro de una venta
├── Funcion.java                       Una función: código, película, sala, fecha y sillas disponibles
├── Venta.java                         Lo que devuelve el servicio
├── RepositorioFunciones.java          Interfaz: buscar una función y descontar sillas
├── PasarelaPago.java                  Interfaz: cobrar un valor
├── Notificador.java                   Interfaz: enviar un mensaje a un correo
├── FuncionNoEncontradaException.java
└── VentaRechazadaException.java
```

### Reglas de la calculadora

El método es:

```java
long calcularTotal(TipoSala sala, int cantidad, int edad, DayOfWeek dia, boolean preferencial)
```

Todas las boletas de una compra son para espectadores de la misma edad. Si una familia lleva niños y adultos, hace una compra para cada grupo.

- R1. Precio base por boleta según la sala: 2D vale 12.000, 3D vale 16.000 y VIP vale 25.000.
- R2. Una compra tiene de 1 a 10 boletas.
- R3. La edad va de 0 a 120 años. Los menores de 12 años tienen 30% de descuento. Las personas de 60 años o más tienen 40% de descuento. De 12 a 59 años no hay descuento.
- R4. Los miércoles hay 20% de descuento adicional, que se aplica sobre el precio que queda después del descuento por edad.
- R5. Cortesías: por cada 5 boletas de la compra, una no se cobra. De 5 a 9 boletas hay 1 cortesía y con 10 boletas hay 2.
- R6. La silla preferencial tiene un recargo de 4.000 por cada boleta de la compra, también por las cortesías. El recargo no tiene descuentos.

El total se calcula en este orden:

1. Precio de la boleta: el precio base de la sala (R1).
2. Se resta el descuento por edad (R3).
3. Si es miércoles, se resta el 20% del precio que quedó (R4).
4. Boletas cobradas: la cantidad menos las cortesías (R5).
5. Total: precio de la boleta por boletas cobradas, más el recargo preferencial por la cantidad de boletas (R6).

Con estos precios y porcentajes todos los valores dan pesos exactos: no hay redondeo.

Si un dato es inválido, la calculadora lanza `IllegalArgumentException` con estos mensajes exactos. Si hay varios datos inválidos, informa el primero en este orden:

- sala nula: `La sala es obligatoria`
- cantidad menor que 1 o mayor que 10: `La cantidad de boletas debe estar entre 1 y 10`
- edad menor que 0 o mayor que 120: `La edad debe estar entre 0 y 120`
- día nulo: `El día de la función es obligatorio`

Ejemplo resuelto: sala VIP, 7 boletas, 8 años, miércoles, con silla preferencial.

1. Precio base VIP: 25.000.
2. Tiene 8 años, es menor de 12: 30% de descuento. 25.000 - 7.500 = 17.500.
3. Es miércoles: 20% de 17.500 es 3.500. 17.500 - 3.500 = 14.000.
4. 7 boletas tienen 1 cortesía: se cobran 6.
5. 14.000 x 6 = 84.000. Recargo preferencial: 4.000 x 7 = 28.000.
6. Total: 84.000 + 28.000 = 112.000.

### El servicio de ventas

El método es:

```java
Venta vender(String codigoFuncion, int cantidad, int edad, boolean preferencial, String correo)
```

Hace estos pasos, en este orden:

1. Si el correo es nulo o está vacío, lanza `IllegalArgumentException` con `El correo es obligatorio`.
2. Busca la función con `RepositorioFunciones.buscarPorCodigo`. Si no existe, lanza `FuncionNoEncontradaException` con `No existe la función {codigo}`, por ejemplo `No existe la función F-999`.
3. Calcula el total con `CalculadoraBoletas.calcularTotal`, con la sala de la función y el día de la semana de la fecha de la función. Si la calculadora lanza una excepción, el servicio la deja pasar.
4. Si la cantidad es mayor que las sillas disponibles, lanza `VentaRechazadaException` con `Solo quedan {n} sillas para la función {codigo}`.
5. Cobra el total con `PasarelaPago.cobrar(correo, total)`. Si la pasarela devuelve `false`, lanza `VentaRechazadaException` con `El pago fue rechazado`.
6. Descuenta las sillas con `RepositorioFunciones.descontarSillas(codigo, cantidad)`.
7. Envía la confirmación con `Notificador.enviar(correo, mensaje)`. El mensaje es, por ejemplo: `Compra confirmada: 2 boletas para El último faro en sala 3D el 2026-12-18. Total: $32.000`. Con una sola boleta dice `1 boleta`.
8. Devuelve la `Venta` con el código de la función, la cantidad y el total.

## Pruebas guía

El proyecto trae una prueba de cada tipo que funciona. Úsela como modelo y escriba sus pruebas en el mismo archivo:

- `src/test/java/co/edu/cue/cinecue/CalculadoraBoletasTest.java`: una prueba parametrizada con `@CsvSource` y una sola fila.
- `src/test/java/co/edu/cue/cinecue/ServicioVentasTest.java`: una prueba con Mockito de la venta rechazada por falta de sillas. Ya trae los cuatro simulados (`@Mock`) y crea el servicio antes de cada prueba.

En `@CsvSource` la sala se escribe como `DOS_D`, `TRES_D` o `VIP`, y el día con el nombre en inglés de `DayOfWeek`: `MONDAY`, `TUESDAY`, `WEDNESDAY`, `THURSDAY`, `FRIDAY`, `SATURDAY` o `SUNDAY`.

## Partes del examen

Una prueba vale solo si fallaría cuando la regla se rompe. Una prueba que no verifica nada, o que solo comprueba que algo "no es nulo", vale 0.

| Parte | Tema | Valor | Tiempo sugerido |
|---|---|---|---|
| 1 | Diseño de casos | 1.0 | 20 min |
| 2 | Pruebas unitarias y defectos | 1.5 | 30 min |
| 3 | BDD y TDD | 1.0 | 25 min |
| 4 | Mockito | 1.0 | 25 min |
| 5 | Entrega | 0.5 | 10 min |
| | Total | 5.0 | 110 min |

Use los 10 minutos restantes para preparar el proyecto al inicio. Haga un commit y un `git push` cada vez que termine una parte.

### Parte 1. Diseño de casos (1.0)

Trabaje en el archivo `CASOS.md`, que ya trae las tablas. Las dos variables son `edad` y `cantidad`.

1. Clases de equivalencia (0.3): para cada variable, las clases válidas e inválidas, con su rango y un valor representativo. Use las reglas R2, R3 y R5.
2. Valores límite (0.2): para cada variable, los valores en cada borde de las clases.
3. Casos con el esperado calculado a mano (0.5): la tabla trae 10 casos. C1 y C2 son ejemplos ya llenos. Complete las columnas "Qué cubre", "Esperado" y "Cálculo" de C3 a C10.

Advertencia: el esperado sale de las reglas, no del sistema. No ejecute el código para copiar el resultado: si el sistema tiene un defecto, copiar su resultado esconde el defecto. Un esperado copiado del sistema vale 0.

### Parte 2. Pruebas unitarias y defectos (1.5)

Trabaje en `CalculadoraBoletasTest.java`.

1. Prueba parametrizada (0.6): agregue a la prueba guía una fila por cada caso de `CASOS.md` (C1 a C10), con el esperado que calculó a mano. No borre la fila guía.
2. Pruebas de excepciones (0.3): tres pruebas, cada una con `assertThatThrownBy`, el tipo de la excepción y el mensaje exacto (`hasMessage`):
   - 11 boletas: `La cantidad de boletas debe estar entre 1 y 10`
   - edad -1: `La edad debe estar entre 0 y 120`
   - sala nula: `La sala es obligatoria`
3. Reporte de defectos (0.6): el sistema tiene por lo menos dos defectos. Repórtelos en `DEFECTOS.md` con la plantilla que trae el archivo.

No corrija los defectos. Las pruebas que los evidencian se quedan fallando.

Plantilla de cada defecto:

| Campo | Qué escribir |
|---|---|
| ID | D1, D2 |
| Título | Una frase que diga qué falla |
| Regla | La regla que no se cumple (R1 a R6) |
| Datos | La entrada exacta |
| Esperado | El valor según las reglas, con el cálculo |
| Obtenido | El valor que devuelve el sistema |
| Severidad | Alta, media o baja, con una razón |
| Prioridad | Alta, media o baja, con una razón |
| Evidencia | El nombre de la prueba que falla y el mensaje de JUnit |
| Causa probable | Qué cree que está mal en el código |

### Parte 3. BDD y TDD (1.0)

BDD (0.2): cree el archivo `src/test/resources/descuento-miercoles.feature` con dos escenarios en Given-When-Then sobre la regla R4. Puede usar las palabras en inglés (`Feature`, `Scenario`, `Given`, `When`, `Then`) o en español con `# language: es` en la primera línea (`Característica`, `Escenario`, `Dado`, `Cuando`, `Entonces`). Cada escenario debe tener valores concretos y el total esperado. Uno de los dos debe combinar el miércoles con un descuento por edad. El archivo no se ejecuta: no necesita Cucumber.

TDD (0.8): construya con TDD esta regla nueva, que el sistema todavía no tiene.

- R7. Puntos de fidelidad. El cliente gana 1 punto por cada 1.000 pesos completos del total de la compra: 35.500 da 35 puntos. Las compras de menos de 20.000 no dan puntos. Una compra da como máximo 50 puntos. Si el total es negativo, se lanza `IllegalArgumentException` con el mensaje `El total no puede ser negativo`.

Cree la clase en `src/main/java/co/edu/cue/cinecue/CalculadoraPuntos.java`, con este nombre exacto y este método:

```java
public int calcularPuntos(long total)
```

Escriba las pruebas en `src/test/java/co/edu/cue/cinecue/CalculadoraPuntosTest.java`. Como mínimo deben probar estos totales: -1, 0, 19.999, 20.000, 20.999, 50.000 y 51.000.

Haga tres commits, en este orden y con estos mensajes al principio:

1. `TDD rojo: ...` con las pruebas y la clase con el método que solo devuelve 0. Las pruebas compilan y fallan.
2. `TDD verde: ...` con la implementación más simple que hace pasar las pruebas.
3. `TDD refactor: ...` con una mejora del código sin cambiar lo que hace, por ejemplo constantes con nombre. Las pruebas siguen pasando.

Valor: pruebas con los valores pedidos (0.4), implementación que pasa las pruebas (0.2) y los tres commits en orden (0.2).

### Parte 4. Mockito (1.0)

Trabaje en `ServicioVentasTest.java`. En los casos 4.1 y 4.3 use esta función, que el repositorio simulado devuelve con `when(funciones.buscarPorCodigo("F-201")).thenReturn(Optional.of(...))`:

```java
new Funcion("F-201", "El último faro", TipoSala.TRES_D, LocalDate.of(2026, 12, 18), 40)
```

El 2026-12-18 es viernes, así que el servicio llama a la calculadora con `DayOfWeek.FRIDAY`.

- 4.1 Venta exitosa (0.3). `servicio.vender("F-201", 2, 25, false, "ana@correo.com")`. La calculadora simulada devuelve 32.000 para `(TipoSala.TRES_D, 2, 25, DayOfWeek.FRIDAY, false)` y la pasarela devuelve `true`. Verifique que la venta tiene total 32.000, que con `verify` se cobró `("ana@correo.com", 32000L)` y que se envió a `ana@correo.com` el mensaje exacto `Compra confirmada: 2 boletas para El último faro en sala 3D el 2026-12-18. Total: $32.000`.
- 4.2 Función inexistente (0.3). `servicio.vender("F-999", 2, 25, false, "ana@correo.com")` y el repositorio devuelve `Optional.empty()`. Verifique la excepción `FuncionNoEncontradaException` con el mensaje `No existe la función F-999`, que no se cobró (`verify(pasarela, never())`) y que no se tocaron la calculadora ni el notificador (`verifyNoInteractions`).
- 4.3 La calculadora rechaza la compra (0.2). `servicio.vender("F-201", 12, 25, false, "ana@correo.com")`. La calculadora simulada lanza `new IllegalArgumentException("La cantidad de boletas debe estar entre 1 y 10")` con `thenThrow`. Verifique la excepción con su mensaje, que no se cobró y que no se notificó.
- 4.4 Caso libre (0.2). Diseñe usted un caso distinto de los anteriores y de la prueba guía, por ejemplo el pago rechazado o el correo vacío. Explique en un comentario de una línea qué verifica.

### Parte 5. Entrega (0.5)

- Pipeline (0.2): en la pestaña Actions de su repositorio, el job "Integridad" está en verde, y en el job "Pruebas" solo fallan las pruebas que evidencian los defectos de la parte 2. Es normal que el job "Pruebas" quede en rojo por esas pruebas.
- Commits (0.2): mínimo 6 commits con mensajes que describan el avance, sin contar el commit inicial, contando los 3 del TDD. Un solo commit al final no cuenta.
- Mi entrega (0.1): la sección "Mi entrega" al final de este README, completa.

El pipeline está en `.github/workflows/pruebas.yml` y corre solo con cada `git push`. El job "Integridad" revisa que no se hayan cambiado ni agregado archivos en `src/main` (salvo `CalculadoraPuntos.java`) y que estén intactos `pom.xml`, `AGENTS.md`, `CLAUDE.md`, `GEMINI.md`, `.github/` y `.cursor/`. Si falla, el job "Pruebas" no corre.

## Cómo se califica

- Una prueba vale solo si fallaría al romperse la regla que prueba.
- Un archivo que no compila vale la mitad si la intención y las aserciones están bien.
- Un esperado copiado del sistema vale 0.
- Un defecto solo cuenta si tiene la prueba que lo detecta.

## Qué se entrega

En Moodle, el link de su repositorio (`https://github.com/<su-usuario>/habilitacion-pruebas-<apellido>-<nombre>`), antes de la hora de cierre. Los commits posteriores al cierre no se tienen en cuenta.

## Problemas comunes

- `./mvnw: Permission denied` en Mac o Linux: ejecute `chmod +x mvnw`.
- `JAVA_HOME is not defined correctly`: en Mac, `export JAVA_HOME=$(/usr/libexec/java_home -v 21)`; en Linux, la ruta de su JDK 21. En Windows, en "Variables de entorno", ponga en `JAVA_HOME` la carpeta del JDK 21 (sin `\bin`) y agregue `%JAVA_HOME%\bin` al `Path`. Abra una terminal nueva.
- Error `release version 21 not supported` o `java -version` muestra otra versión: tiene otro JDK activo. Instale el JDK 21, ajuste `JAVA_HOME` como en el punto anterior y verifique con `java -version`.
- El job "Integridad" falla: cambió o agregó un archivo protegido. El log dice cuál. Restáurelo con `git checkout $(git rev-list --max-parents=0 HEAD) -- <archivo>` (si lo agregó, bórrelo), haga commit y push.

## Mi entrega

Nombre:

Cómo ejecuté las pruebas (sistema operativo y comandos):

Defectos encontrados (ID y título):

Link del último run de GitHub Actions:

Observaciones:
