# GiveMeYourMoney SL · proyecto base

Aplicación web para gestionar **apartamentos rurales de Asturias**, sus **reservas** y los **servicios** que hacen
trabajadores externos (llaves, lavandería, limpieza). Es el punto de partida del **simulacro** y del **examen**: los dos
usan este mismo proyecto, cada uno en su propio repositorio.

Ya funciona entero: gestión (alta, edición y borrado) de **apartamentos, reservas, trabajadores y servicios**, y una
pantalla de **estadísticas**. En cada prueba se te pedirá **añadir** una parte (capas de **modelo** —datos y reglas— y **controlador**).
La **vista** (JSP y estilos) está hecha y **no se toca**.

## Cómo se ejecuta

```bash
./mvnw test                   # todos los tests (necesita JDK 21)
./mvnw package cargo:run      # la web en http://localhost:8080/apartamentos/
```

El modo de acceso a datos (`jpa`, `jdbc` o `memoria`) se cambia en `src/main/webapp/WEB-INF/web.xml`, parámetro `dao.modo`.
Los datos de la base de datos de ejemplo (DNI, IBAN, nombres) son **inventados**.

## Qué hay en la web

| Ruta | Qué hace |
|---|---|
| `/estadisticas` | tres indicadores (ocupación de los próximos 30 días, ingresos, coste de servicios sobre ingresos) y beneficio estimado con gráfica |
| `/apartamentos`, `/apartamentos/form` | listado (filtro por ciudad), alta y edición; borrar; `/apartamentos/cerrar` cancela todas sus reservas |
| `/reservas`, `/reservas/form` | listado (todas o `?apartamento=ID`), alta y edición; borrar |
| `/trabajadores`, `/trabajadores/form` | listado, alta y edición; borrar (el IBAN no se muestra) |
| `/servicios/todos`, `/servicios/editar` | listado de todos los servicios, edición y borrado |

Códigos de respuesta: `400` si faltan datos o son inválidos, `404` si el recurso no existe y redirección `302`
(`sendRedirect`, con `?ok=...` para el aviso) tras guardar o borrar. No hay sesiones.

## Dónde trabajar: los `TODO`

Verás marcas `TODO A`, `TODO B` y `TODO C` en las clases donde una prueba puede pedirte código: los DAO (`TODO A`),
los servicios (`TODO B`) y el paquete de controladores (`TODO C`). Valen **igual para el simulacro y para el examen**: no dicen qué
hay que hacer, eso lo dice el enunciado de cada prueba. Si en tu enunciado no se pide nada en esa clase, déjala como está.
Cuando termines un apartado, **borra sus marcas**. Para ver las que quedan: `grep -rn "TODO [ABC]" src/main`.

## Cómo se prueba apartado a apartado

El día de la prueba se te entregan los **tests** junto al enunciado, como una carpeta `src/`: cópiala **encima** de la `src/` de tu proyecto (añade los tests y la tabla de nota) sin borrar nada.
Cuando termines, `./mvnw test` imprime una **tabla con los puntos** de la práctica que ya llevas (la nota oficial la calcula el profesor).
Los tests de los apartados que aún no has hecho no compilan (llaman a métodos que todavía no existen), así que se
lanzan por perfiles:

| Orden | Qué comprueba |
|---|---|
| `./mvnw clean test -Pa` | la base + el apartado A |
| `./mvnw clean test -Pb` | la base + A + B |
| `./mvnw clean test` | todo (cuando hayas terminado) |

## Estructura

```
src/main/java/es/dwes/apartamentos/
  modelo/      entidades JPA: Apartamento, Reserva, Trabajador, Servicio
  dao/         interfaz + 3 implementaciones (memoria, JDBC, JPA) de cada DAO, y DaoFactory
  servicio/    reglas de negocio, DTO (records) y Mapper
  web/         Arranque (se ejecuta al iniciar), servlets (controladores) y validadores
src/main/webapp/
  WEB-INF/vistas/   JSP + JSTL (ya hechas)   ·   estilos.css · iconos.svg (Lucide, licencia ISC)   ·   WEB-INF/web.xml
src/test/java/      tests de los DAO (un contrato para las 3 implementaciones), de los servicios y de la web
```

Un ejemplo completo de cada capa: `ReservaDao*` (datos), `ReservaService` (reglas) y `ReservasServlet` (controlador); y, para el CRUD completo, `Apartamento*` / `ApartamentoFormServlet`.
