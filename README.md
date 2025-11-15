# Sabor Gourmet Reservas

Sistema de reservas para Sabor Gourmet desarrollado con Spring Boot 3.2.0 y Java 17.

## Características

- Gestión de reservas de mesas
- Interfaz web con Thymeleaf
- Validación de datos
- Base de datos MySQL
- API REST con Spring Web
- Acceso a datos con Spring Data JPA

## Requisitos Previos

- Java 17 o superior
- Maven 3.6.0 o superior
- MySQL 8.0 o superior
- IDE (IntelliJ IDEA, Eclipse o Visual Studio Code)

## Dependencias

- **Spring Boot Starter Web**: Para crear aplicaciones web y APIs REST
- **Spring Data JPA**: Para acceso a datos y manejo de entidades
- **Thymeleaf**: Motor de plantillas para vistas
- **MySQL Driver**: Conector JDBC para MySQL
- **Validation**: Validación de beans
- **Lombok**: Reduce código boilerplate en entidades
- **Spring Boot DevTools**: Herramientas de desarrollo

## Configuración de Base de Datos

Antes de ejecutar la aplicación, asegúrate de:

1. Crear la base de datos:
```sql
CREATE DATABASE sabor_gourmet;
```

2. Configurar las credenciales en `src/main/resources/application.properties`:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/sabor_gourmet?useSSL=false&serverTimezone=UTC
spring.datasource.username=tu_usuario
spring.datasource.password=tu_contraseña
```

## Ejecución

### Desde Maven

```bash
mvn spring-boot:run
```

### Desde IDE

Ejecuta la clase `SaborGourmetReservasApplication.java` como aplicación Spring Boot.

## Acceso a la Aplicación

- URL: `http://localhost:8080`
- La aplicación se ejecutará en el puerto 8080 por defecto

## Estructura del Proyecto

```
sabor-gourmet-reservas/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/saborgourmet/reservas/
│   │   │       └── SaborGourmetReservasApplication.java
│   │   └── resources/
│   │       ├── application.properties
│   │       ├── templates/
│   │       └── static/
│   └── test/
├── pom.xml
├── .gitignore
└── README.md
```

## Próximos Pasos

1. Crear modelos de entidades (Entity, Restaurant, Reservation, etc.)
2. Crear repositorios con Spring Data JPA
3. Crear servicios de lógica de negocio
4. Crear controladores REST y de vistas
5. Crear plantillas Thymeleaf para las vistas
6. Escribir tests unitarios

## Licencia

Este proyecto está bajo licencia MIT.
