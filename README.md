# Habilitación: CineCUE

Asignatura: Pruebas de Software, Ingeniería de Software, V semestre

Fecha: ____ de diciembre de 2026

Duración: 2 horas en total, incluida la preparación del proyecto

Nota: de 0.0 a 5.0

Usted recibe una API que ya funciona: la venta de boletas de un cine, hecha con Spring Boot. Su trabajo es definir casos de prueba y escribir pruebas unitarias, de integración entre clases y de API con MockMvc.

## Reglas

Habilitación individual: el uso de IA está prohibido por las reglas del curso.

- El trabajo es individual. No se permite compartir código ni recibir ayuda de otras personas.
- Está prohibido usar herramientas de IA: ChatGPT, Copilot, Claude, Gemini, Cursor, Codeium y extensiones del editor que completen código con IA. Desactívelas antes de empezar.
- Puede consultar la documentación oficial de Spring, JUnit y AssertJ y el material del curso.
- Usted solo escribe en `src/test/`, `CASOS.md`, `DEFECTOS.md` y la sección "Mi entrega" de este README.
- No modifique el código del sistema (`src/main/`), el `pom.xml`, el Maven Wrapper, `AGENTS.md`, `CLAUDE.md`, `GEMINI.md`, `.github/` ni `.cursor/`.
- No borre las pruebas guía que trae el proyecto.
- El docente revisa el historial de commits y habrá sustentación. Si no sustenta un punto, ese punto vale 0.

## Requisitos

- JDK 21. Verifíquelo con `java -version`: debe mostrar `21`.
- Git. Verifíquelo con `git --version`.

No necesita instalar Maven: el proyecto trae el Maven Wrapper (`mvnw` y `mvnw.cmd`). Todo lo que necesitan las pruebas ya está en el `pom.xml`.

## Cómo empezar

1. Abra el repositorio de la habilitación: https://github.com/josealfredore2604/habilitacion-pruebas-cinecue
2. Haga clic en "Use this template" y luego en "Create a new repository".
3. Póngale de nombre `habilitacion-pruebas-<apellido>-<nombre>`, por ejemplo `habilitacion-pruebas-gomez-ana`, y márquelo como público.
4. Clone su repositorio nuevo, no el del docente:

   ```bash
   git clone https://github.com/<su-usuario>/habilitacion-pruebas-<apellido>-<nombre>.git
   cd habilitacion-pruebas-<apellido>-<nombre>
   ```

5. Ejecute las pruebas una vez. Deben pasar las 3 pruebas guía.
6. Haga commits a medida que avanza y súbalos con `git push`.

## Cómo ejecutar las pruebas

Mac / Linux:

```bash
./mvnw test
./mvnw test -Dtest=CalculadoraBoletasTest
./mvnw test -Dtest=VentaIntegracionTest
./mvnw test -Dtest=VentaApiTest
```

Windows (PowerShell):

```powershell
.\mvnw.cmd test
.\mvnw.cmd test "-Dtest=CalculadoraBoletasTest"
.\mvnw.cmd test "-Dtest=VentaIntegracionTest"
.\mvnw.cmd test "-Dtest=VentaApiTest"
```

La primera vez Maven descarga las dependencias y puede tardar unos minutos.

Puede crear clases de prueba nuevas con el nombre que quiera, en cualquier carpeta de `src/test/java`: el proyecto las ejecuta todas. Si la clase usa `@SpringBootTest` o `@DataJpaTest`, póngala dentro del paquete `co.edu.cue.cinecue` o de un subpaquete, para que Spring encuentre la aplicación.

## Cómo levantar la API

No es necesario para el examen, pero sirve para ver la API funcionando.

Mac / Linux: `./mvnw spring-boot:run`. Windows: `.\mvnw.cmd spring-boot:run`.

La API queda en `http://localhost:8080` con los datos iniciales. En otra terminal:

```bash
curl http://localhost:8080/api/funciones
curl -i -X POST http://localhost:8080/api/ventas -H "Content-Type: application/json" -d '{"codigoFuncion": "F-102", "cantidad": 2, "edad": 30, "correo": "ana@correo.com"}'
```

En PowerShell use `curl.exe` en vez de `curl`. Cada vez que la API arranca, los datos vuelven a los iniciales.

## El sistema

```text
src/main/java/co/edu/cue/cinecue/
├── CineCueApplication.java
├── DatosIniciales.java              Carga las funciones al arrancar
├── modelo/                          Entidades JPA: Funcion y Venta; enums TipoSala y EstadoVenta
├── repositorio/                     FuncionRepositorio y VentaRepositorio (Spring Data)
├── servicio/
│   ├── CalculadoraBoletas.java      Cálculo puro del total (reglas R1 a R6), sin Spring
│   ├── ServicioVentas.java          Vender, consultar y anular ventas
│   ├── ServicioFunciones.java       Consultar funciones
│   ├── DetalleVenta.java            Lo que devuelve el servicio de ventas
│   ├── DetalleFuncion.java
│   └── *Exception.java              RecursoNoEncontrado (404) y OperacionNoPermitida (409)
└── web/
    ├── VentaController.java         /api/ventas
    ├── FuncionController.java       /api/funciones
    ├── SolicitudVenta.java          Cuerpo del POST, con validaciones
    └── ManejadorErrores.java        Convierte las excepciones en {"mensaje": "..."}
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

### Servicio de ventas

`ServicioVentas.vender(codigoFuncion, cantidad, edad, preferencial, correo)` hace estos pasos, en este orden:

1. Busca la función. Si no existe, lanza `RecursoNoEncontradoException` con `No existe la función {codigo}`.
2. Calcula el total con `CalculadoraBoletas`, con la sala de la función y el día de la semana de la fecha de la función. Si la calculadora lanza `IllegalArgumentException`, el servicio la deja pasar.
3. Si la cantidad es mayor que las sillas disponibles, lanza `OperacionNoPermitidaException` con `Solo quedan {n} sillas para la función {codigo}`.
4. Descuenta las sillas de la función.
5. Guarda la venta con estado `ACTIVA` y devuelve un `DetalleVenta`.

`ServicioVentas.anular(id)` cambia el estado a `ANULADA` y devuelve las sillas a la función. Si la venta ya estaba anulada, lanza `OperacionNoPermitidaException` con `La venta ya fue anulada`.

### Datos iniciales

Cuando la aplicación arranca (con `spring-boot:run` o en una prueba con `@SpringBootTest`), crea estas funciones en una base H2 en memoria:

| Código | Película | Sala | Fecha | Día | Sillas |
|---|---|---|---|---|---|
| F-101 | El último faro | 3D | 2026-12-16 | miércoles | 40 |
| F-102 | La casa del páramo | 2D | 2026-12-18 | viernes | 60 |
| F-103 | Río de estrellas | VIP | 2026-12-19 | sábado | 20 |
| F-104 | Noche en Salento | 2D | 2026-12-20 | domingo | 3 |

Con `@DataJpaTest` estos datos no se cargan: cada prueba crea sus funciones.

### Contrato de la API

Todas las respuestas son JSON. Los errores tienen siempre la forma `{"mensaje": "..."}`.

| Método | Ruta | Cuerpo | Respuestas |
|---|---|---|---|
| GET | `/api/funciones` | | 200 con la lista de funciones |
| GET | `/api/funciones/{codigo}` | | 200 con la función; 404 |
| POST | `/api/ventas` | ver abajo | 201 con la venta y el encabezado `Location: /api/ventas/{id}`; 400; 404; 409 |
| GET | `/api/ventas/{id}` | | 200 con la venta; 400; 404 |
| POST | `/api/ventas/{id}/anulacion` | | 200 con la venta anulada; 400; 404; 409 |

Cuerpo de `POST /api/ventas`. `preferencial` es opcional y vale `false` si no se envía:

```json
{"codigoFuncion": "F-102", "cantidad": 2, "edad": 30, "preferencial": false, "correo": "ana@correo.com"}
```

Respuesta de una venta:

```json
{
  "id": 1,
  "codigoFuncion": "F-102",
  "pelicula": "La casa del páramo",
  "sala": "2D",
  "fecha": "2026-12-18",
  "cantidad": 2,
  "edad": 30,
  "preferencial": false,
  "total": 24000,
  "correo": "ana@correo.com",
  "estado": "ACTIVA"
}
```

Respuesta de una función:

```json
{"codigo": "F-101", "pelicula": "El último faro", "sala": "3D", "fecha": "2026-12-16", "sillasDisponibles": 40}
```

Mensajes de error exactos:

| Situación | Código | `mensaje` |
|---|---|---|
| Falta `codigoFuncion` o está vacío | 400 | `La función es obligatoria` |
| Falta `cantidad` | 400 | `La cantidad es obligatoria` |
| Falta `edad` | 400 | `La edad es obligatoria` |
| Falta `correo` o está vacío | 400 | `El correo es obligatorio` |
| `correo` sin formato de correo | 400 | `El correo no es válido` |
| Faltan varios campos | 400 | Los mensajes anteriores unidos con `; `, en orden alfabético del nombre del campo |
| Cantidad fuera de 1 a 10 | 400 | `La cantidad de boletas debe estar entre 1 y 10` |
| Edad fuera de 0 a 120 | 400 | `La edad debe estar entre 0 y 120` |
| JSON mal formado o un campo con un tipo equivocado | 400 | `El cuerpo de la petición no es válido` |
| `id` que no es un número | 400 | `El valor de id no es válido` |
| Función inexistente | 404 | `No existe la función {codigo}` |
| Venta inexistente | 404 | `No existe la venta {id}` |
| No alcanzan las sillas | 409 | `Solo quedan {n} sillas para la función {codigo}` |
| Anular una venta ya anulada | 409 | `La venta ya fue anulada` |

En `POST /api/ventas`, la API revisa primero los campos del cuerpo, después que la función exista, después la cantidad y la edad, y por último las sillas.

## Pruebas guía

El proyecto trae una prueba de cada tipo que funciona. Úselas como modelo y escriba sus pruebas en el mismo archivo:

- `src/test/java/co/edu/cue/cinecue/servicio/CalculadoraBoletasTest.java`: prueba unitaria parametrizada con `@CsvSource` y una sola fila.
- `src/test/java/co/edu/cue/cinecue/servicio/VentaIntegracionTest.java`: prueba de integración con `@DataJpaTest` e `@Import(ServicioVentas.class)`. Trae `crearFuncion(codigo, sala, fecha, sillas)`, que guarda una función en H2.
- `src/test/java/co/edu/cue/cinecue/web/VentaApiTest.java`: prueba de API con `@SpringBootTest`, `@AutoConfigureMockMvc` y `@Transactional`, sobre la aplicación real con los datos iniciales.

Las pruebas corren todas juntas y en cualquier orden, así que cada prueba debe dejar la base como la encontró: `@DataJpaTest` y `@Transactional` deshacen al final de cada prueba lo que esta guardó.

En `@CsvSource` la sala se escribe como `DOS_D`, `TRES_D` o `VIP`, y el día con el nombre en inglés de `DayOfWeek`: `MONDAY`, `TUESDAY`, `WEDNESDAY`, `THURSDAY`, `FRIDAY`, `SATURDAY` o `SUNDAY`.

## Partes del examen

Una prueba vale solo si fallaría cuando la regla se rompe. Una prueba que no verifica nada, o que solo comprueba que algo "no es nulo", vale 0. En cada caso verifique todo lo que dice "Esperado".

| Parte | Tema | Valor | Tiempo sugerido |
|---|---|---|---|
| | Preparar el proyecto | | 10 min |
| 1 | Casos de prueba | 0.7 | 15 min |
| 2 | Pruebas unitarias y defectos | 1.0 | 20 min |
| 3 | Integración entre clases | 1.4 | 30 min |
| 4 | API con MockMvc | 1.4 | 30 min |
| 5 | Entrega | 0.5 | 5 min |
| | Total | 5.0 | 110 min |

Haga un commit y un `git push` cada vez que termine una parte o un caso.

### Parte 1. Casos de prueba (0.7)

Trabaje en `CASOS.md`, que ya trae la tabla de casos de la calculadora.

1. C1 y C2 son ejemplos ya llenos.
2. C3 a C6 ya tienen los datos: calcule a mano el esperado y escriba el cálculo (0.1 cada uno).
3. C7 a C9 los define usted completos, con los datos, el esperado y el cálculo (0.1 cada uno):
   - C7 y C8: dos casos para los bordes de la regla R5. Uno con la menor cantidad que recibe 1 cortesía y otro con la menor cantidad que recibe 2.
   - C9: un caso que combine miércoles, descuento por edad y silla preferencial.

Advertencia: el esperado sale de las reglas, no del sistema. No ejecute el código para copiar el resultado: si el sistema tiene un defecto, copiar su resultado esconde el defecto. Un esperado copiado del sistema vale 0.

### Parte 2. Pruebas unitarias y defectos (1.0)

Trabaje en `CalculadoraBoletasTest.java` y en `DEFECTOS.md`.

1. Prueba parametrizada (0.5): agregue a la prueba guía una fila por cada caso de `CASOS.md` (C1 a C9), con el esperado que calculó a mano. No borre la fila guía.
2. Pruebas de excepciones (0.2): dos pruebas, cada una con `assertThatThrownBy`, el tipo `IllegalArgumentException` y el mensaje exacto con `hasMessage`:
   - 0 boletas: `La cantidad de boletas debe estar entre 1 y 10`
   - edad 121: `La edad debe estar entre 0 y 120`
3. Defectos (0.3): el sistema tiene por lo menos dos defectos. Repórtelos en `DEFECTOS.md` con los campos que trae el archivo: datos, esperado, obtenido, prueba que lo detecta y causa probable.

No corrija los defectos. Las pruebas que los evidencian se quedan fallando.

### Parte 3. Integración entre clases (1.4)

Trabaje en `VentaIntegracionTest.java`. Pruebe `ServicioVentas` con la calculadora, los repositorios y H2 reales, sin simulados: nada de `@MockitoBean`, `@Mock` ni `Mockito.mock`. Use `@DataJpaTest` con `@Import(ServicioVentas.class)`, como la prueba guía, y cree cada función con `crearFuncion`. Para revisar la base use `ventas.findById(id)`, `ventas.count()` y `funciones.findById(codigo)`.

- 3.1 Venta guardada (0.4). Entrada: `crearFuncion("F-501", TipoSala.DOS_D, LocalDate.of(2026, 12, 18), 50)` y `servicio.vender("F-501", 3, 30, false, "ana@correo.com")`. Esperado: la venta devuelta tiene total 36.000; en la base (`ventas.findById`) la venta existe con total 36.000, cantidad 3 y correo `ana@correo.com`; la función queda con 47 sillas.
- 3.2 No alcanzan las sillas (0.4). Entrada: `crearFuncion("F-502", TipoSala.DOS_D, LocalDate.of(2026, 12, 18), 4)` y vender 5 boletas a la misma persona. Esperado: `OperacionNoPermitidaException` con `Solo quedan 4 sillas para la función F-502`; en la base no hay ventas (`ventas.count()` es 0) y la función sigue con 4 sillas.
- 3.3 Descuento del miércoles (0.3). Entrada: `crearFuncion("F-503", TipoSala.TRES_D, LocalDate.of(2026, 12, 16), 30)`, que es miércoles, y `servicio.vender("F-503", 2, 30, false, "ana@correo.com")`. Esperado: total 25.600 en la venta devuelta y en la venta guardada.
- 3.4 Caso libre (0.3). Diseñe usted un caso distinto de los anteriores y de la prueba guía, por ejemplo vender exactamente las sillas que quedan, una función inexistente o anular dos veces. Explique en un comentario de una línea qué verifica.

### Parte 4. API con MockMvc (1.4)

Trabaje en `VentaApiTest.java`. Use la aplicación real con `@SpringBootTest`, `@AutoConfigureMockMvc` y `@Transactional`, como la prueba guía, sin `@MockitoBean`. Las pruebas usan los datos iniciales. Envíe el cuerpo con `.contentType(MediaType.APPLICATION_JSON).content("...")` y revise el mensaje con `jsonPath("$.mensaje").value("...")`.

El `id` de la venta cambia de una ejecución a otra, así que el `Location` se revisa con un patrón: `header().string("Location", matchesPattern("/api/ventas/\\d+"))`, con `import static org.hamcrest.Matchers.matchesPattern;`.

- 4.1 Venta creada (0.4). Entrada: `POST /api/ventas` con `{"codigoFuncion": "F-102", "cantidad": 2, "edad": 30, "correo": "ana@correo.com"}`. Esperado: 201, encabezado `Location` con la forma `/api/ventas/{id}`, y JSON con `codigoFuncion` `F-102`, `total` 24000 y `estado` `ACTIVA`.
- 4.2 Datos inválidos (0.4), dos pruebas:
  - a) `POST /api/ventas` con `{"codigoFuncion": "F-102", "cantidad": 2, "edad": 30}`. Esperado: 400 con `{"mensaje": "El correo es obligatorio"}`.
  - b) `POST /api/ventas` con `{"codigoFuncion": "F-102", "cantidad": 11, "edad": 30, "correo": "ana@correo.com"}`. Esperado: 400 con `{"mensaje": "La cantidad de boletas debe estar entre 1 y 10"}`.
- 4.3 No encontrado y conflicto (0.3), dos pruebas:
  - a) `GET /api/funciones/F-999`. Esperado: 404 con `{"mensaje": "No existe la función F-999"}`.
  - b) `POST /api/ventas` con `{"codigoFuncion": "F-104", "cantidad": 4, "edad": 30, "correo": "ana@correo.com"}`. Esperado: 409 con `{"mensaje": "Solo quedan 3 sillas para la función F-104"}`.
- 4.4 Caso libre (0.3). Diseñe usted un caso de otra ruta o de otro error del contrato, por ejemplo `GET /api/ventas/abc`, una venta inexistente o anular una venta. Explique en un comentario de una línea qué verifica.

### Parte 5. Entrega (0.5)

- Commits (0.3): mínimo 6 commits con mensajes que muestren el avance, sin contar el commit inicial. Un solo commit al final no cuenta.
- Mi entrega (0.2): la sección "Mi entrega" al final de este README, completa.

El pipeline de GitHub Actions (`.github/workflows/pruebas.yml`) corre solo con cada `git push`; usted no tiene que modificarlo. Tiene dos jobs:

- "Integridad" revisa que no se hayan cambiado ni agregado archivos en `src/main` y que estén intactos el `pom.xml`, el Maven Wrapper, `AGENTS.md`, `CLAUDE.md`, `GEMINI.md`, `.github/` y `.cursor/`. Si falla, el job "Pruebas" no corre.
- "Pruebas" ejecuta todas las pruebas. Va a quedar en rojo por las pruebas que evidencian los defectos de la parte 2, y eso es lo esperado.

## Cómo se califica

- Una prueba vale solo si fallaría al romperse la regla que prueba.
- Un archivo que no compila vale la mitad si la intención y las aserciones están bien.
- Un esperado copiado del sistema vale 0.
- Un defecto solo cuenta si tiene la prueba que lo detecta.
- Una prueba de las partes 3 o 4 que usa simulados vale 0.

## Qué se entrega

En Moodle, el link de su repositorio (`https://github.com/<su-usuario>/habilitacion-pruebas-<apellido>-<nombre>`), antes de la hora de cierre. Los commits posteriores al cierre no se tienen en cuenta.

## Problemas comunes

- `./mvnw: Permission denied` en Mac o Linux: ejecute `chmod +x mvnw`.
- `JAVA_HOME is not defined correctly`: en Mac, `export JAVA_HOME=$(/usr/libexec/java_home -v 21)`; en Linux, la ruta de su JDK 21. En Windows, en "Variables de entorno", ponga en `JAVA_HOME` la carpeta del JDK 21 (sin `\bin`) y agregue `%JAVA_HOME%\bin` al `Path`. Abra una terminal nueva.
- Error `release version 21 not supported` o `java -version` muestra otra versión: tiene otro JDK activo. Instale el JDK 21, ajuste `JAVA_HOME` como en el punto anterior y verifique con `java -version`.
- `Port 8080 was already in use` al levantar la API: cierre la otra API. Mac / Linux: `lsof -i :8080` y `kill <PID>`. Windows: `netstat -ano | findstr :8080` y `taskkill /PID <PID> /F`. Las pruebas no usan el puerto 8080.
- `Unable to find a @SpringBootConfiguration`: su clase de prueba está fuera del paquete `co.edu.cue.cinecue`. Muévala a ese paquete o a un subpaquete.
- Una prueba pasa sola pero falla con las demás: otra prueba dejó datos guardados. Revise que la clase tenga `@Transactional` o use `@DataJpaTest`.
- El job "Integridad" falla: cambió o agregó un archivo protegido. El log dice cuál. Restáurelo con `git checkout $(git rev-list --max-parents=0 HEAD) -- <archivo>` (si lo agregó, bórrelo), haga commit y push.

## Mi entrega

Nombre:

Cómo ejecuté las pruebas (sistema operativo y comandos):

Defectos encontrados:

Casos libres (qué verifica cada uno):

- Parte 3 (caso 3.4):
- Parte 4 (caso 4.4):

Link del último run de GitHub Actions:

Observaciones:
