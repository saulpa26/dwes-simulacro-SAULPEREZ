# Simulacro 1.ª parcial · GiveMeYourMoney SL: cancelar reservas

**Nombre y apellidos:** ______________________________________________

**Módulo:** Desarrollo Web en Entorno Servidor · **Viernes 11 de diciembre** · **Es un ensayo**: misma estructura y mismas normas que el examen del lunes 14,
con otro contenido. **Parte práctica (7 puntos):** en tu repositorio privado `dwes-simulacro-TUAPELLIDO` · **Parte teórica (3 puntos):** hoja de 10 preguntas cortas (0,3 cada una)

## El dominio del problema

**GiveMeYourMoney SL** es una empresa que gestiona **apartamentos rurales por toda Asturias**. Su negocio tiene dos
partes:

1. **Los apartamentos y sus reservas.** Cada apartamento tiene un nombre que no se repite, está en una ciudad, tiene un
   número de plazas, un precio por noche y puede admitir o no mascotas (*pet-friendly*). Los clientes hacen **reservas**
   de un apartamento: una fecha de entrada, una de salida, cuántas personas se alojan y en qué estado está la reserva
   (por ejemplo, confirmada o cancelada). Un apartamento puede tener muchas reservas.
2. **Los servicios que necesitan los apartamentos.** Para que todo funcione hay que entregar y recoger llaves, lavar la
   ropa y limpiar. La empresa no tiene plantilla para eso: **contrata a trabajadores externos** y les paga por el tiempo
   que dedican. De cada trabajador guarda su nombre, apellidos, DNI, dirección, cuenta bancaria (IBAN) y cuánto cobra por
   hora. Cada vez que un trabajador hace algo en un apartamento, la empresa anota un **servicio**: qué se hizo, quién lo
   hizo, en qué apartamento y cuánto tiempo le llevó. Un trabajador hace muchos servicios y un apartamento recibe muchos.

Tu proyecto ya trae esta parte construida y funcionando: la gestión (alta, edición y borrado) de apartamentos, reservas,
trabajadores y servicios, y una pantalla de estadísticas. En el simulacro vas a ampliar la **gestión de reservas**: poder **cancelar** una reserva y ver
cuánto **ingresa** cada apartamento (`/reservas?apartamento=ID`).

### Diagrama entidad-relación

```mermaid
erDiagram
    APARTAMENTO ||--o{ RESERVA  : "tiene"
    APARTAMENTO ||--o{ SERVICIO : "recibe"
    TRABAJADOR  ||--o{ SERVICIO : "realiza"

    APARTAMENTO {
        Long id PK
        String nombre "único"
        String ciudad
        int plazas
        BigDecimal precioNoche
        boolean petFriendly
    }
    RESERVA {
        Long id PK
        LocalDate entrada
        LocalDate salida
        int huespedes
        Estado estado "CONFIRMADA | CANCELADA"
    }
    TRABAJADOR {
        Long id PK
        String nombre
        String apellidos
        String dni
        String direccion
        String ibanCuenta
        BigDecimal precioHora
    }
    SERVICIO {
        Long id PK
        String nombreServicio
        int minutos "tiempo dedicado"
    }
```

Cómo se lee: un apartamento tiene **0 o más** reservas y recibe **0 o más** servicios; un trabajador realiza **0 o más**
servicios; y cada reserva o servicio pertenece a **un único** apartamento (y cada servicio, a un único trabajador).

## Cómo va la sesión (1 h 50 min)

| Tiempo | Qué se hace |
|---|---|
| 35 min | **Hoja de preguntas**, a mano y con el portátil cerrado. Se recoge al acabar este tiempo. |
| 70 min | **Práctica**, en tu repositorio. |
| 5 min | `git push` y comprobar en GitHub que está subido. |

## Normas

- El trabajo es **individual**. Puedes usar apuntes, chuletas, ejercicios anteriores y **asistentes de IA**. **No** puedes pedir ni dar ayuda a compañeros.
- Tu repositorio puede ser comparado con los del resto de la clase. Si tu código no lo has entendido, no lo entregues: se puede pedir una explicación oral.
- Si te atascas en un apartado, **pasa al siguiente**: cada uno se corrige por separado.
- **Commits pequeños** (uno por apartado) y `git push` antes de que acabe el tiempo. Lo que no esté subido no se corrige.
- No cambies lo que ya existe salvo lo que pide el enunciado. Los tests de la base **tienen que seguir en verde**.
- Los datos del proyecto (DNI, IBAN…) son inventados. El IBAN nunca llega a la vista.

## El encargo

Un cliente se echa atrás y llama para **cancelar su reserva**. La empresa necesita poder **cancelarla** (la reserva no se borra: pasa al estado `CANCELADA`, para
conservar el historial) y saber **cuánto ha ingresado** cada apartamento.

- Una reserva **cancelada** deja de contar en los ingresos y **libera sus fechas** (otra persona puede reservar esos días).
- Importe de una reserva = `noches × precio por noche` del apartamento. La entidad `Reserva` ya trae el método `importe()`.
- Los ingresos de un apartamento son la **suma de los importes de sus reservas confirmadas**.

## Apartado A · Cancelar en la capa de datos (3 puntos)

Añade a la interfaz `ReservaDao`:

```java
/** Pone la reserva en CANCELADA. {@code false} si no existe. */
boolean cancelar(long id);
```

Impleméntalo en **las tres** clases: `ReservaDaoMemoria` (0,5 — incluye declarar el método en la interfaz),
`ReservaDaoJdbc` (1,25) y `ReservaDaoJpa` (1,25).

- Si la reserva no existe, devuelve `false` y no cambia nada. Si existe, cambia su estado a `CANCELADA`, y el cambio **persiste** (un `buscar` posterior la devuelve cancelada).
- JDBC: `PreparedStatement` con parámetros. JPA: dentro de una transacción, igual que los demás métodos de escritura de la clase.

## Apartado B · Las reglas, en el servicio (1,5 puntos)

En `ReservaService`:

1. **`ReservaDto cancelar(long reservaId)`** (0,5):
   - Si la reserva no existe: `NoEncontradoException("La reserva no existe.")`
   - Si ya estaba cancelada: `ReglaDeNegocioException("La reserva ya estaba cancelada.")`
   - `NoEncontradoException` ya existe en el proyecto y **es un tipo de** `ReglaDeNegocioException` (hereda de ella): tenlo en cuenta cuando captures las dos.
   - Se comprueban en ese orden. Si todo va bien, cancela la reserva y **devuelve el DTO ya cancelado** (su `estado` es `"CANCELADA"`).
2. **`BigDecimal ingresosDelApartamento(long apartamentoId)`** (0,5): suma del importe de las reservas **confirmadas** de ese apartamento (las de otros apartamentos y las canceladas no cuentan).
   Un apartamento sin reservas da **cero**. Si el apartamento no existe: `NoEncontradoException("El apartamento no existe.")`
3. **Tu propio test + comentarios** (0,5): escribe **un test** de `cancelar` (el caso que tú elijas, con nombre descriptivo) y deja **Javadoc** en los dos métodos de arriba explicando qué hacen y qué lanzan.

## Apartado C · El controlador (2,5 puntos)

**Las vistas (JSP, estilos) ya están hechas y no se tocan.** `reservas.jsp` ya sabe mostrar el botón **Cancelar** (solo en las confirmadas), la marca de «cancelada» y, si le llega, el total de **ingresos**.
Tu trabajo es el controlador. Los servicios están en el ámbito `application` con estos nombres: `reservaService` y `apartamentoService`.

**C1 · `CancelarReservaServlet`, ruta `/reservas/cancelar` (2 puntos).** Clase nueva en `es.dwes.apartamentos.web`. Solo atiende `POST`
(no implementes `doGet`: el `405` lo da el propio servlet). Parámetro `reserva`:

| Situación | Respuesta |
|---|---|
| `reserva` ausente o no numérico | 400 |
| La reserva no existe | 404 |
| Ya estaba cancelada (`ReglaDeNegocioException`) | 400 con el mensaje de la excepción |
| Todo bien | redirección (`sendRedirect`, 302) a `/reservas?apartamento=ID&ok=cancelada`, donde `ID` es el apartamento de la reserva, **con el contexto de la aplicación incluido** |

**C2 · `ReservasServlet` (0,5 puntos).** Cuando se pide `GET /reservas?apartamento=ID`, deja en la petición el atributo **`ingresos`** (un `BigDecimal`, con `ingresosDelApartamento`).
La vista ya lo muestra. Está marcado el sitio con un `TODO C`.

## Rúbrica

Total **10 puntos**: **7 de práctica** y **3 de la hoja de preguntas**. La práctica se corrige con los tests: **cada apartado vale unos puntos y los gana si pasan todos sus tests**.
Lo que un test no puede comprobar (tu test propio y el Javadoc) lo corrige el profesor a mano.

| Apartado | Qué se evalúa | Puntos | Cómo se corrige |
|---|---|---|---|
| **A1** `ReservaDao` + `ReservaDaoMemoria` | Método declarado y bien implementado en memoria (`false` si no existe, el cambio persiste) | 0,5 | Tests |
| **A2** `ReservaDaoJdbc` | `PreparedStatement` con parámetros, cierre de recursos, mismo resultado que en memoria | 1,25 | Tests |
| **A3** `ReservaDaoJpa` | Cambio dentro de una transacción, mismo resultado que en memoria | 1,25 | Tests |
| **B1** `cancelar` | Las dos comprobaciones **en el orden pedido**, mensajes exactos, DTO devuelto ya cancelado, fechas liberadas | 0,5 | Tests |
| **B2** `ingresosDelApartamento` | Solo confirmadas, solo de ese apartamento, cero sin reservas, apartamento inexistente | 0,5 | Tests |
| **B3** Test propio y Javadoc | Un test de `cancelar` con nombre descriptivo que pasa y comprueba algo real; Javadoc en los dos métodos (qué hacen, parámetros, qué lanzan) | 0,5 | **A mano** |
| **C1** `CancelarReservaServlet` | `400`, `404`, `400` por regla, redirección `302` con contexto, solo `POST` | 2,0 | Tests |
| **C2** Atributo `ingresos` | La vista muestra los ingresos del apartamento y los pone a cero al cancelar | 0,5 | Tests |

Reglas:

- **Un apartado que no pasa todos sus tests no suma** (el profesor puede dar puntuación parcial al revisar el código, pero no cuentes con ella).
- El apartado **C necesita el B** (los tests de la web usan `ingresosDelApartamento` y `cancelar`): sin B, el C no se puede comprobar.
- Si **rompes** un test de la base, la tabla de nota lo avisa con un `ATENCION`: arréglalo antes de subir. No cambies lo que ya funciona.
- El código que no compila no se puede probar: deja siempre el proyecto compilando antes de subirlo.
- **Para el lunes:** el examen cuenta el 60 % y las entregas el 40 %. Necesitas **al menos un 4 sobre 10 en el examen**: por debajo, la nota de la parcial no pasa de 4. A partir de ahí, las entregas suman.

### Criterios de evaluación que evidencia cada parte

| Parte | RA y CE |
|---|---|
| A (capa de datos) | RA6 a, b, c, e, f · RA5 g |
| B (servicio, test y Javadoc) | RA5 b, g, h · RA6 e, g · RA3 g |
| C (controlador) | RA3 a, e, f · RA5 b, c, d · RA6 f · RA8 d, e |
| Preguntas | RA1 a–g · RA2 a, b, h · RA3 f · RA5 a, e, g · RA6 a, f · RA8 a, b, d |

### Hoja de preguntas (3 puntos)

10 preguntas de **0,3 puntos** (la hoja que va con este enunciado). Se puntúa **explicar el porqué**: una definición recitada sin relacionarla con la aplicación vale como mucho la mitad.
Cada pregunta: 0,3 si lo esencial está correcto y razonado · 0,15 si está a medias · 0 si no responde a lo preguntado.

## Dónde trabajar: los `TODO`

En tu proyecto hay marcas **`TODO A`**, **`TODO B`** y **`TODO C`** en las clases donde se puede pedir código: los DAO (A), los servicios (B) y el
paquete `web` (C). Son las mismas del examen y no dicen qué hacer: lo dice este enunciado. Tu trabajo está en `ReservaDao` y sus tres
implementaciones (A), `ReservaService` (B) y el paquete `web` (C: la clase nueva `CancelarReservaServlet` y una línea en `ReservasServlet`).
Cuando termines un apartado, **borra sus marcas** (`grep -rn "TODO [ABC]" src/main` te enseña las que quedan).

## Cómo comprobarlo tú

Los tests se te entregan con este enunciado, en una carpeta `src/` que copias **encima** de la de tu proyecto. Mientras no hayas terminado un apartado, su test no compila,
así que se lanzan por perfiles:

| Orden | Qué ejecuta |
|---|---|
| `./mvnw -o test -Pa` | base + apartado A |
| `./mvnw -o test -Pb` | base + A + B |
| `./mvnw -o test` | todo |

Al terminar cada ejecución se imprime (y se guarda en `target/nota-practica.txt`) una **tabla con los puntos de la práctica** que ya llevas. Es **orientativa**: la nota oficial la calcula el profesor.
Un apartado «sin ejecutar» puede ser que no lo hayas hecho o que estés usando un perfil que no lo incluye.

Una pasada completa lanza más de 300 tests. Mientras trabajas en un apartado, lanza **solo los suyos** (tarda unos segundos) y deja la pasada completa para el final:

| Apartado | Orden rápida |
|---|---|
| A | `./mvnw -o test -Pa "-Dtest=ReservaCancelarDao*"` |
| B | `./mvnw -o test -Pb "-Dtest=ReservaCancelarServiceTest"` |
| C | `./mvnw -o test "-Dtest=CancelarReservaWeb*"` |

En PowerShell, `.\mvnw.cmd` en lugar de `./mvnw`, con las mismas comillas. La orden rápida también imprime la tabla de nota, solo con los apartados que ha lanzado.

Para verlo funcionar: `./mvnw package cargo:run` y `http://localhost:8080/apartamentos/reservas?apartamento=1`. Las vistas ya están hechas: lo que ves depende de tu controlador. Modo del
DAO (`jpa`/`jdbc`/`memoria`): parámetro `dao.modo` de `src/main/webapp/WEB-INF/web.xml`.

## Entrega

`git push` a tu repositorio y comprueba en GitHub que ves tus últimos commits. La hoja de preguntas ya la habrás entregado al principio.
