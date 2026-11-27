<div align="center">

# 📱 AppSmartPhones

### Guía completa del proyecto — paso a paso

**Sistema de gestión de celulares** con Spring Boot 4, Thymeleaf, PostgreSQL y autenticación JWT en cookie

`Java 21` · `Spring Boot 4.0.5` · `Spring Security` · `Spring Data JPA` · `Thymeleaf` · `PostgreSQL` · `JJWT 0.12.6` · `Bootstrap 5.1.3`

</div>

---

## Índice

1. [Resumen del proyecto](#1-resumen-del-proyecto)
2. [Stack tecnológico y requisitos](#2-stack-tecnológico-y-requisitos)
3. [Estructura del proyecto](#3-estructura-del-proyecto)
4. [Arquitectura y flujos](#4-arquitectura-y-flujos)
5. [Mapa de rutas y permisos](#5-mapa-de-rutas-y-permisos)
6. [Construcción paso a paso](#6-construcción-paso-a-paso)
   - [Paso 1. Crear la base de datos](#paso-1-crear-la-base-de-datos)
   - [Paso 2. Crear el proyecto y el pom.xml](#paso-2-crear-el-proyecto-y-el-pomxml)
   - [Paso 3. Configurar application.yml](#paso-3-configurar-applicationyml)
   - [Paso 4. Clase principal](#paso-4-clase-principal)
   - [Paso 5. Modelos (entidades)](#paso-5-modelos-entidades)
   - [Paso 6. Repositorios](#paso-6-repositorios)
   - [Paso 7. Servicios](#paso-7-servicios)
   - [Paso 8. Seguridad JWT](#paso-8-seguridad-jwt)
   - [Paso 9. SecurityConfig](#paso-9-securityconfig)
   - [Paso 10. WebConfig e interceptor](#paso-10-webconfig-e-interceptor)
   - [Paso 11. Controladores](#paso-11-controladores)
   - [Paso 12. Vistas Thymeleaf](#paso-12-vistas-thymeleaf)
   - [Paso 13. Ejecutar y crear el primer administrador](#paso-13-ejecutar-y-crear-el-primer-administrador)
   - [Paso 14. Pruebas manuales](#paso-14-pruebas-manuales)
7. [Glosario](#7-glosario)
8. [Problemas detectados y mejoras recomendadas](#8-problemas-detectados-y-mejoras-recomendadas)
9. [Subir el proyecto a GitHub](#9-subir-el-proyecto-a-github)
10. [Resumen final](#10-resumen-final)

---

## 1. Resumen del proyecto

**AppSmartPhones** es una aplicación web MVC del lado del servidor (no es una API REST ni una SPA) que permite administrar un inventario de celulares.

| Aspecto | Detalle |
|---|---|
| Paquete base | `pe.utp` |
| Entidades | `Celular`, `User` (tabla `usuarios`), `Reparacion` |
| Autenticación | Formulario de login + **JWT guardado en cookie HttpOnly** (sin `HttpSession`) |
| Roles | `USER` (consulta) y `ADMIN` (CRUD completo + panel + usuarios) |
| Vistas | 7 plantillas Thymeleaf con Bootstrap 5 y Font Awesome |
| Persistencia | PostgreSQL, base `dbsmartphone`, esquema generado por Hibernate (`ddl-auto: update`) |
| Puerto | `8089` |

**Funcionalidades:**

- Registro público de usuarios (siempre con rol `USER`, contraseña cifrada con BCrypt).
- Login y logout con JWT (expiración configurable, 1 hora por defecto).
- Listado y detalle de celulares para cualquier usuario autenticado.
- Alta, edición y eliminación de celulares solo para `ADMIN`, con validaciones de Bean Validation.
- Panel de administración con estadísticas (total de celulares, total de usuarios, últimos 5 celulares) y listado de usuarios.

> **Nota:** la entidad `Reparacion` está definida y se creará como tabla, pero **ningún repositorio, servicio, controlador ni vista la utiliza todavía**. Es un módulo preparado para una ampliación futura (ver [sección 8](#8-problemas-detectados-y-mejoras-recomendadas)).

---

## 2. Stack tecnológico y requisitos

### Dependencias (`pom.xml`)

| Dependencia | Para qué se usa |
|---|---|
| `spring-boot-starter-webmvc` | Controladores MVC, servidor embebido |
| `spring-boot-starter-thymeleaf` | Motor de plantillas HTML |
| `spring-boot-starter-data-jpa` | JPA/Hibernate + repositorios |
| `postgresql` (runtime) | Driver JDBC de PostgreSQL |
| `spring-boot-starter-validation` | `@Valid`, `@NotBlank`, `@Min`, etc. |
| `spring-boot-starter-security` | Autenticación y autorización |
| `thymeleaf-extras-springsecurity6` | Integración Thymeleaf–Security (incluida, **sin uso** en las vistas actuales) |
| `jjwt-api` / `jjwt-impl` / `jjwt-jackson` (0.12.6) | Crear y validar tokens JWT |
| `spring-boot-starter-webmvc-test`, `spring-security-test` (test) | Pruebas |

### Requisitos previos

| Herramienta | Versión |
|---|---|
| JDK | **21** |
| PostgreSQL | 13 o superior (cualquier versión reciente) |
| Maven | No hace falta instalarlo: el proyecto incluye `mvnw` / `mvnw.cmd` (Maven 3.9.14) |
| IDE | Spring Tool Suite / Eclipse (el zip trae `.project` y `.classpath`), IntelliJ o VS Code |

---

## 3. Estructura del proyecto

```text
AppSmartPhones/
├── pom.xml
├── mvnw / mvnw.cmd                      ← Maven Wrapper
├── .mvn/wrapper/maven-wrapper.properties
├── .gitignore / .gitattributes
├── HELP.md
├── src/
│   ├── main/
│   │   ├── java/pe/utp/
│   │   │   ├── AppSmartPhonesApplication.java      ← punto de entrada
│   │   │   ├── config/
│   │   │   │   ├── SecurityConfig.java             ← reglas de acceso + filtro JWT
│   │   │   │   ├── WebConfig.java                  ← registra el interceptor
│   │   │   │   └── UserInterceptor.java            ← inyecta user y esAdmin en las vistas
│   │   │   ├── controller/
│   │   │   │   ├── AdminController.java            ← /admin/**
│   │   │   │   ├── CelularController.java          ← /celulares/**  (CRUD)
│   │   │   │   ├── DashboardController.java        ← /  y  /dashboard
│   │   │   │   ├── LoginController.java            ← /login
│   │   │   │   ├── RegistroController.java         ← /registro
│   │   │   │   └── UserController.java             ← /user/dashboard
│   │   │   ├── model/
│   │   │   │   ├── Celular.java
│   │   │   │   ├── Reparacion.java                 ← sin uso todavía
│   │   │   │   └── User.java                       ← implementa UserDetails
│   │   │   ├── repository/
│   │   │   │   ├── CelularRepository.java
│   │   │   │   └── UserRepository.java
│   │   │   ├── security/
│   │   │   │   ├── JwtUtil.java                    ← genera/valida tokens
│   │   │   │   ├── JwtCookieUtil.java              ← lee/escribe la cookie
│   │   │   │   ├── JwtAuthenticationFilter.java    ← autentica cada request
│   │   │   │   ├── JwtAuthenticationSuccessHandler.java  ← post-login
│   │   │   │   └── JwtLogoutSuccessHandler.java    ← post-logout
│   │   │   └── service/
│   │   │       ├── CelularService.java
│   │   │       └── CustomUserDetailsService.java
│   │   └── resources/
│   │       ├── application.yml
│   │       ├── static/                              ← vacío (Bootstrap va por CDN)
│   │       └── templates/
│   │           ├── login.html
│   │           ├── registro.html
│   │           ├── lista.html
│   │           ├── formulario.html
│   │           ├── ver.html
│   │           └── admin/
│   │               ├── dashboard.html
│   │               └── usuarios.html
│   └── test/java/pe/utp/AppSmartPhonesApplicationTests.java
└── target/                                          ← compilado (NO se sube a Git)
```

> Los archivos `.classpath`, `.project`, `.settings/` y la carpeta `target/` son artefactos del IDE y del compilador. Están en el zip pero **no deben subirse a GitHub** (ver [sección 9](#9-subir-el-proyecto-a-github)).

---

## 4. Arquitectura y flujos

### 4.1 Capas

```mermaid
flowchart LR
    B[Navegador] -->|HTTP| F[Filtros de seguridad<br/>JwtAuthenticationFilter]
    F --> C[Controladores<br/>@Controller]
    C --> S[Servicios<br/>CelularService]
    S --> R[Repositorios<br/>Spring Data JPA]
    R --> D[(PostgreSQL<br/>dbsmartphone)]
    C --> V[Vistas Thymeleaf]
    I[UserInterceptor] -.->|añade user y esAdmin| V
    V --> B
```

### 4.2 Modelo de datos

```mermaid
erDiagram
    USUARIOS {
        bigint id PK
        varchar username UK
        varchar password
        varchar nombre_completo
        varchar email
        varchar rol
        boolean activo
    }
    CELULARES {
        varchar numero_serie PK
        varchar marca
        varchar modelo
        int megapixeles
        int almacenamiento_gb
        varchar foto_url
    }
    REPARACIONES {
        bigint id PK
        varchar celular_numero_serie FK
        date fecha_ingreso
        date fecha_salida
        text diagnostico
        text trabajo_realizado
        numeric costo_reparacion
    }
    CELULARES ||--o{ REPARACIONES : "tiene"
```

> `usuarios` no tiene relación con las otras tablas. Los nombres de columna en snake_case son los que genera Spring Boot a partir de los atributos (`almacenamientoGB` → `almacenamiento_gb`).

### 4.3 Flujo de autenticación con JWT

```mermaid
sequenceDiagram
    autonumber
    actor U as Usuario
    participant SS as Spring Security (formLogin)
    participant UDS as CustomUserDetailsService
    participant DB as PostgreSQL
    participant SH as JwtAuthenticationSuccessHandler
    participant JF as JwtAuthenticationFilter

    U->>SS: POST /login (username, password)
    SS->>UDS: loadUserByUsername()
    UDS->>DB: SELECT usuario
    DB-->>UDS: User (hash BCrypt)
    SS->>SS: compara con BCrypt
    SS->>SH: autenticación correcta
    SH->>SH: JwtUtil.generarToken(username, rol)
    SH-->>U: Set-Cookie jwt_token (HttpOnly) + redirect según rol
    U->>JF: GET /admin/dashboard (cookie jwt_token)
    JF->>JF: valida firma y expiración, lee claim "rol"
    JF->>SS: SecurityContext con ROLE_ADMIN
    SS-->>U: acceso permitido (o 403/redirect a login)
```

**Idea clave:** después del login no hay sesión en el servidor. Cada petición se autentica sola con el token de la cookie (`SessionCreationPolicy.STATELESS`).

### 4.4 Cómo llegan `user` y `esAdmin` a las vistas

`UserInterceptor.postHandle` se ejecuta después de cada controlador (excepto en `/login`, `/registro` y recursos estáticos). Si hay un usuario autenticado y la respuesta es una vista (no un `redirect:`), añade al modelo:

- `user`: la entidad `User` leída de la BD (para mostrar el nombre en la insignia).
- `esAdmin`: `true` si tiene `ROLE_ADMIN`.

Por eso `lista.html` puede mostrar u ocultar botones con `th:if="${esAdmin}"` sin que cada controlador lo calcule.

---

## 5. Mapa de rutas y permisos

| Ruta | Método | Acceso | Qué hace |
|---|---|---|---|
| `/css/**`, `/js/**`, `/images/**`, `/webjars/**` | GET | Público | Recursos estáticos |
| `/login` | GET / POST | Público | Formulario y procesamiento del login |
| `/registro` | GET / POST | Público | Alta de usuario (rol `USER`) |
| `/logout` | GET | Todos | Borra la cookie y redirige a `/login?logout` |
| `/` | GET | Autenticado | Redirige a `/dashboard` (o `/login`) |
| `/dashboard` | GET | Autenticado | Redirige según el rol |
| `/user/dashboard` | GET | USER, ADMIN | Lista de celulares sin botones de admin |
| `/celulares/lista` | GET | USER, ADMIN | Lista de celulares |
| `/celulares/ver/{numeroSerie}` | GET | USER, ADMIN | Detalle |
| `/celulares/nuevo` | GET | ADMIN | Formulario de alta |
| `/celulares/guardar` | POST | ADMIN | Guarda un celular nuevo |
| `/celulares/editar/{numeroSerie}` | GET | ADMIN | Formulario de edición |
| `/celulares/actualizar` | POST | ADMIN | Guarda los cambios |
| `/celulares/eliminar/{numeroSerie}` | GET | ADMIN | Elimina un celular |
| `/admin/dashboard` | GET | ADMIN | Panel con estadísticas |
| `/admin/celulares` | GET | ADMIN | Lista con todos los botones |
| `/admin/usuarios` | GET | ADMIN | Tabla de usuarios |
| Cualquier otra | — | Autenticado | `anyRequest().authenticated()` |

---

## 6. Construcción paso a paso

> **Orden recomendado:** de adentro hacia afuera. Primero datos (BD → entidades → repositorios → servicios), luego seguridad, y al final controladores y vistas. Así puedes compilar y verificar en cada etapa.

> ⚠️ En los bloques de código, la contraseña de la base de datos y el secreto JWT aparecen como **marcadores** (`<TU_PASSWORD>`, `<SECRETO_...>`). Reemplázalos por tus valores y **nunca los subas a GitHub**.

### Paso 1. Crear la base de datos

**Herramientas:** PostgreSQL, `psql` o pgAdmin.

**Justificación:** Hibernate crea las tablas (`ddl-auto: update`), pero **no crea la base de datos**. Debe existir antes de arrancar.

```sql
CREATE DATABASE dbsmartphone;
```

**Verificación:** `\l` en `psql` debe listar `dbsmartphone`.

---

### Paso 2. Crear el proyecto y el pom.xml

**Herramientas:** [Spring Initializr](https://start.spring.io) o el asistente de STS.

**Configuración:** Maven · Java 21 · Group `pe.utp` · Artifact `AppSmartPhones` · Packaging Jar. Dependencias: Spring Web (MVC), Thymeleaf, Spring Data JPA, PostgreSQL Driver, Validation, Spring Security. Después añade a mano `thymeleaf-extras-springsecurity6` y las tres de JJWT (no tienen versión gestionada por Spring Boot, por eso llevan `<version>0.12.6</version>`).

**Archivo `pom.xml`:**

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
	xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
	xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 http://maven.apache.org/xsd/maven-4.0.0.xsd">
	<modelVersion>4.0.0</modelVersion>
	<parent>
		<groupId>org.springframework.boot</groupId>
		<artifactId>spring-boot-starter-parent</artifactId>
		<version>4.0.5</version>
		<relativePath /> <!-- lookup parent from repository -->
	</parent>
	<groupId>pe.utp</groupId>
	<artifactId>AppSmartPhones</artifactId>
	<version>0.0.1-SNAPSHOT</version>
	<name>AppSmartPhones</name>
	<description>Smart Phones Application</description>
	
	<properties>
		<java.version>21</java.version>
	</properties>
	
	<dependencies>
		<dependency>
			<groupId>org.springframework.boot</groupId>
			<artifactId>spring-boot-starter-thymeleaf</artifactId>
		</dependency>
		<dependency>
			<groupId>org.springframework.boot</groupId>
			<artifactId>spring-boot-starter-webmvc</artifactId>
		</dependency>
		<dependency>
			<groupId>org.springframework.boot</groupId>
			<artifactId>spring-boot-starter-data-jpa</artifactId>
		</dependency>
		
		<dependency>
			<groupId>org.postgresql</groupId>
			<artifactId>postgresql</artifactId>
			<scope>runtime</scope>
		</dependency>
		
		<dependency>
			<groupId>org.springframework.boot</groupId>
			<artifactId>spring-boot-starter-validation</artifactId>
		</dependency>
		<dependency>
			<groupId>org.springframework.boot</groupId>
			<artifactId>spring-boot-starter-security</artifactId>
		</dependency>
		
		<dependency>
			<groupId>org.springframework.boot</groupId>
			<artifactId>spring-boot-starter-webmvc-test</artifactId>
			<scope>test</scope>
		</dependency>
		<dependency>
			<groupId>org.springframework.security</groupId>
			<artifactId>spring-security-test</artifactId>
			<scope>test</scope>
		</dependency>
		<dependency>
			<groupId>org.thymeleaf.extras</groupId>
			<artifactId>thymeleaf-extras-springsecurity6</artifactId>
		</dependency>
		
		<!-- JWT Dependencies -->
		<dependency>
			<groupId>io.jsonwebtoken</groupId>
			<artifactId>jjwt-api</artifactId>
			<version>0.12.6</version>
		</dependency>
		<dependency>
			<groupId>io.jsonwebtoken</groupId>
			<artifactId>jjwt-impl</artifactId>
			<version>0.12.6</version>
			<scope>runtime</scope>
		</dependency>
		<dependency>
			<groupId>io.jsonwebtoken</groupId>
			<artifactId>jjwt-jackson</artifactId>
			<version>0.12.6</version>
			<scope>runtime</scope>
		</dependency>
	</dependencies>

	<build>
		<plugins>
			<plugin>
				<groupId>org.springframework.boot</groupId>
				<artifactId>spring-boot-maven-plugin</artifactId>
			</plugin>
		</plugins>
	</build>
</project>
```

**Puntos clave:**

- `jjwt-impl` y `jjwt-jackson` van en scope `runtime`: solo se necesitan al ejecutar, el código compila contra `jjwt-api`.
- `postgresql` en `runtime` por la misma razón.

**Verificación:** `./mvnw -q compile` debe terminar sin errores.

---

### Paso 3. Configurar application.yml

**Archivo `src/main/resources/application.yml`:**

```yaml
spring:
  application:
    name: AppSmartPhones
  
  datasource:
    url: jdbc:postgresql://localhost:5432/dbsmartphone
    username: postgres
    password: <TU_PASSWORD>
    driver-class-name: org.postgresql.Driver
  
  jpa:
    database-platform: org.hibernate.dialect.PostgreSQLDialect
    hibernate:
      ddl-auto: update
    show-sql: true
    properties:
      hibernate:
        format_sql: true

server:
  port: 8089

jwt:
  secret: <SECRETO_DE_32_CARACTERES_O_MAS>
  expiration: 3600000
```

| Propiedad | Significado |
|---|---|
| `spring.datasource.*` | Conexión a PostgreSQL local |
| `ddl-auto: update` | Hibernate crea/ajusta tablas según las entidades (útil en desarrollo; en producción usar migraciones) |
| `show-sql` / `format_sql` | Imprime las consultas SQL formateadas en consola |
| `server.port: 8089` | La app queda en `http://localhost:8089` |
| `jwt.secret` | Clave HMAC. Debe tener **al menos 32 caracteres** (256 bits) para HS256 |
| `jwt.expiration` | Vida del token en milisegundos (`3600000` = 1 hora) |

**Verificación:** al arrancar no debe aparecer `Connection refused` ni `password authentication failed`.

---

### Paso 4. Clase principal

**Archivo `AppSmartPhonesApplication.java`:**

```java
package pe.utp;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class AppSmartPhonesApplication {

	public static void main(String[] args) {
		SpringApplication.run(AppSmartPhonesApplication.class, args);
	}

}
```

`@SpringBootApplication` activa el escaneo de componentes desde `pe.utp`, por eso todos los demás paquetes (`config`, `controller`, `model`...) deben colgar de ese paquete.

---

### Paso 5. Modelos (entidades)

**Herramientas:** JPA (`jakarta.persistence`) y Bean Validation (`jakarta.validation`).

**Justificación:** cada clase `@Entity` se convierte en una tabla; las anotaciones de validación se verifican automáticamente cuando el controlador usa `@Valid`.

#### 5.1 `Celular` — clave primaria natural

La clave primaria es el **número de serie** (`String`), no un id autogenerado. Por eso el formulario de edición lo deja de solo lectura.

| Campo | Validación |
|---|---|
| `numeroSerie` | Obligatorio, máx. 50 |
| `marca`, `modelo` | Obligatorios, máx. 100 |
| `megapixeles` | Entre 10 y 200 |
| `almacenamientoGB` | Entre 64 y 2048 |
| `fotoUrl` | Debe empezar por `http://` o `https://` |

```java
package pe.utp.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Entity
@Table(name="celulares")
public class Celular {
	@Id
	@Column(name="numero_serie",length = 50)
	@NotBlank(message="El número de serie es obligatorio")
	@Size(max=50, message="El número de serie no puede superar los 50 caracteres")
	private String numeroSerie;
	
	@Column(nullable=false,length = 100)
	@NotBlank(message="La marca es obligatoria")
	@Size(max=100, message="La marca no puede superar los 100 caracteres")
	private String marca;
	
	@Column(nullable=false,length = 100)
	@NotBlank(message="El modelo es obligatorio")
	@Size(max=100, message="El modelo no puede superar los 100 caracteres")
	private String modelo;
	
	@Column(nullable=false)
	@NotNull(message="Los megapixeles son obligatorios")
	@Min(value = 10, message="Los megapixeles deben ser al menos 10")
	@Max(value = 200, message="Los megapixeles no pueden superar 200")
	private int megapixeles;
	
	@Column(name="almacenamientoGB",nullable=false)
	@NotNull(message="El almacenamiento es obligatorio")
	@Min(value = 64, message="El almacenamiento mínimo es 64GB")
	@Max(value = 2048, message="El almacenamiento máximo es 2048GB")
	private int almacenamientoGB;
	
	@Column(name="foto_url")
	@Pattern(regexp="^(http|https)://.*$", message="La Url de la foto debe ser valida (http o https)")
	private String fotoUrl; // URL de la foto o nombre del archivo

	public Celular() {
	}

	public Celular(
			@NotBlank(message = "El número de serie es obligatorio") @Size(max = 50, message = "El número de serie no puede superar los 50 caracteres") String numeroSerie,
			@NotBlank(message = "La marca es obligatoria") @Size(max = 100, message = "La marca no puede superar los 100 caracteres") String marca,
			@NotBlank(message = "El modelo es obligatorio") @Size(max = 100, message = "El modelo no puede superar los 100 caracteres") String modelo,
			@NotNull(message = "Los megapixeles son obligatorios") @Min(value = 10, message = "Los megapixeles deben ser al menos 10") @Max(value = 200, message = "Los megapixeles no pueden superar 200") int megapixeles,
			@NotNull(message = "El almacenamiento es obligatorio") @Min(value = 64, message = "El almacenamiento mínimo es 64GB") @Max(value = 2048, message = "El almacenamiento máximo es 2048GB") int almacenamientoGB,
			@Pattern(regexp = "^(http|https)://.*$", message = "La Url de la foto debe ser valida (http o https)") String fotoUrl) {
		super();
		this.numeroSerie = numeroSerie;
		this.marca = marca;
		this.modelo = modelo;
		this.megapixeles = megapixeles;
		this.almacenamientoGB = almacenamientoGB;
		this.fotoUrl = fotoUrl;
	}





	// Getters y Setters
	public String getNumeroSerie() {
		return numeroSerie;
	}

	public void setNumeroSerie(String numeroSerie) {
		this.numeroSerie = numeroSerie;
	}

	public String getMarca() {
		return marca;
	}

	public void setMarca(String marca) {
		this.marca = marca;
	}

	public String getModelo() {
		return modelo;
	}

	public void setModelo(String modelo) {
		this.modelo = modelo;
	}

	public int getMegapixeles() {
		return megapixeles;
	}

	public void setMegapixeles(int megapixeles) {
		this.megapixeles = megapixeles;
	}

	public int getAlmacenamientoGB() {
		return almacenamientoGB;
	}

	public void setAlmacenamientoGB(int almacenamientoGB) {
		this.almacenamientoGB = almacenamientoGB;
	}

	public String getFotoUrl() {
		return fotoUrl;
	}

	public void setFotoUrl(String fotoUrl) {
		this.fotoUrl = fotoUrl;
	}
}
```

#### 5.2 `User` — entidad y `UserDetails` a la vez

Implementa `UserDetails`, así que Spring Security puede usarla directamente como usuario autenticado. El rol se guarda como texto (`USER` / `ADMIN`) y `getAuthorities()` le antepone `ROLE_`.

```java
package pe.utp.model;

import java.util.Collection;
import java.util.List;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "usuarios")
public class User implements UserDetails {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(unique = true, nullable = false, length = 50)
    @NotBlank(message = "El username es obligatorio")
    @Size(min = 3, max = 50, message = "El username debe tener entre 3 y 50 caracteres")
    private String username;
    
    @Column(nullable = false)
    @NotBlank(message = "La contraseña es obligatoria")
    private String password;
    
    @Column(name = "nombre_completo", length = 100)
    private String nombreCompleto;
    
    @Column(name = "email", length = 100)
    private String email;
    
    @Column(name = "rol", nullable = false)
    private String rol = "USER"; // USER, ADMIN
    
    @Column(name = "activo")
    private boolean activo = true;

    // Constructores
    public User() {
    }

    public User(String username, String password, String rol) {
        this.username = username;
        this.password = password;
        this.rol = rol;
    }

    // Getters y Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        this.nombreCompleto = nombreCompleto;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getRol() {
        return rol;
    }

    public void setRol(String rol) {
        this.rol = rol;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    // Métodos de UserDetails
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + this.rol));
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return this.activo;
    }
}
```

#### 5.3 `Reparacion` — relación muchos-a-uno con `Celular`

Cada reparación apunta a un celular mediante la FK `celular_numero_serie`. **No se usa todavía en ningún controlador.**

```java
package pe.utp.model;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

@Entity
@Table(name="reparaciones")
public class Reparacion {
	@Id
	@GeneratedValue(strategy =GenerationType.IDENTITY)
	private Long id;
	
	@ManyToOne
	@JoinColumn(name="celular_numero_serie")
	@NotNull(message="El celular es obligatorio")
	private Celular celular;
	
	@Column(nullable = false)
	@PastOrPresent(message = "La fecha de ingreso no puede ser futura")
	private LocalDate fechaIngreso;
	
	@Column(name="fecha_salida")
	@FutureOrPresent(message = "La fecha de salida no puede ser pasada")
	private LocalDate fechaSalida;
	
	@Column(columnDefinition = "TEXT")
	@Size(max=1000, message="El diagnostico no puede superar los 1000 caracteres")
	private String diagnostico;
	
	@Column(columnDefinition = "TEXT")
	@Size(max=1000, message="El trabajo realizado no puede superar los 1000 caracteres")
	private String trabajoRealizado;
	
	@Column(precision = 10, scale = 2)
	@DecimalMin(value="0.0",inclusive=true, message="El costo de reparacion no puede ser negativo")
	@DecimalMax(value="999999999.99",inclusive=true, message="El costo de reparacion exede el límite permitido")
	private BigDecimal costoReparacion;
	
	public Reparacion() {
		// TODO Auto-generated constructor stub
	}

	public Reparacion(Long id, @NotNull(message = "El celular es obligatorio") Celular celular,
			@PastOrPresent(message = "La fecha de ingreso no puede ser futura") LocalDate fechaIngreso,
			@FutureOrPresent(message = "La fecha de salida no puede ser pasada") LocalDate fechaSalida,
			@Size(max = 1000, message = "El diagnostico no puede superar los 1000 caracteres") String diagnostico,
			@Size(max = 1000, message = "El trabajo realizado no puede superar los 1000 caracteres") String trabajoRealizado,
			@DecimalMin(value = "0.0", inclusive = true, message = "El costo de reparacion no puede ser negativo") @DecimalMax(value = "999999999.99", inclusive = true, message = "El costo de reparacion exede el límite permitido") BigDecimal costoReparacion) {
		super();
		this.id = id;
		this.celular = celular;
		this.fechaIngreso = fechaIngreso;
		this.fechaSalida = fechaSalida;
		this.diagnostico = diagnostico;
		this.trabajoRealizado = trabajoRealizado;
		this.costoReparacion = costoReparacion;
	}



	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public Celular getCelular() {
		return celular;
	}

	public void setCelular(Celular celular) {
		this.celular = celular;
	}

	public LocalDate getFechaIngreso() {
		return fechaIngreso;
	}

	public void setFechaIngreso(LocalDate fechaIngreso) {
		this.fechaIngreso = fechaIngreso;
	}

	public LocalDate getFechaSalida() {
		return fechaSalida;
	}

	public void setFechaSalida(LocalDate fechaSalida) {
		this.fechaSalida = fechaSalida;
	}

	public String getDiagnostico() {
		return diagnostico;
	}

	public void setDiagnostico(String diagnostico) {
		this.diagnostico = diagnostico;
	}

	public String getTrabajoRealizado() {
		return trabajoRealizado;
	}

	public void setTrabajoRealizado(String trabajoRealizado) {
		this.trabajoRealizado = trabajoRealizado;
	}

	public BigDecimal getCostoReparacion() {
		return costoReparacion;
	}

	public void setCostoReparacion(BigDecimal costoReparacion) {
		this.costoReparacion = costoReparacion;
	}
	
	
}
```

**Verificación:** al arrancar la app (paso 13), en `psql` ejecuta `\dt`: deben existir `celulares`, `usuarios` y `reparaciones`.

---

### Paso 6. Repositorios

**Herramienta:** Spring Data JPA. Con extender `JpaRepository` ya se obtienen `findAll`, `save`, `count`, etc.; los métodos `findByX` / `existsByX` se generan por nombre.

```java
package pe.utp.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import pe.utp.model.Celular;

@Repository
public interface CelularRepository extends JpaRepository<Celular, String>{
	//Método para buscar por numero de serie
	Optional<Celular> findByNumeroSerie(String numeroSerie);
	//Verificar si existe
	boolean existsByNumeroSerie(String numeroSerie);
	
	//Eliminar por número serie
	@Modifying
	@Transactional
	@Query("DELETE FROM Celular c WHERE c.numeroSerie = :numeroSerie")
	void deleteByNumeroSerie(@Param("numeroSerie") String numeroSerie);
	
	//Metodos de busqueda personalizada
	List<Celular> findByMarca(String marca);
	//List<Celular> findAlmacenamientoGBGreaterThan(int almacenamiento);
}
```

```java
package pe.utp.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import pe.utp.model.User;

public interface UserRepository extends JpaRepository <User, Long> {
	Optional<User> findByUsername(String username);
	boolean existsByUsername(String username);
}
```

**Puntos clave:**

- `deleteByNumeroSerie` usa una consulta JPQL con `@Modifying` y `@Transactional` porque las consultas que modifican datos lo requieren.
- `UserRepository.existsByUsername` se usa para evitar usernames duplicados en el registro.

---

### Paso 7. Servicios

**Justificación:** los controladores no hablan con el repositorio directamente; pasan por la capa de servicio (aquí es una capa fina, pero facilita agregar reglas de negocio).

```java
package pe.utp.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import pe.utp.model.Celular;
import pe.utp.repository.CelularRepository;

@Service
public class CelularService {

    @Autowired
    private CelularRepository celularRepository;

    public List<Celular> listarTodos() {
        return celularRepository.findAll();
    }

    public Optional<Celular> buscarPorNumeroSerie(String numeroSerie) {
        return celularRepository.findByNumeroSerie(numeroSerie);
    }

    public void guardar(Celular celular) {
        celularRepository.save(celular);
    }

    public void actualizar(Celular celular) {
        celularRepository.save(celular);
    }

    public void eliminar(String numeroSerie) {
        celularRepository.deleteByNumeroSerie(numeroSerie);
    }

    public boolean existe(String numeroSerie) {
        return celularRepository.existsByNumeroSerie(numeroSerie);
    }
}
```

`CustomUserDetailsService` es el puente con Spring Security: dado un username, devuelve el `User` (que ya es `UserDetails`) o lanza `UsernameNotFoundException`.

```java
package pe.utp.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import pe.utp.model.User;
import pe.utp.repository.UserRepository;
@Service
public class CustomUserDetailsService implements UserDetailsService{
	@Autowired
	private UserRepository userRepository;
	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
		User user = userRepository.findByUsername(username)
				.orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado: "+username));
		return user;
	}
	
}
```

---

### Paso 8. Seguridad JWT

Son **cinco clases** en el paquete `pe.utp.security`. Cada una tiene una única responsabilidad:

| Clase | Responsabilidad |
|---|---|
| `JwtUtil` | Crear el token y leer/validar sus datos |
| `JwtCookieUtil` | Guardar, leer y borrar el token en la cookie |
| `JwtAuthenticationSuccessHandler` | Tras un login correcto: crear el token, entregarlo en cookie y redirigir según rol |
| `JwtAuthenticationFilter` | En cada request: leer la cookie y autenticar al usuario |
| `JwtLogoutSuccessHandler` | En logout: borrar la cookie y redirigir |

#### 8.1 `JwtUtil`

El token lleva: `subject` = username, claim `rol`, fecha de emisión y de expiración, firmado con HMAC-SHA usando la clave de `jwt.secret`.

```java
package pe.utp.security;

import java.util.Date;
import java.util.function.Function;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Component
public class JwtUtil {

    // 👇 VALORES POR DEFECTO DIRECTAMENTE EN EL CÓDIGO
    private static final String DEFAULT_SECRET = "<SECRETO_DE_32_CARACTERES_O_MAS>";
    private static final long DEFAULT_EXPIRATION = 3600000;

    // 👇 Spring intentará cargar del properties, si no, usa el valor por defecto
    @Value("${jwt.secret:" + DEFAULT_SECRET + "}")
    private String secret;

    @Value("${jwt.expiration:" + DEFAULT_EXPIRATION + "}")
    private long expirationMs;

    private SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(secret.getBytes());
    }

    public long getExpirationMs() {
        return expirationMs;
    }

    public String generarToken(String username, String rol) {
        Date ahora = new Date();
        Date expiracion = new Date(ahora.getTime() + expirationMs);

        return Jwts.builder()
                .subject(username)
                .claim("rol", rol)
                .issuedAt(ahora)
                .expiration(expiracion)
                .signWith(getSigningKey())
                .compact();
    }

    public String extraerUsername(String token) {
        return extraerClaim(token, Claims::getSubject);
    }

    public String extraerRol(String token) {
        return extraerTodosLosClaims(token).get("rol", String.class);
    }

    public Date extraerExpiracion(String token) {
        return extraerClaim(token, Claims::getExpiration);
    }

    private <T> T extraerClaim(String token, Function<Claims, T> resolver) {
        Claims claims = extraerTodosLosClaims(token);
        return resolver.apply(claims);
    }

    private Claims extraerTodosLosClaims(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public boolean esTokenValido(String token, String username) {
        try {
            String tokenUsername = extraerUsername(token);
            return tokenUsername.equals(username) && !esTokenExpirado(token);
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    public boolean esTokenExpirado(String token) {
        return extraerExpiracion(token).before(new Date());
    }
}
```

#### 8.2 `JwtCookieUtil`

Se eligió **cookie en vez de `localStorage` + cabecera `Authorization`** porque la navegación es de servidor (Thymeleaf, redirects): el navegador reenvía la cookie solo, sin JavaScript. La cookie es `HttpOnly` (JS no puede leerla), con `Path=/`.

```java
package pe.utp.security;

import org.springframework.stereotype.Component;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;

/**
 * Encapsula la lectura/escritura del JWT en una cookie HttpOnly.
 *
 * Se usa una cookie (en vez de localStorage + header Authorization) porque
 * el entorno gráfico es Thymeleaf con navegación tradicional (GET/POST y
 * redirects de servidor), así el navegador envía el token automáticamente
 * en cada request sin necesidad de JavaScript adicional.
 */
@Component
public class JwtCookieUtil {

    public static final String COOKIE_NAME = "jwt_token";

    /**
     * Crea la cookie que contiene el token.
     * secure=false para desarrollo local (http). En producción con HTTPS debe ser true.
     */
    public Cookie crearCookie(String token, int maxAgeSegundos) {
        Cookie cookie = new Cookie(COOKIE_NAME, token);
        cookie.setHttpOnly(true);
        cookie.setSecure(false);
        cookie.setPath("/");
        cookie.setMaxAge(maxAgeSegundos);
        return cookie;
    }

    /**
     * Cookie "vacía" con maxAge 0 para forzar al navegador a eliminarla (logout).
     */
    public Cookie crearCookieExpirada() {
        Cookie cookie = new Cookie(COOKIE_NAME, null);
        cookie.setHttpOnly(true);
        cookie.setPath("/");
        cookie.setMaxAge(0);
        return cookie;
    }

    public String extraerToken(HttpServletRequest request) {
        if (request.getCookies() == null) {
            return null;
        }
        for (Cookie cookie : request.getCookies()) {
            if (COOKIE_NAME.equals(cookie.getName())) {
                return cookie.getValue();
            }
        }
        return null;
    }
}
```

#### 8.3 `JwtAuthenticationSuccessHandler`

```java
package pe.utp.security;

import java.io.IOException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Se ejecuta justo después de que Spring Security valida usuario/contraseña
 * en el formulario de login (mismo flujo de formLogin que ya existía).
 * En vez de dejar la autenticación en la HttpSession, genera un JWT con el
 * rol del usuario y lo entrega en una cookie HttpOnly, y luego redirige
 * según el rol, igual que hacía el defaultSuccessUrl original.
 */
@Component
public class JwtAuthenticationSuccessHandler implements AuthenticationSuccessHandler {

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private JwtCookieUtil cookieUtil;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                         Authentication authentication) throws IOException, ServletException {

        String username = authentication.getName();

        String rol = authentication.getAuthorities().stream()
                .findFirst()
                .map(GrantedAuthority::getAuthority)
                .map(a -> a.replace("ROLE_", ""))
                .orElse("USER");

        String token = jwtUtil.generarToken(username, rol);
        int maxAgeSegundos = (int) (jwtUtil.getExpirationMs() / 1000);

        response.addCookie(cookieUtil.crearCookie(token, maxAgeSegundos));

        // Redirección según rol, equivalente al defaultSuccessUrl("/dashboard", true) anterior
        if ("ADMIN".equals(rol)) {
            response.sendRedirect("/admin/dashboard");
        } else {
            response.sendRedirect("/user/dashboard");
        }
    }
}
```

#### 8.4 `JwtAuthenticationFilter`

Hereda de `OncePerRequestFilter` (se ejecuta una vez por petición). Si el token es válido, construye un `UsernamePasswordAuthenticationToken` con el rol del claim; si no, deja la petición como anónima y Spring Security decidirá (normalmente redirige a `/login`).

```java
package pe.utp.security;

import java.io.IOException;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Filtro que se ejecuta en cada request: lee el JWT de la cookie, lo valida
 * y, si es correcto, autentica al usuario en el SecurityContext con el rol
 * incluido en el token (claim "rol").
 *
 * Con esto la aplicación deja de depender de la HttpSession para saber
 * quién es el usuario autenticado: cada request se autentica de forma
 * independiente a partir del token.
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private JwtCookieUtil cookieUtil;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                     FilterChain filterChain) throws ServletException, IOException {

        String token = cookieUtil.extraerToken(request);

        if (token != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            try {
                String username = jwtUtil.extraerUsername(token);

                if (username != null && jwtUtil.esTokenValido(token, username)) {
                    String rol = jwtUtil.extraerRol(token);

                    var authorities = List.of(new SimpleGrantedAuthority("ROLE_" + rol));
                    var authToken = new UsernamePasswordAuthenticationToken(username, null, authorities);
                    authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                    SecurityContextHolder.getContext().setAuthentication(authToken);
                }
            } catch (Exception e) {
                // Token corrupto, mal firmado o expirado: se ignora y la request
                // sigue como no autenticada. Si la ruta lo requiere, Spring Security
                // se encargará de redirigir a /login.
                SecurityContextHolder.clearContext();
            }
        }

        filterChain.doFilter(request, response);
    }
}
```

#### 8.5 `JwtLogoutSuccessHandler`

```java
package pe.utp.security;

import java.io.IOException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.logout.LogoutSuccessHandler;
import org.springframework.stereotype.Component;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Al cerrar sesión ya no hay HttpSession que invalidar (estamos en modo
 * STATELESS); lo único que hay que hacer es borrar la cookie que contiene
 * el JWT y redirigir al login, igual que el comportamiento anterior.
 */
@Component
public class JwtLogoutSuccessHandler implements LogoutSuccessHandler {

    @Autowired
    private JwtCookieUtil cookieUtil;

    @Override
    public void onLogoutSuccess(HttpServletRequest request, HttpServletResponse response,
                                 Authentication authentication) throws IOException, ServletException {
        response.addCookie(cookieUtil.crearCookieExpirada());
        response.sendRedirect("/login?logout");
    }
}
```

**Verificación:** el proyecto debe compilar (`./mvnw -q compile`).

---

### Paso 9. SecurityConfig

Es el centro de la seguridad. Define:

1. **STATELESS:** no se crea `HttpSession`.
2. **CSRF desactivado:** el comentario del código lo justifica por el modelo stateless y la cookie HttpOnly.
3. **Reglas de autorización** (de lo más específico a lo más general; el orden importa).
4. **`formLogin`** con página propia `/login` y el handler que genera el JWT.
5. **`logout`** en `/logout` con el handler que borra la cookie.
6. **`addFilterBefore`:** el filtro JWT se ejecuta antes de `UsernamePasswordAuthenticationFilter`.
7. **`PasswordEncoder`** con BCrypt.

```java
package pe.utp.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import pe.utp.security.JwtAuthenticationFilter;
import pe.utp.security.JwtAuthenticationSuccessHandler;
import pe.utp.security.JwtLogoutSuccessHandler;
import pe.utp.service.CustomUserDetailsService;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Autowired
    private CustomUserDetailsService userDetailsService;

    @Autowired
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @Autowired
    private JwtAuthenticationSuccessHandler jwtAuthenticationSuccessHandler;

    @Autowired
    private JwtLogoutSuccessHandler jwtLogoutSuccessHandler;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            // La app ya no depende de HttpSession para mantener la autenticación:
            // cada request se autentica sola a partir del JWT en la cookie.
            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            // CSRF clásico depende de que el token viva en la sesión; al ser stateless
            // se desactiva. La cookie del JWT es HttpOnly (no accesible por JS) y
            // SameSite=Lax (ver JwtCookieUtil) para mitigar CSRF.
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(authorize -> authorize
                // Recursos estáticos (todos pueden acceder)
                .requestMatchers("/css/**", "/js/**", "/images/**", "/webjars/**").permitAll()
                // Páginas públicas (sin autenticación)
                .requestMatchers("/login", "/registro").permitAll()

                // ✅ RUTAS PARA ADMIN (solo rol ADMIN)
                .requestMatchers("/admin/**").hasRole("ADMIN")
                .requestMatchers("/celulares/nuevo").hasRole("ADMIN")
                .requestMatchers("/celulares/editar/**").hasRole("ADMIN")
                .requestMatchers("/celulares/actualizar").hasRole("ADMIN")
                .requestMatchers("/celulares/eliminar/**").hasRole("ADMIN")
                .requestMatchers("/celulares/guardar").hasRole("ADMIN")

                // ✅ RUTAS PARA USER (cualquier usuario autenticado)
                .requestMatchers("/celulares/lista").hasAnyRole("USER", "ADMIN")
                .requestMatchers("/celulares/ver/**").hasAnyRole("USER", "ADMIN")
                .requestMatchers("/user/**").hasAnyRole("USER", "ADMIN")

                // Cualquier otra ruta requiere autenticación
                .anyRequest().authenticated()
            )
            .userDetailsService(userDetailsService)
            .formLogin(form -> form
                .loginPage("/login")
                // En vez de defaultSuccessUrl, este handler genera el JWT,
                // lo guarda en cookie y redirige según el rol.
                .successHandler(jwtAuthenticationSuccessHandler)
                .permitAll()
            )
            .logout(logout -> logout
                .logoutUrl("/logout")
                // Borra la cookie del JWT (ya no hay sesión que invalidar)
                .logoutSuccessHandler(jwtLogoutSuccessHandler)
                .permitAll()
            )
            // Este filtro corre en cada request ANTES del filtro de login por
            // formulario: si ya viene un JWT válido en la cookie, autentica
            // directamente sin pasar de nuevo por usuario/contraseña.
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
```

**Verificación:** con la app corriendo, abrir `http://localhost:8089/celulares/lista` sin sesión debe redirigir a `/login`.

---

### Paso 10. WebConfig e interceptor

`WebConfig` registra `UserInterceptor` en todas las rutas, excluyendo estáticos, `/login` y `/registro`.

```java
package pe.utp.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Autowired
    private UserInterceptor userInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(userInterceptor)
                .addPathPatterns("/**")  // Aplica a todas las rutas
                .excludePathPatterns("/css/**", "/js/**", "/images/**", "/webjars/**", "/login", "/registro");
    }
}
```

```java
package pe.utp.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import pe.utp.model.User;
import pe.utp.repository.UserRepository;

@Component
public class UserInterceptor implements HandlerInterceptor {

    @Autowired
    private UserRepository userRepository;

    @Override
    public void postHandle(HttpServletRequest request, HttpServletResponse response, Object handler,
                           ModelAndView modelAndView) throws Exception {
        
        // Si hay una vista y no es una redirección
        if (modelAndView != null && !modelAndView.getViewName().startsWith("redirect:")) {
            // Obtener autenticación
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            
            if (authentication != null && authentication.isAuthenticated() 
                && !authentication.getPrincipal().equals("anonymousUser")) {
                
                // Buscar usuario en base de datos
                User user = userRepository.findByUsername(authentication.getName()).orElse(null);
                if (user != null) {
                    modelAndView.addObject("user", user);
                }
                
                // Añadir flag esAdmin
                boolean esAdmin = authentication.getAuthorities().stream()
                                    .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
                modelAndView.addObject("esAdmin", esAdmin);
            }
        }
    }
}
```

---

### Paso 11. Controladores

| Controlador | Responsabilidad |
|---|---|
| `LoginController` | Devuelve la vista `login` |
| `RegistroController` | Alta de usuarios: valida, comprueba duplicados, cifra con BCrypt, fija rol `USER` y `activo = true` |
| `DashboardController` | `/` y `/dashboard`: redirecciones según autenticación y rol |
| `UserController` | `/user/dashboard`: reutiliza `lista.html` con `esAdmin = false` |
| `AdminController` | Panel, lista de celulares y lista de usuarios |
| `CelularController` | CRUD de celulares con validación |

#### 11.1 `LoginController`

```java
package pe.utp.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class LoginController {

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    // Nota: ya no se mapea /logout aquí. Spring Security intercepta esa ruta
    // antes de llegar al DispatcherServlet y usa JwtLogoutSuccessHandler
    // (ver SecurityConfig) para borrar la cookie del JWT y redirigir.
}
```

#### 11.2 `RegistroController`

```java
package pe.utp.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;
import pe.utp.model.User;
import pe.utp.repository.UserRepository;

@Controller
public class RegistroController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @GetMapping("/registro")
    public String mostrarFormularioRegistro(Model model) {
        model.addAttribute("user", new User());
        return "registro";
    }

    @PostMapping("/registro")
    public String registrarUsuario(@Valid @ModelAttribute("user") User user, 
                                   BindingResult result,
                                   RedirectAttributes redirectAttributes) {
        // Verificar si el usuario ya existe
        if (userRepository.existsByUsername(user.getUsername())) {
            result.rejectValue("username", "error.user", "El nombre de usuario ya está en uso");
        }

        if (result.hasErrors()) {
            return "registro";
        }

        // Encriptar contraseña
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setRol("USER");
        user.setActivo(true);
        
        userRepository.save(user);
        
        redirectAttributes.addFlashAttribute("mensaje", "Usuario registrado correctamente");
        return "redirect:/login";
    }
}
```

#### 11.3 `DashboardController`

```java
package pe.utp.controller;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {

    @GetMapping("/dashboard")
    public String dashboard(Authentication authentication) {
        if (authentication.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_ADMIN"))) {
            return "redirect:/admin/dashboard";
        }
        // USER → redirige a /user/dashboard que muestra lista.html
        return "redirect:/user/dashboard";
    }
    
    @GetMapping("/")
    public String home(Authentication authentication) {
        if (authentication != null && authentication.isAuthenticated()) {
            return "redirect:/dashboard";
        }
        return "redirect:/login";
    }
}
```

#### 11.4 `UserController`

```java
package pe.utp.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import pe.utp.model.User;
import pe.utp.repository.UserRepository;
import pe.utp.service.CelularService;

@Controller
@RequestMapping("/user")
public class UserController {

    @Autowired
    private CelularService celularService;
    
    @Autowired
    private UserRepository userRepository;

    @GetMapping("/dashboard")
    public String dashboard(Model model, Authentication authentication) {
        // Obtener usuario actual
        User user = userRepository.findByUsername(authentication.getName()).orElse(null);
        model.addAttribute("user", user);
        
        // Redirigir a la lista con flag esAdmin = false
        model.addAttribute("celulares", celularService.listarTodos());
        model.addAttribute("esAdmin", false);  // ✅ IMPORTANTE: oculta botones de admin
        
        return "lista";  // ✅ Reutiliza lista.html
    }
}
```

#### 11.5 `AdminController`

```java
package pe.utp.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import pe.utp.model.User;
import pe.utp.repository.UserRepository;
import pe.utp.service.CelularService;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private CelularService celularService;
    
    @Autowired
    private UserRepository userRepository;

    @GetMapping("/dashboard")
    public String dashboard(Model model, Authentication authentication) {
        User user = userRepository.findByUsername(authentication.getName()).orElse(null);
        model.addAttribute("user", user);
        
        // Estadísticas
        model.addAttribute("totalCelulares", celularService.listarTodos().size());
        model.addAttribute("totalUsuarios", userRepository.count());
        model.addAttribute("ultimosCelulares", celularService.listarTodos()
                .stream().limit(5).toList());
        
        return "admin/dashboard";
    }
    
    @GetMapping("/celulares")
    public String listarCelulares(Model model) {
        model.addAttribute("celulares", celularService.listarTodos());
        model.addAttribute("esAdmin", true);  // ✅ ADMIN ve todos los botones
        return "lista";  // ✅ Reutiliza lista.html
    }
    
    @GetMapping("/usuarios")
    public String listarUsuarios(Model model) {
        model.addAttribute("usuarios", userRepository.findAll());
        return "admin/usuarios";
    }
}
```

#### 11.6 `CelularController`

Regla de oro de la validación: **`BindingResult` va inmediatamente después del parámetro con `@Valid`**. Si hay errores, se devuelve la misma vista del formulario y Thymeleaf muestra los mensajes.

```java
package pe.utp.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;
import pe.utp.model.Celular;
import pe.utp.service.CelularService;

@Controller
@RequestMapping("/celulares")
public class CelularController {

	@Autowired
	private CelularService celularService;

	@GetMapping("/lista")
	public String listarCelulares(Model model) {
		model.addAttribute("celulares", celularService.listarTodos());
		return "lista";
	}

	@GetMapping("/nuevo")
	public String mostrarFormularioNuevo(Model model) {
		model.addAttribute("celular", new Celular());
		model.addAttribute("accion", "nuevo");
		return "formulario";
	}

    @PostMapping("/guardar")
    public String guardarCelular(
            @Valid @ModelAttribute("celular") Celular celular,  //Agregar @Valid
            BindingResult result,  // Agregar BindingResult (SIEMPRE junto a @Valid)
            Model model,
            RedirectAttributes redirectAttributes) {
        
        // Verificar errores de validación
        if (result.hasErrors()) {
            model.addAttribute("accion", "nuevo");
            return "formulario";  // Vuelve al formulario mostrando los errores
        }
        
        // Verificar si ya existe
        if (celularService.existe(celular.getNumeroSerie())) {
            result.rejectValue("numeroSerie", "error.celular", "Ya existe un celular con ese número de serie");
            model.addAttribute("accion", "nuevo");
            return "formulario";
        }

        //Guardar si todo está bien
        celularService.guardar(celular);
        redirectAttributes.addFlashAttribute("mensaje", "Celular guardado exitosamente");
        return "redirect:/celulares/lista";
    }

	@GetMapping("/editar/{numeroSerie}")
	public String mostrarFormularioEditar(@PathVariable String numeroSerie, Model model) {
		Celular celular = celularService.buscarPorNumeroSerie(numeroSerie)
				.orElseThrow(() -> new IllegalArgumentException("Celular no encontrado: " + numeroSerie));
		model.addAttribute("celular", celular);
		model.addAttribute("accion", "editar");
		return "formulario";
	}

    @PostMapping("/actualizar")
    public String actualizarCelular(
            @Valid @ModelAttribute("celular") Celular celular,  //Agregar @Valid
            BindingResult result,  //Agregar BindingResult
            RedirectAttributes redirectAttributes) {
        
        // Verificar errores de validación
        if (result.hasErrors()) {
            return "formulario";  // Vuelve al formulario mostrando los errores
        }
        
        celularService.actualizar(celular);
        redirectAttributes.addFlashAttribute("mensaje", "Celular actualizado exitosamente");
        return "redirect:/celulares/lista";
    }

	@GetMapping("/eliminar/{numeroSerie}")
	public String eliminarCelular(@PathVariable String numeroSerie, RedirectAttributes redirectAttributes) {
		celularService.eliminar(numeroSerie);
		redirectAttributes.addFlashAttribute("mensaje", "Celular eliminado exitosamente");
		return "redirect:/celulares/lista";
	}

	@GetMapping("/ver/{numeroSerie}")
	public String verDetalle(@PathVariable String numeroSerie, Model model) {
		Celular celular = celularService.buscarPorNumeroSerie(numeroSerie)
				.orElseThrow(() -> new IllegalArgumentException("Celular no encontrado: " + numeroSerie));
		model.addAttribute("celular", celular);
		return "ver";
	}
}
```

---

### Paso 12. Vistas Thymeleaf

Todas viven en `src/main/resources/templates/` y cargan Bootstrap 5.1.3 y Font Awesome 6.0.0 por CDN (no hay archivos en `static/`).

| Vista | Usada por | Detalles |
|---|---|---|
| `login.html` | `/login` | Mensajes de error, logout y registro exitoso; spinner al enviar; alertas que se auto-cierran a los 5 s |
| `registro.html` | `/registro` | Formulario enlazado a `User` con `th:field` y errores por campo |
| `lista.html` | `/celulares/lista`, `/user/dashboard`, `/admin/celulares` | Tabla de celulares; botones de admin con `th:if="${esAdmin}"` |
| `formulario.html` | `/celulares/nuevo`, `/celulares/editar/{id}` | Una sola vista para alta y edición, controlada por la variable `accion` |
| `ver.html` | `/celulares/ver/{id}` | Detalle con foto |
| `admin/dashboard.html` | `/admin/dashboard` | Sidebar, tarjetas de estadísticas y últimos celulares |
| `admin/usuarios.html` | `/admin/usuarios` | Tabla de usuarios con insignias de rol y estado |

**Expresiones Thymeleaf usadas:** `th:text`, `th:if` / `th:unless`, `th:each`, `th:href="@{...}"`, `th:action`, `th:object`, `th:field`, `th:classappend`, `th:block`, y utilidades `#fields.hasErrors(...)` / `#fields.errors(...)`.

<details>
<summary><strong>📄 login.html</strong></summary>

```html
<!DOCTYPE html>
<html xmlns:th="http://www.thymeleaf.org">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Iniciar Sesión - SmartPhones</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.1.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.0.0/css/all.min.css" rel="stylesheet">
</head>
<body class="bg-light d-flex align-items-center" style="min-height: 100vh;">
    <div class="container">
        <div class="row justify-content-center">
            <div class="col-md-6 col-lg-5">
                <!-- Tarjeta de login -->
                <div class="card shadow-lg border-0 rounded-4">
                    <!-- Header -->
                    <div class="card-header bg-white text-center border-0 pt-4 pb-0">
                        <div class="display-1 mb-2">📱</div>
                        <h3 class="fw-bold text-dark">SmartPhones</h3>
                        <p class="text-muted small">Sistema de Gestión de Celulares</p>
                    </div>
                    
                    <!-- Body -->
                    <div class="card-body p-4">
                        <!-- Mensaje de error -->
                        <div th:if="${param.error}" class="alert alert-danger alert-dismissible fade show" role="alert">
                            <i class="fas fa-exclamation-circle me-2"></i>
                            Usuario o contraseña incorrectos. Por favor, intente nuevamente.
                            <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
                        </div>
                        
                        <!-- Mensaje de logout -->
                        <div th:if="${param.logout}" class="alert alert-success alert-dismissible fade show" role="alert">
                            <i class="fas fa-check-circle me-2"></i>
                            Has cerrado sesión correctamente.
                            <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
                        </div>
                        
                        <!-- Mensaje de registro exitoso -->
                        <div th:if="${mensaje}" class="alert alert-success alert-dismissible fade show" role="alert">
                            <i class="fas fa-check-circle me-2"></i>
                            <span th:text="${mensaje}"></span>
                            <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
                        </div>

                        <!-- Formulario de Login -->
                        <form th:action="@{/login}" method="post">
                            <div class="mb-3 position-relative">
                                <i class="fas fa-user position-absolute top-50 start-0 translate-middle-y ms-3 text-secondary"></i>
                                <input type="text" 
                                       id="username" 
                                       name="username" 
                                       class="form-control ps-5" 
                                       placeholder="Usuario" 
                                       required 
                                       autofocus>
                            </div>
                            
                            <div class="mb-3 position-relative">
                                <i class="fas fa-lock position-absolute top-50 start-0 translate-middle-y ms-3 text-secondary"></i>
                                <input type="password" 
                                       id="password" 
                                       name="password" 
                                       class="form-control ps-5" 
                                       placeholder="Contraseña" 
                                       required>
                            </div>
                            
                            <div class="mb-3 form-check">
                                <input type="checkbox" class="form-check-input" id="remember-me" name="remember-me">
                                <label class="form-check-label" for="remember-me">Recordarme</label>
                            </div>

                            <button type="submit" class="btn btn-primary w-100 py-2 fw-bold" id="loginButton">
                                <i class="fas fa-sign-in-alt me-2"></i>
                                Iniciar Sesión
                            </button>
                        </form>
                       
                        <!-- Enlace a registro -->
                        <div class="mt-3 text-center">
                            <i class="fas fa-user-plus me-1 text-secondary"></i>
                            ¿No tienes cuenta? <a href="/registro" class="text-primary fw-bold text-decoration-none">Regístrate aquí</a>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    </div>

    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.1.3/dist/js/bootstrap.bundle.min.js"></script>
    <script>
        // Mostrar spinner al hacer submit
        document.querySelector('form').addEventListener('submit', function() {
            const button = document.getElementById('loginButton');
            button.innerHTML = '<span class="spinner-border spinner-border-sm me-2" role="status" aria-hidden="true"></span> Iniciando sesión...';
            button.disabled = true;
        });

        // Auto-cerrar alertas después de 5 segundos
        document.addEventListener('DOMContentLoaded', function() {
            setTimeout(function() {
                const alerts = document.querySelectorAll('.alert');
                alerts.forEach(function(alert) {
                    alert.style.transition = 'opacity 0.5s ease';
                    alert.style.opacity = '0';
                    setTimeout(function() {
                        alert.remove();
                    }, 500);
                });
            }, 5000);
        });

        // Permite presionar Enter para submit
        document.addEventListener('keypress', function(e) {
            if (e.key === 'Enter') {
                const form = document.querySelector('form');
                if (form) {
                    form.submit();
                }
            }
        });
    </script>
</body>
</html>
```

</details>

<details>
<summary><strong>📄 registro.html</strong></summary>

```html
<!DOCTYPE html>
<html xmlns:th="http://www.thymeleaf.org">
<head>
    <meta charset="UTF-8">
    <title>Registro de Usuario</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.1.3/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body>
    <div class="container mt-5">
        <div class="row justify-content-center">
            <div class="col-md-6">
                <div class="card">
                    <div class="card-header bg-success text-white">
                        <h4>📝 Registrar Nuevo Usuario</h4>
                    </div>
                    <div class="card-body">
                        <form th:action="@{/registro}" th:object="${user}" method="post">
                            <div class="mb-3">
                                <label for="username" class="form-label">Usuario</label>
                                <input type="text" th:field="*{username}" class="form-control" required>
                                <div th:if="${#fields.hasErrors('username')}" class="text-danger">
                                    <span th:each="err : ${#fields.errors('username')}" th:text="${err}"></span>
                                </div>
                            </div>

                            <div class="mb-3">
                                <label for="password" class="form-label">Contraseña</label>
                                <input type="password" th:field="*{password}" class="form-control" required>
                                <div th:if="${#fields.hasErrors('password')}" class="text-danger">
                                    <span th:each="err : ${#fields.errors('password')}" th:text="${err}"></span>
                                </div>
                            </div>

                            <div class="mb-3">
                                <label for="nombreCompleto" class="form-label">Nombre Completo</label>
                                <input type="text" th:field="*{nombreCompleto}" class="form-control">
                            </div>

                            <div class="mb-3">
                                <label for="email" class="form-label">Email</label>
                                <input type="email" th:field="*{email}" class="form-control">
                            </div>

                            <div class="d-flex justify-content-between">
                                <a href="/login" class="btn btn-secondary">Volver al Login</a>
                                <button type="submit" class="btn btn-success">Registrarse</button>
                            </div>
                        </form>
                    </div>
                </div>
            </div>
        </div>
    </div>
</body>
</html>
```

</details>

<details>
<summary><strong>📄 lista.html</strong></summary>

```html
<!DOCTYPE html>
<html xmlns:th="http://www.thymeleaf.org">
<head>
    <meta charset="UTF-8">
    <title>Lista de Celulares</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.1.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.0.0/css/all.min.css" rel="stylesheet">
</head>
<body>
    <div class="container mt-5">
        <div class="d-flex justify-content-between align-items-center mb-4">
            <h1 class="mb-0">📱 Lista de Celulares</h1>
            <div>
                <!-- ✅ Mostrar nombre del usuario -->
                <span th:if="${user}" class="badge bg-primary p-2 me-2">
                    <i class="fas fa-user me-1"></i> 
                    <span th:text="${user.nombreCompleto != null ? user.nombreCompleto : user.username}"></span>
                </span>
                <span th:unless="${user}" class="badge bg-secondary p-2 me-2">
                    <i class="fas fa-user me-1"></i> Invitado
                </span>
                
                <!-- ✅ BOTÓN DASHBOARD - SOLO PARA ADMIN -->
                <a th:if="${esAdmin}" href="/admin/dashboard" class="btn btn-success">
                    <i class="fas fa-tachometer-alt me-1"></i> Dashboard
                </a>
                
                <!-- ✅ Botón Nuevo Celular SOLO para ADMIN -->
                <a th:if="${esAdmin}" href="/celulares/nuevo" class="btn btn-primary">
                    <i class="fas fa-plus me-1"></i> Nuevo Celular
                </a>
                
                <!-- ✅ Botón cerrar sesión -->
                <a href="/logout" class="btn btn-outline-danger">
                    <i class="fas fa-sign-out-alt me-1"></i> Salir
                </a>
            </div>
        </div>
        
        <!-- Mensajes flash -->
        <div th:if="${mensaje}" class="alert alert-success alert-dismissible fade show" role="alert">
            <span th:text="${mensaje}"></span>
            <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
        </div>
        
        <div th:if="${error}" class="alert alert-danger alert-dismissible fade show" role="alert">
            <span th:text="${error}"></span>
            <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
        </div>
        
        <!-- Tabla de celulares -->
        <table class="table table-striped table-bordered">
            <thead class="table-dark">
                <tr>
                    <th>Número de Serie</th>
                    <th>Marca</th>
                    <th>Modelo</th>
                    <th>Megapixeles</th>
                    <th>Almacenamiento (GB)</th>
                    <th>Foto</th>
                    <th>Acciones</th>
                </tr>
            </thead>
            <tbody>
                <tr th:each="celular : ${celulares}">
                    <td th:text="${celular.numeroSerie}"></td>
                    <td th:text="${celular.marca}"></td>
                    <td th:text="${celular.modelo}"></td>
                    <td th:text="${celular.megapixeles}"></td>
                    <td th:text="${celular.almacenamientoGB}"></td>
                    <td>
                        <img th:if="${celular.fotoUrl}" th:src="${celular.fotoUrl}" 
                             style="width: 50px; height: 50px; object-fit: cover;" 
                             class="img-thumbnail" alt="Foto">
                        <span th:unless="${celular.fotoUrl}">Sin foto</span>
                    </td>
                    <td>
                        <a th:href="@{/celulares/ver/{id}(id=${celular.numeroSerie})}" 
                           class="btn btn-info btn-sm">
                           <i class="fas fa-eye"></i> Ver
                        </a>
                        
                        <!-- ✅ Botones de editar/eliminar SOLO para ADMIN -->
                        <th:block th:if="${esAdmin}">
                            <a th:href="@{/celulares/editar/{id}(id=${celular.numeroSerie})}" 
                               class="btn btn-warning btn-sm">
                               <i class="fas fa-edit"></i> Editar
                            </a>
                            <a th:href="@{/celulares/eliminar/{id}(id=${celular.numeroSerie})}" 
                               class="btn btn-danger btn-sm" 
                               onclick="return confirm('¿Está seguro de eliminar este celular?')">
                               <i class="fas fa-trash"></i> Eliminar
                            </a>
                        </th:block>
                    </td>
                </tr>
                <tr th:if="${celulares.empty}">
                    <td colspan="7" class="text-center">No hay celulares registrados</td>
                </tr>
            </tbody>
        </table>
    </div>
    
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.1.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
```

</details>

<details>
<summary><strong>📄 formulario.html</strong></summary>

```html
<!DOCTYPE html>
<html xmlns:th="http://www.thymeleaf.org">
<head>
    <meta charset="UTF-8">
    <title th:text="${accion == 'nuevo'} ? 'Nuevo Celular' : 'Editar Celular'"></title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.1.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.0.0/css/all.min.css" rel="stylesheet">
    <style>
        .error-message {
            color: #dc3545;
            font-size: 0.875em;
            margin-top: 0.25rem;
        }
        .is-invalid {
            border-color: #dc3545;
        }
        .alert-danger ul {
            margin-bottom: 0;
        }
    </style>
</head>
<body>
    <div class="container mt-5">
        <div class="row justify-content-center">
            <div class="col-md-6">
                <!-- Header con nombre de usuario -->
                <div class="d-flex justify-content-between align-items-center mb-3">
                    <h3 th:text="${accion == 'nuevo'} ? 'Registrar Nuevo Celular' : 'Editar Celular'"></h3>
                    <div>
                        <span th:if="${user}" class="badge bg-primary p-2">
                            <i class="fas fa-user me-1"></i> 
                            <span th:text="${user.nombreCompleto != null ? user.nombreCompleto : user.username}"></span>
                        </span>
                    </div>
                </div>
                
                <div class="card">
                    <div class="card-body">
                        <!-- Mostrar mensajes flash (success) -->
                        <div th:if="${mensaje}" class="alert alert-success alert-dismissible fade show" role="alert">
                            <span th:text="${mensaje}"></span>
                            <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
                        </div>
                        
                        <form th:action="${accion == 'nuevo'} ? '/celulares/guardar' : '/celulares/actualizar'" 
                              th:object="${celular}" method="post">
                            
                            <!-- Mostrar errores globales del formulario -->
                            <div th:if="${#fields.hasGlobalErrors()}" class="alert alert-danger">
                                <ul>
                                    <li th:each="err : ${#fields.globalErrors()}" th:text="${err}"></li>
                                </ul>
                            </div>
                            
                            <!-- Campo: Número de Serie -->
                            <div class="mb-3">
                                <label for="numeroSerie" class="form-label">Número de Serie:</label>
                                <input type="text" th:field="*{numeroSerie}" 
                                       th:classappend="${#fields.hasErrors('numeroSerie')} ? 'is-invalid' : ''"
                                       class="form-control" required th:readonly="${accion == 'editar'}">
                                <div th:if="${#fields.hasErrors('numeroSerie')}" class="error-message">
                                    <span th:each="err : ${#fields.errors('numeroSerie')}" th:text="${err}"></span>
                                </div>
                                <small class="text-muted" th:if="${accion == 'editar'}">El número de serie no se puede modificar</small>
                            </div>
                            
                            <!-- Campo: Marca -->
                            <div class="mb-3">
                                <label for="marca" class="form-label">Marca:</label>
                                <input type="text" th:field="*{marca}" 
                                       th:classappend="${#fields.hasErrors('marca')} ? 'is-invalid' : ''"
                                       class="form-control" required>
                                <div th:if="${#fields.hasErrors('marca')}" class="error-message">
                                    <span th:each="err : ${#fields.errors('marca')}" th:text="${err}"></span>
                                </div>
                            </div>
                            
                            <!-- Campo: Modelo -->
                            <div class="mb-3">
                                <label for="modelo" class="form-label">Modelo:</label>
                                <input type="text" th:field="*{modelo}" 
                                       th:classappend="${#fields.hasErrors('modelo')} ? 'is-invalid' : ''"
                                       class="form-control" required>
                                <div th:if="${#fields.hasErrors('modelo')}" class="error-message">
                                    <span th:each="err : ${#fields.errors('modelo')}" th:text="${err}"></span>
                                </div>
                            </div>
                            
                            <!-- Campo: Megapixeles -->
                            <div class="mb-3">
                                <label for="megapixeles" class="form-label">Megapixeles de Cámara:</label>
                                <input type="number" th:field="*{megapixeles}" 
                                       th:classappend="${#fields.hasErrors('megapixeles')} ? 'is-invalid' : ''"
                                       class="form-control" required min="0" step="1">
                                <div th:if="${#fields.hasErrors('megapixeles')}" class="error-message">
                                    <span th:each="err : ${#fields.errors('megapixeles')}" th:text="${err}"></span>
                                </div>
                            </div>
                            
                            <!-- Campo: Almacenamiento -->
                            <div class="mb-3">
                                <label for="almacenamientoGB" class="form-label">Almacenamiento (GB):</label>
                                <input type="number" th:field="*{almacenamientoGB}" 
                                       th:classappend="${#fields.hasErrors('almacenamientoGB')} ? 'is-invalid' : ''"
                                       class="form-control" required min="0" step="1">
                                <div th:if="${#fields.hasErrors('almacenamientoGB')}" class="error-message">
                                    <span th:each="err : ${#fields.errors('almacenamientoGB')}" th:text="${err}"></span>
                                </div>
                            </div>
                            
                            <!-- Campo: Foto URL -->
                            <div class="mb-3">
                                <label for="fotoUrl" class="form-label">URL de la Foto:</label>
                                <input type="url" th:field="*{fotoUrl}" 
                                       th:classappend="${#fields.hasErrors('fotoUrl')} ? 'is-invalid' : ''"
                                       class="form-control" placeholder="https://ejemplo.com/foto.jpg">
                                <div th:if="${#fields.hasErrors('fotoUrl')}" class="error-message">
                                    <span th:each="err : ${#fields.errors('fotoUrl')}" th:text="${err}"></span>
                                </div>
                                <small class="text-muted">Ingrese una URL válida de la imagen del celular</small>
                            </div>
                            
                            <div class="d-flex justify-content-between">
                                <div>
                                    <a href="/celulares/lista" class="btn btn-secondary">
                                        <i class="fas fa-arrow-left"></i> Cancelar
                                    </a>
                                    <!-- ✅ Botón Dashboard SOLO para ADMIN -->
                                    <a th:if="${esAdmin}" href="/admin/dashboard" class="btn btn-success">
                                        <i class="fas fa-tachometer-alt"></i> Dashboard
                                    </a>
                                </div>
                                <button type="submit" class="btn btn-primary">
                                    <i class="fas fa-save"></i> Guardar
                                </button>
                            </div>
                        </form>
                    </div>
                </div>
            </div>
        </div>
    </div>
    
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.1.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
```

</details>

<details>
<summary><strong>📄 ver.html</strong></summary>

```html
<!DOCTYPE html>
<html xmlns:th="http://www.thymeleaf.org">
<head>
    <meta charset="UTF-8">
    <title>Detalle del Celular</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.1.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.0.0/css/all.min.css" rel="stylesheet">
</head>
<body>
    <div class="container mt-5">
        <div class="row justify-content-center">
            <div class="col-md-6">
                <!-- Header con nombre de usuario -->
                <div class="d-flex justify-content-between align-items-center mb-3">
                    <h3>Detalle del Celular</h3>
                    <div>
                        <span th:if="${user}" class="badge bg-primary p-2">
                            <i class="fas fa-user me-1"></i> 
                            <span th:text="${user.nombreCompleto != null ? user.nombreCompleto : user.username}"></span>
                        </span>
                    </div>
                </div>
                
                <div class="card">
                    <div class="card-body">
                        <div class="text-center mb-4">
                            <img th:if="${celular.fotoUrl}" th:src="${celular.fotoUrl}" 
                                 style="max-width: 200px; max-height: 200px; object-fit: cover;" 
                                 class="img-fluid rounded" alt="Foto del celular">
                            <div th:unless="${celular.fotoUrl}" class="alert alert-info">
                                No hay foto disponible
                            </div>
                        </div>
                        
                        <table class="table table-bordered">
                            <tr>
                                <th>Número de Serie:</th>
                                <td th:text="${celular.numeroSerie}"></td>
                            </tr>
                            <tr>
                                <th>Marca:</th>
                                <td th:text="${celular.marca}"></td>
                            </tr>
                            <tr>
                                <th>Modelo:</th>
                                <td th:text="${celular.modelo}"></td>
                            </tr>
                            <tr>
                                <th>Megapixeles:</th>
                                <td th:text="${celular.megapixeles} + MP"></td>
                            </tr>
                            <tr>
                                <th>Almacenamiento:</th>
                                <td th:text="${celular.almacenamientoGB} + GB"></td>
                            </tr>
                        </table>
                        
                        <div class="d-flex justify-content-between align-items-center">
                            <div>
                                <a href="/celulares/lista" class="btn btn-secondary">
                                    <i class="fas fa-arrow-left"></i> Volver
                                </a>
                                
                                <!-- ✅ Botón Dashboard SOLO para ADMIN -->
                                <a th:if="${esAdmin}" href="/admin/dashboard" class="btn btn-success">
                                    <i class="fas fa-tachometer-alt"></i> Dashboard
                                </a>
                            </div>
                            
                            <!-- ✅ Solo ADMIN puede editar y eliminar -->
                            <div th:if="${esAdmin}">
                                <a th:href="@{/celulares/editar/{id}(id=${celular.numeroSerie})}" 
                                   class="btn btn-warning">
                                   <i class="fas fa-edit"></i> Editar
                                </a>
                                <a th:href="@{/celulares/eliminar/{id}(id=${celular.numeroSerie})}" 
                                   class="btn btn-danger" 
                                   onclick="return confirm('¿Está seguro de eliminar este celular?')">
                                   <i class="fas fa-trash"></i> Eliminar
                                </a>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    </div>
    
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.1.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
```

</details>

<details>
<summary><strong>📄 admin/dashboard.html</strong></summary>

```html
<!DOCTYPE html>
<html xmlns:th="http://www.thymeleaf.org">
<head>
<meta charset="UTF-8">
<title>Panel de Administración - SmartPhones</title>
<link
	href="https://cdn.jsdelivr.net/npm/bootstrap@5.1.3/dist/css/bootstrap.min.css"
	rel="stylesheet">
<link
	href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.0.0/css/all.min.css"
	rel="stylesheet">
<style>
.dashboard-card {
	transition: transform 0.2s;
	cursor: pointer;
}

.dashboard-card:hover {
	transform: translateY(-5px);
}

.stat-icon {
	font-size: 2.5rem;
	opacity: 0.7;
}

.sidebar {
	min-height: 100vh;
	background: #2c3e50;
	color: white;
}

.sidebar .nav-link {
	color: rgba(255, 255, 255, 0.8);
}

.sidebar .nav-link:hover {
	color: white;
	background: rgba(255, 255, 255, 0.1);
}

.sidebar .nav-link.active {
	background: #3498db;
	color: white;
}
</style>
</head>
<body>
	<div class="container-fluid">
		<div class="row">
			<!-- Sidebar -->
			<div class="col-md-2 sidebar p-0">
				<div class="p-3">
					<h4 class="text-white">📱 SmartPhones</h4>
					<hr class="bg-light">
				</div>
				<ul class="nav flex-column p-3">
					<li class="nav-item"><a class="nav-link active"
						href="/admin/dashboard"> <i class="fas fa-tachometer-alt me-2"></i>
							Dashboard
					</a></li>
					<li class="nav-item"><a class="nav-link"
						href="/admin/celulares"> <i class="fas fa-mobile-alt me-2"></i>
							Celulares
					</a></li>
					<li class="nav-item"><a class="nav-link"
						href="/admin/usuarios"> <i class="fas fa-users me-2"></i>
							Usuarios
					</a></li>
					<li class="nav-item"><a class="nav-link"
						href="/celulares/nuevo"> <i class="fas fa-plus-circle me-2"></i>
							Nuevo Celular
					</a></li>
					<li class="nav-item mt-4"><a class="nav-link text-danger"
						href="/logout"> <i class="fas fa-sign-out-alt me-2"></i>
							Cerrar Sesión
					</a></li>
				</ul>
			</div>

			<!-- Contenido principal -->
			<div class="col-md-10 p-4">
				<div class="d-flex justify-content-between align-items-center mb-4">
					<h2>Panel de Administración</h2>
					<div>
						<span class="badge bg-primary p-2"> <i
							class="fas fa-user me-2"></i> <span
							th:text="${user.nombreCompleto != null ? user.nombreCompleto : user.username}"></span>
						</span>
					</div>
				</div>

				<!-- Tarjetas de estadísticas -->
				<div class="row mb-4">
					<div class="col-md-4">
						<div class="card dashboard-card"
							onclick="location.href='/admin/celulares'">
							<div class="card-body">
								<div class="d-flex justify-content-between">
									<div>
										<h5 class="card-title text-muted">Celulares</h5>
										<h2 class="display-4" th:text="${totalCelulares}">0</h2>
										<small class="text-primary">Ver todos →</small>
									</div>
									<div class="stat-icon text-primary">
										<i class="fas fa-mobile-alt"></i>
									</div>
								</div>
							</div>
						</div>
					</div>
					<div class="col-md-4">
						<div class="card dashboard-card">
							<div class="card-body">
								<div class="d-flex justify-content-between">
									<div>
										<h5 class="card-title text-muted">Usuarios</h5>
										<h2 class="display-4" th:text="${totalUsuarios}">0</h2>
									</div>
									<div class="stat-icon text-success">
										<i class="fas fa-users"></i>
									</div>
								</div>
							</div>
						</div>
					</div>
					<div class="col-md-4">
						<div class="card dashboard-card"
							onclick="location.href='/celulares/nuevo'">
							<div class="card-body">
								<div class="d-flex justify-content-between">
									<div>
										<h5 class="card-title text-muted">Acción Rápida</h5>
										<h6 class="text-primary">➕ Agregar Celular</h6>
									</div>
									<div class="stat-icon text-warning">
										<i class="fas fa-plus-circle"></i>
									</div>
								</div>
							</div>
						</div>
					</div>
				</div>

				<!-- Últimos celulares -->
				<div class="card">
					<div class="card-header">
						<h5>📱 Últimos Celulares Registrados</h5>
					</div>
					<div class="card-body">
						<table class="table table-striped">
							<thead>
								<tr>
									<th>Serie</th>
									<th>Marca</th>
									<th>Modelo</th>
									<th>Almacenamiento</th>
								</tr>
							</thead>
							<tbody>
								<tr th:each="cel : ${ultimosCelulares}">
									<td th:text="${cel.numeroSerie}"></td>
									<td th:text="${cel.marca}"></td>
									<td th:text="${cel.modelo}"></td>
									<td th:text="${cel.almacenamientoGB} + 'GB'"></td>
								</tr>
								<tr th:if="${ultimosCelulares.empty}">
									<td colspan="4" class="text-center">No hay celulares
										registrados</td>
								</tr>
							</tbody>
						</table>
					</div>
				</div>
			</div>
		</div>
	</div>

	<script
		src="https://cdn.jsdelivr.net/npm/bootstrap@5.1.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
```

</details>

<details>
<summary><strong>📄 admin/usuarios.html</strong></summary>

```html
<!DOCTYPE html>
<html xmlns:th="http://www.thymeleaf.org">
<head>
    <meta charset="UTF-8">
    <title>Gestión de Usuarios - Admin</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.1.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.0.0/css/all.min.css" rel="stylesheet">
</head>
<body>
    <div class="container-fluid">
        <div class="row">
            <!-- Sidebar igual que dashboard -->
            <div class="col-md-2 sidebar p-0" style="background: #2c3e50; min-height: 100vh;">
                <div class="p-3">
                    <h4 class="text-white">📱 SmartPhones</h4>
                    <hr class="bg-light">
                </div>
                <ul class="nav flex-column p-3">
                    <li class="nav-item">
                        <a class="nav-link" href="/admin/dashboard">
                            <i class="fas fa-tachometer-alt me-2"></i> Dashboard
                        </a>
                    </li>
                    <li class="nav-item">
                        <a class="nav-link" href="/admin/celulares">
                            <i class="fas fa-mobile-alt me-2"></i> Celulares
                        </a>
                    </li>
                    <li class="nav-item">
                        <a class="nav-link active" href="/admin/usuarios">
                            <i class="fas fa-users me-2"></i> Usuarios
                        </a>
                    </li>
                    <li class="nav-item">
                        <a class="nav-link" href="/celulares/nuevo">
                            <i class="fas fa-plus-circle me-2"></i> Nuevo Celular
                        </a>
                    </li>
                    <li class="nav-item mt-4">
                        <a class="nav-link text-danger" href="/logout">
                            <i class="fas fa-sign-out-alt me-2"></i> Cerrar Sesión
                        </a>
                    </li>
                </ul>
            </div>
            
            <!-- Contenido -->
            <div class="col-md-10 p-4">
                <h2>👥 Gestión de Usuarios</h2>
                
                <table class="table table-striped table-hover mt-3">
                    <thead class="table-dark">
                        <tr>
                            <th>ID</th>
                            <th>Usuario</th>
                            <th>Nombre Completo</th>
                            <th>Email</th>
                            <th>Rol</th>
                            <th>Estado</th>
                        </tr>
                    </thead>
                    <tbody>
                        <tr th:each="u : ${usuarios}">
                            <td th:text="${u.id}"></td>
                            <td th:text="${u.username}"></td>
                            <td th:text="${u.nombreCompleto != null ? u.nombreCompleto : '-'}"></td>
                            <td th:text="${u.email != null ? u.email : '-'}"></td>
                            <td>
                                <span class="badge" th:class="${u.rol == 'ADMIN'} ? 'bg-danger' : 'bg-primary'"
                                      th:text="${u.rol}"></span>
                            </td>
                            <td>
                                <span class="badge" th:class="${u.activo} ? 'bg-success' : 'bg-secondary'"
                                      th:text="${u.activo} ? 'Activo' : 'Inactivo'"></span>
                            </td>
                        </tr>
                    </tbody>
                </table>
            </div>
        </div>
    </div>
    
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.1.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
```

</details>

---

### Paso 13. Ejecutar y crear el primer administrador

**Ejecutar:**

```bash
# Linux / macOS
./mvnw spring-boot:run

# Windows
mvnw.cmd spring-boot:run
```

La app queda en **http://localhost:8089**.

**Crear el primer ADMIN.** El registro público **siempre** asigna `USER` y el proyecto no incluye datos iniciales, así que el primer administrador se crea en dos pasos:

1. Regístrate normalmente en `http://localhost:8089/registro`.
2. Promuévete desde la base de datos:

```sql
UPDATE usuarios SET rol = 'ADMIN' WHERE username = 'tu_usuario';
```

3. **Cierra sesión y vuelve a entrar:** el rol viaja dentro del JWT, así que el token anterior sigue diciendo `USER` hasta que se emita uno nuevo.

> Si insertas un usuario manualmente por SQL, su contraseña debe ser un **hash BCrypt**, no texto plano; de lo contrario el login fallará.

**Verificación:** entrando como admin debes aterrizar en `/admin/dashboard`; como usuario normal, en `/user/dashboard`.

---

### Paso 14. Pruebas manuales

| # | Prueba | Resultado esperado |
|---|---|---|
| 1 | Abrir `/celulares/lista` sin sesión | Redirige a `/login` |
| 2 | Login con credenciales incorrectas | Alerta roja «Usuario o contraseña incorrectos» |
| 3 | Registrar usuario nuevo | Vuelve a `/login` con mensaje de éxito |
| 4 | Registrar un username repetido | Error «El nombre de usuario ya está en uso» |
| 5 | Login como `USER` | Va a `/user/dashboard`; sin botones Nuevo/Editar/Eliminar |
| 6 | Como `USER`, abrir `/celulares/nuevo` | Acceso denegado (403) |
| 7 | Login como `ADMIN` | Va a `/admin/dashboard` con estadísticas |
| 8 | Crear celular con 5 MP | Error «Los megapixeles deben ser al menos 10» |
| 9 | Crear celular con serie ya existente | Error «Ya existe un celular con ese número de serie» |
| 10 | Crear celular válido | Mensaje «Celular guardado exitosamente» |
| 11 | Editar un celular | El número de serie aparece bloqueado |
| 12 | Eliminar un celular | Confirmación del navegador y mensaje de éxito |
| 13 | Cerrar sesión | Redirige a `/login?logout` y la cookie `jwt_token` desaparece (F12 → Application → Cookies) |
| 14 | `./mvnw test` | `contextLoads` pasa (requiere PostgreSQL activo) |

---

## 7. Glosario

| Término | Significado |
|---|---|
| **MVC** | Modelo–Vista–Controlador: separa datos, presentación y lógica de petición |
| **Entidad (`@Entity`)** | Clase Java mapeada a una tabla |
| **Repositorio** | Interfaz que Spring Data implementa para acceder a la BD |
| **JWT** | *JSON Web Token*: token firmado que contiene usuario, rol y expiración |
| **Claim** | Dato dentro del JWT (por ejemplo `rol`) |
| **HMAC-SHA** | Algoritmo de firma con clave secreta compartida |
| **Stateless** | Sin sesión en el servidor; cada petición se valida sola |
| **Cookie HttpOnly** | Cookie que JavaScript no puede leer (mitiga robo por XSS) |
| **CSRF** | Ataque que fuerza a un navegador autenticado a enviar peticiones no deseadas |
| **BCrypt** | Función de hash lento para contraseñas |
| **`UserDetails`** | Contrato de Spring Security que describe a un usuario |
| **`BindingResult`** | Objeto que acumula los errores de validación de un formulario |
| **Flash attribute** | Mensaje que sobrevive a un único `redirect` |
| **Interceptor** | Código que se ejecuta antes/después de un controlador |
| **DDL auto** | Generación automática del esquema por Hibernate |
| **Mass assignment** | Vulnerabilidad: el cliente rellena campos del objeto que no debería controlar |

---

## 8. Problemas detectados y mejoras recomendadas

Esta sección es el resultado de revisar el código completo. Están ordenados por importancia.

### 🔴 Seguridad

1. **Credenciales y secreto JWT en el repositorio.** La contraseña de PostgreSQL y `jwt.secret` están escritos en `application.yml`, y el mismo secreto aparece como valor por defecto dentro de `JwtUtil`. Si subes esto a GitHub, quedan expuestos para siempre en el historial.
   **Solución:** leerlos de variables de entorno y quitar el valor por defecto del código:

   ```yaml
   spring:
     datasource:
       url: ${DB_URL:jdbc:postgresql://localhost:5432/dbsmartphone}
       username: ${DB_USER:postgres}
       password: ${DB_PASSWORD}
   jwt:
     secret: ${JWT_SECRET}
     expiration: 3600000
   ```

   Si ya subiste el secreto real, **cámbialo**: borrar el archivo después no lo elimina del historial.

2. **Mass assignment en `/registro` (puede sobrescribir usuarios).** `RegistroController` enlaza el formulario directamente a la entidad `User`. Aunque el código fuerza `rol = "USER"`, un atacante puede enviar un campo `id` extra en el POST: como `id` no se reinicia, `save()` haría un *update* del usuario existente con ese id (cambiando su username y contraseña). **Solución mínima:** `user.setId(null);` antes de guardar. **Mejor:** usar un DTO de registro con solo `username`, `password`, `nombreCompleto` y `email`.

3. **Eliminación por GET.** `/celulares/eliminar/{numeroSerie}` borra con una petición GET y CSRF está desactivado. Un enlace malicioso podría disparar el borrado si un admin lo visita. **Solución:** convertirlo en `@PostMapping` con un formulario y reactivar CSRF (o al menos configurar SameSite).

4. **Cookie sin `SameSite` ni `Secure`.** El comentario de `SecurityConfig` dice que la cookie es `SameSite=Lax`, pero `JwtCookieUtil` **no establece ese atributo**, y `setSecure(false)`. En Servlet 6 puedes añadir `cookie.setAttribute("SameSite", "Lax");` y activar `Secure` cuando uses HTTPS.

5. **El token no se revalida contra la BD.** El filtro confía en el claim `rol` hasta que expira (1 h). Si desactivas a un usuario o le cambias el rol, el cambio no se aplica hasta el siguiente login.

### 🟠 Errores funcionales

6. **Edición con errores de validación vuelve con el número de serie editable.** En `actualizarCelular`, cuando hay errores se devuelve `"formulario"` **sin** poner `accion = "editar"` en el modelo. Resultado: el campo `numeroSerie` deja de ser de solo lectura y, si el admin lo cambia, `save()` creará un celular nuevo en lugar de actualizar. **Solución:** `model.addAttribute("accion", "editar");` en ese camino (añadiendo el parámetro `Model`).

7. **Sin usuario administrador inicial.** No hay *seeder*; el primer admin requiere un `UPDATE` manual (paso 13). Una mejora típica es un `CommandLineRunner` que cree un admin si la tabla está vacía.

8. **«Recordarme» no hace nada.** El checkbox `remember-me` de `login.html` no está conectado a ninguna configuración de Spring Security. Quítalo o impleméntalo.

9. **Validación del HTML vs. validación del servidor.** `formulario.html` permite `min="0"` en megapixeles y almacenamiento, mientras el servidor exige 10 y 64 como mínimo. No rompe nada (el servidor muestra el error), pero conviene alinear los valores.

10. **`@NotNull` sobre `int`.** En `Celular`, los campos primitivos `megapixeles` y `almacenamientoGB` nunca son `null`, así que `@NotNull` no tiene efecto (si el campo llega vacío, falla antes la conversión de tipo).

### 🟡 Limpieza y buenas prácticas

11. **Módulo `Reparacion` incompleto:** falta `ReparacionRepository`, servicio, controlador y vistas. Además, `@FutureOrPresent` en `fechaSalida` impediría registrar una reparación ya terminada con fecha pasada.
12. **`thymeleaf-extras-springsecurity6`** está en el `pom.xml` pero ninguna vista usa `sec:authorize`; puedes usarla para reemplazar `esAdmin` o quitarla.
13. **`database-platform` en `application.yml`:** Hibernate 6 detecta el dialecto solo; esa propiedad es innecesaria y genera una advertencia.
14. **Inyección por campo (`@Autowired`)** en todo el proyecto. Es preferible la inyección por constructor (más testeable, campos `final`).
15. **Repositorios:** `findByNumeroSerie` y `existsByNumeroSerie` son redundantes con `findById` / `existsById` al ser el número de serie la clave primaria.
16. **`UserInterceptor`** podría lanzar `NullPointerException` si `modelAndView.getViewName()` fuera `null`; conviene comprobarlo.
17. **Manejo de errores:** `IllegalArgumentException("Celular no encontrado")` genera una página 500. Un `@ControllerAdvice` con vista de error amigable (404) mejoraría la experiencia.
18. **Pruebas:** solo existe `contextLoads`. Se recomienda probar el servicio y la seguridad con `spring-security-test` (`@WithMockUser`).

---

## 9. Subir el proyecto a GitHub

### 9.1 Archivos que NO deben subirse

El `.gitignore` ya excluye `target/`, `.classpath`, `.project`, `.settings`, `HELP.md`, `.idea`, `.vscode`. Añade además, para proteger secretos:

```gitignore
# Secretos y configuración local
.env
application-local.yml
```

### 9.2 Comandos

```bash
git init
git add .
git status          # revisa que NO aparezcan target/ ni credenciales
git commit -m "feat: AppSmartPhones - CRUD de celulares con Spring Security + JWT"
git branch -M main
git remote add origin https://github.com/<tu_usuario>/AppSmartPhones.git
git push -u origin main
```

### 9.3 Antes del primer `push`

- [ ] `application.yml` usa variables de entorno (o los valores reales **no** están en el commit).
- [ ] `JwtUtil` ya no contiene el secreto por defecto.
- [ ] `target/` no aparece en `git status`.
- [ ] El `README.md` explica cómo crear la BD y las variables necesarias.

---

## 10. Resumen final

**Qué hace la aplicación:** gestiona un inventario de celulares con dos roles. Los usuarios consultan; los administradores crean, editan y eliminan, y además ven un panel con estadísticas y la lista de usuarios.

**Cómo está construida:**

| Capa | Piezas |
|---|---|
| Datos | PostgreSQL + `Celular`, `User`, `Reparacion` + `CelularRepository`, `UserRepository` |
| Negocio | `CelularService`, `CustomUserDetailsService` |
| Seguridad | Login por formulario → JWT en cookie HttpOnly → `JwtAuthenticationFilter` por request → reglas por rol en `SecurityConfig` |
| Web | 6 controladores + `UserInterceptor` (inyecta `user` y `esAdmin`) |
| Presentación | 7 plantillas Thymeleaf con Bootstrap |

**Orden de construcción:** BD → `pom.xml` → `application.yml` → entidades → repositorios → servicios → seguridad JWT → `SecurityConfig` → interceptor → controladores → vistas → ejecutar y promover al primer admin.

**Antes de publicar:** mueve las credenciales a variables de entorno, corrige el *mass assignment* del registro y el caso de edición con errores, y convierte la eliminación a `POST`.

---

<div align="center">

📱 **AppSmartPhones** · Guía generada a partir del contenido completo de `AppSmartPhones.zip`

</div>
