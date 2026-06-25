# &#9835; MiniSpotify

> Aplicación web desarrollada con **Spring Boot**, **Spring Security** y **Spring Session JDBC** para gestionar canciones y playlists personalizadas como parte del **Laboratorio 6** del curso **Gestión de Servicios de TICs (GTICS - PUCP, 2026-1)**.

## 📋 Tabla de Contenidos

- [Descripción](#-descripción-del-proyecto)
- [Tecnologías](#-tecnologías-usadas)
- [Estructura](#-estructura-principal)
- [Flujo Funcional](#-flujo-funcional-implementado)
- [Reglas de Negocio](#-reglas-de-negocio)
- [Ejecución](#-cómo-ejecutar)

---

## 📝 Descripción del Proyecto

MiniSpotify es una aplicación web que permite gestionar canciones y playlists personalizadas con dos roles diferenciados:

- **ADMIN**: registra, lista y elimina canciones disponibles para los usuarios.
- **USER**: arma su playlist personal a partir de las canciones disponibles y revisa su historial de movimientos.

Toda la lógica de canciones, playlist e historial se gestiona **únicamente a nivel de sesión** (memoria, respaldada por Spring Session JDBC). La base de datos se utiliza **solo** para autenticación (login) y registro de usuarios.

## 💻 Tecnologías Usadas

| Tecnología | Versión | Uso |
|------------|---------|-----|
| Java | 17 | Lenguaje base |
| Spring Boot | 3.5.0 | Framework MVC |
| Spring Security | 6 (starter) | Login, roles y rutas protegidas |
| Spring Session JDBC | starter | Persistencia de sesión en MySQL |
| Spring Data JPA | starter | Mapeo `users` / `roles` |
| Thymeleaf | starter | Motor de plantillas |
| Thymeleaf Spring Security Dialect | extras-springsecurity6 | `sec:authorize` en navbar |
| MySQL Connector/J | 9.3.0 | Driver JDBC |
| MySQL | 8.4 | BD para usuarios y sesiones |
| Lombok | latest | Anotaciones |
| Maven | Wrapper | Gestor de dependencias |

## 📂 Estructura Principal

```
lab6-20202132/
├── src/
│   ├── main/
│   │   ├── java/org/example/minispotify/
│   │   │   ├── MinispotifyApplication.java
│   │   │   ├── config/
│   │   │   │   └── WebSecurityConfig.java
│   │   │   ├── controller/
│   │   │   │   ├── HomeController.java
│   │   │   │   ├── LoginController.java
│   │   │   │   ├── RegistroController.java
│   │   │   │   ├── AdminController.java
│   │   │   │   └── UserController.java
│   │   │   ├── entity/
│   │   │   │   ├── User.java
│   │   │   │   └── Role.java
│   │   │   ├── repository/
│   │   │   │   ├── UserRepository.java
│   │   │   │   └── RoleRepository.java
│   │   │   └── model/
│   │   │       ├── Cancion.java
│   │   │       └── PlaylistItem.java
│   │   └── resources/
│   │       ├── application.properties
│   │       ├── db/minispotify_db.sql
│   │       ├── static/
│   │       │   ├── css/bootstrap.min.css
│   │       │   └── js/bootstrap.bundle.min.js
│   │       └── templates/
│   │           ├── fragments/navbar.html
│   │           ├── loginWindow.html
│   │           ├── registro.html
│   │           ├── admin/
│   │           │   ├── dashboard.html
│   │           │   └── canciones.html
│   │           └── user/
│   │               ├── dashboard.html
│   │               ├── playlist.html
│   │               ├── historial.html
│   │               └── historialDetalle.html
│   └── test/
│       └── java/org/example/minispotify/MinispotifyApplicationTests.java
├── pom.xml
├── mvnw
├── mvnw.cmd
└── README.md
```

## 🔄 Flujo Funcional Implementado

```
┌─────────────────────────────────────────────────────────────────────┐
│                     FLUJO MINISPOTIFY                                │
├─────────────────────────────────────────────────────────────────────┤
│  1. GET /                                                           │
│     → HomeController detecta si hay sesion                          │
│       · sin sesion  → redirect a /login                             │
│       · con sesion  → redirect a /admin o /user segun rol           │
│                                                                     │
│  2. GET /login (anonimo)                                            │
│     → Muestra formulario de login                                   │
│                                                                     │
│  3. POST /submitLoginForm                                           │
│     → Spring Security valida contra la BD                           │
│       · sqlAuth       : SELECT username, password, enabled ...      │
│       · sqlAuthRoles  : SELECT username, r.name AS authority ...   │
│     → successHandler redirige segun rol:                            │
│       · ROLE_ADMIN → /admin                                         │
│       · ROLE_USER  → /user                                          │
│                                                                     │
│  ┌─────────────────────────────────────────────────────────────┐   │
│  │  ADMIN (preguntas 2 y 3)                                    │   │
│  │  GET  /admin              → dashboard                        │   │
│  │  GET  /admin/canciones    → lista de canciones               │   │
│  │  POST /admin/canciones/guardar    → crea cancion             │   │
│  │  GET  /admin/canciones/eliminar/{id} → elimina               │   │
│  │  (atributo de sesion: cancionesAdmin)                        │   │
│  └─────────────────────────────────────────────────────────────┘   │
│                                                                     │
│  ┌─────────────────────────────────────────────────────────────┐   │
│  │  USER (preguntas 4 y 5)                                     │   │
│  │  GET  /user                  → dashboard                    │   │
│  │  GET  /user/playlist         → canciones disponibles +      │   │
│  │                                 playlist personal            │   │
│  │  GET  /user/playlist/agregar/{id}   → agrega + historial     │   │
│  │  GET  /user/playlist/eliminar/{id}  → marca ELIMINADO       │   │
│  │  GET  /user/historial       → historial                      │   │
│  │  GET  /user/historial/detalle/{idx} → detalle completo      │   │
│  │  (atributos de sesion:                                      │   │
│  │     cancionesDisponibles, playlistUser, historialUser)       │   │
│  └─────────────────────────────────────────────────────────────┘   │
│                                                                     │
│  4. POST /logout                                                    │
│     → Invalida la sesion (canciones, playlist,                      │
│        historial en memoria se eliminan)                            │
│     → Borra cookies JSESSIONID y SESSION                            │
│     → Redirect a /login?logout=true                                │
└─────────────────────────────────────────────────────────────────────┘
```

### Endpoints principales

| Endpoint | Método | Rol | Descripción |
|----------|--------|-----|-------------|
| `/` | GET | público | Redirige a login o dashboard según sesión |
| `/login` | GET | anónimo | Formulario de login |
| `/submitLoginForm` | POST | anónimo | Procesa credenciales |
| `/registro` | GET | anónimo | Formulario de registro |
| `/registro/guardar` | POST | anónimo | Crea usuario (rol USER automático) |
| `/postLogin` | GET | autenticado | Puente que redirige al dashboard según rol |
| `/admin` | GET | ADMIN | Dashboard admin |
| `/admin/canciones` | GET | ADMIN | Lista de canciones |
| `/admin/canciones/guardar` | POST | ADMIN | Crea canción en sesión |
| `/admin/canciones/eliminar/{id}` | GET | ADMIN | Elimina canción |
| `/user` | GET | USER | Dashboard user |
| `/user/playlist` | GET | USER | Canciones disponibles + playlist |
| `/user/playlist/agregar/{id}` | GET | USER | Agrega a playlist + historial |
| `/user/playlist/eliminar/{id}` | GET | USER | Marca como ELIMINADO |
| `/user/historial` | GET | USER | Historial de movimientos |
| `/user/historial/detalle/{idx}` | GET | USER | Detalle de un movimiento |
| `/logout` | POST | autenticado | Cierra sesión (invalida) |

## 🎯 Reglas de Negocio

- **Contraseñas:** se almacenan cifradas con **BCrypt** (`BCryptPasswordEncoder`).
- **Autoridades de Spring Security:** los roles se consultan por `JOIN` entre `users` y `roles`. La query devuelve la columna alias `authority` para que `JdbcUserDetailsManager` la reconozca.
- **Protección de rutas:**
  - `/admin/**` → solo `ROLE_ADMIN`.
  - `/user/**` → solo `ROLE_USER`.
  - `/login`, `/registro`, recursos estáticos → públicos.
- **Sesión:** gestionada con `spring-session-jdbc`. Las tablas `SPRING_SESSION` y `SPRING_SESSION_ATTRIBUTES` se inicializan solas con `initialize-schema=always`.
- **Mutaciones de sesión:** con Spring Session JDBC, **toda mutación de un atributo de sesión debe ir seguida de `session.setAttribute(...)`** para forzar la re-serialización en la BD.
- **Canciones / Playlist / Historial:** viven en `HttpSession` como listas en memoria. Al cerrar sesión se invalidan completamente.
- **No duplicados:** un `USER` no puede agregar la misma canción dos veces si ya está `AGREGADO` en su playlist.
- **Estados del historial:** `AGREGADO` o `ELIMINADO`.
- **Spring Security Dialect:** `sec:authorize="hasRole('ADMIN')"` y `sec:authorize="hasRole('USER')"` controlan las opciones del navbar.
- **DevTools desactivado:** para evitar auto-reinicios en runtime que invalidarían la sesión activa.

## 🚀 Cómo Ejecutar

### Requisitos Previos

- Java 17+
- Maven 3.6+ (incluido como wrapper `mvnw` / `mvnw.cmd`)
- MySQL 8.x corriendo en `localhost:3306`

### 1. Crear la base de datos

Ejecuta el script `src/main/resources/db/minispotify_db.sql` en tu MySQL:

```bash
mysql -u root -p < src/main/resources/db/minispotify_db.sql
```

Esto crea la BD `minispotify_db` con las tablas `roles` y `users` e inserta los roles `ROLE_ADMIN` y `ROLE_USER`.

### 2. Configurar credenciales de BD

Edita `src/main/resources/application.properties` si tu usuario/contraseña de MySQL no coinciden con `root / root`:

```properties
spring.datasource.username=root
spring.datasource.password=root
```

### 3. Levantar la aplicación

**En Windows (PowerShell):**

```powershell
.\mvnw.cmd spring-boot:run
```

**En Linux / macOS:**

```bash
./mvnw spring-boot:run
```

### 4. Acceder

```
http://localhost:8080
```

Spring Security te redirige a `/login`.

## 📚 Recursos Adicionales

- [Spring Boot Documentation](https://spring.io/projects/spring-boot)
- [Spring Security Reference](https://docs.spring.io/spring-security/reference/index.html)
- [Spring Session JDBC](https://docs.spring.io/spring-session/reference/jdbc.html)
- [Thymeleaf + Spring Security](https://www.thymeleaf.org/doc/articles/springsecurity.html)

## 📄 Licencia

Proyecto de uso académico como parte del **Laboratorio 6** del curso **GTICS — PUCP (2026-1)**.