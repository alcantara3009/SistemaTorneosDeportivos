# Sistema de Administración de Torneos Deportivos

## Descripción

Sistema de escritorio desarrollado en Java que permite administrar torneos deportivos mediante una interfaz gráfica construida con JavaFX y una base de datos MySQL.

Su objetivo es facilitar la organización de competencias deportivas, permitiendo gestionar equipos, jugadores, torneos, calendarios, resultados y tablas de posiciones.

El sistema contempla dos formatos de competencia:

- **Liga a una vuelta:** cada equipo se enfrenta una vez contra los demás participantes.
- **Eliminación directa:** los equipos compiten por rondas y los ganadores avanzan hasta llegar a la final.

## Funcionalidades principales

- Inicio de sesión para el administrador.
- Registro, consulta, actualización y eliminación de equipos.
- Administración de jugadores.
- Registro y administración de torneos.
- Inscripción de equipos a los torneos.
- Generación automática de calendarios.
- Administración de partidos y jornadas.
- Registro y consulta de resultados.
- Validación de marcadores.
- Generación y avance de rondas en eliminación directa.
- Consulta de tablas de posiciones.
- Actualización del estado de los torneos.

## Tecnologías utilizadas

| Tecnología | Uso |
|---|---|
| Java 25 | Lenguaje de programación. |
| JavaFX 27 | Desarrollo de interfaces gráficas. |
| MySQL | Administración de la base de datos. |
| JDBC | Conexión entre Java y MySQL. |
| Maven | Administración de dependencias y ejecución del proyecto. |
| IntelliJ IDEA | Entorno de desarrollo. |

## Arquitectura del proyecto

El sistema utiliza una organización basada en MVC (Model-View-Controller), complementada con paquetes especializados.

Principales paquetes:

- `model`: clases que representan las entidades del sistema.
- `view`: interfaces gráficas.
- `controller`: coordinación de las acciones del usuario.
- `dao`: operaciones de acceso y persistencia de datos.
- `database`: administración de la conexión a MySQL.
- `factory`: selección de estrategias para los formatos de torneo.
- `strategy`: algoritmos de generación de calendarios.
- `util`: clases de utilidad.

## Patrones de diseño utilizados

El proyecto implementa los siguientes patrones:

- **Singleton:** centraliza la administración de la conexión a la base de datos mediante `ConexionBD`.
- **DAO:** organiza las operaciones de acceso a datos mediante clases como `EquipoDAO`, `JugadorDAO` y `TorneoDAO`.
- **Factory Method:** utiliza `TorneoFactory` para seleccionar la estrategia correspondiente al formato del torneo.
- **Strategy:** separa los algoritmos de generación de calendarios mediante `LigaStrategy` y `EliminacionDirectaStrategy`.

## Base de datos

El sistema utiliza MySQL y una base de datos llamada `torneos_bd`.

Está organizada en las siguientes tablas:

1. `usuario`
2. `equipo`
3. `jugador`
4. `torneo`
5. `torneo_equipo`
6. `jornada`
7. `partido`
8. `resultado`

El archivo SQL para crear la base de datos se encuentra en:

`src/main/resources/sql/torneos_bd.sql`

**Importante:** antes de ejecutar el script, revisa su contenido. Puede eliminar y recrear la base de datos `torneos_bd`, por lo que no debe ejecutarse si existen datos que se quieran conservar.

## Requisitos para ejecutar el proyecto

- JDK 25.
- MySQL Server.
- IntelliJ IDEA o un entorno compatible con Maven.
- Configuración de conexión a MySQL.

## Instalación y ejecución

1. Clonar o descargar el repositorio.
2. Abrir el proyecto desde IntelliJ IDEA.
3. Crear la base de datos ejecutando el script `torneos_bd.sql` en MySQL.
4. Verificar la configuración de conexión a MySQL en la clase `ConexionBD`.
5. Esperar a que Maven descargue las dependencias del proyecto.
6. Ejecutar la aplicación mediante la clase principal `MainApp` o utilizando Maven:

```bash
mvn javafx:run
```

## Estructura general

```text
SistemaTorneosDeportivos/
│
├── src/
│   └── main/
│       ├── java/
│       │   └── com/torneos/
│       │       ├── model/
│       │       ├── view/
│       │       ├── controller/
│       │       ├── dao/
│       │       ├── database/
│       │       ├── factory/
│       │       ├── strategy/
│       │       └── util/
│       │
│       └── resources/
│           └── sql/
│               └── torneos_bd.sql
│
├── pom.xml
└── README.md
```

## Autoría

Proyecto académico desarrollado como parte de un proyecto final de programación.

**Nombre del proyecto:** Sistema de Administración de Torneos Deportivos.

**Integrantes:**
- Jose Juan Alcantara Herrera
- Juan Pablo Vite Rosales

**Repositorio:** https://github.com/alcantara3009/SistemaTorneosDeportivos