package com.hotel.api;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Clase principal (punto de entrada) de la aplicación.
 * Al ejecutar su método main se levanta el servidor web y Spring escanea
 * el paquete "com.hotel.api" buscando componentes (@RestController, @Service,
 * @Repository, @Component, @Configuration) para registrarlos en el contenedor.
 */
// @SpringBootApplication combina tres anotaciones:
//  - @Configuration: la clase puede definir beans.
//  - @EnableAutoConfiguration: Spring Boot configura solo lo necesario
//    (servidor web, JPA, seguridad, etc.) según las dependencias del classpath.
//  - @ComponentScan: busca componentes en este paquete y subpaquetes.
@SpringBootApplication

// @OpenAPIDefinition personaliza la documentación Swagger/OpenAPI:
// título, versión y descripción que se muestran en /swagger-ui.html.
@OpenAPIDefinition(
        info = @Info(
                title = "Hotel Reservation REST API",
                version = "1.0",
                description = "Secure REST API for Hotel Management: Rooms, Guests, and Master-Detail Reservations with JWT authentication."
        )
)

// @SecurityScheme define el esquema de seguridad "bearerAuth" (JWT tipo Bearer)
// que luego los controladores usan con @SecurityRequirement(name = "bearerAuth").
// Así Swagger muestra el botón "Authorize" para pegar el token.
@SecurityScheme(
        name = "bearerAuth",
        type = SecuritySchemeType.HTTP,
        scheme = "bearer",
        bearerFormat = "JWT",
        description = "Enter the JWT token obtained from POST /api/auth/login (without the 'Bearer ' prefix)."
)
public class HotelApiApplication {

    public static void main(String[] args) {
        // Arranca Spring Boot: crea el contexto, inicia Tomcat en el puerto 8080
        // y deja la API lista para recibir peticiones HTTP.
        SpringApplication.run(HotelApiApplication.class, args);
    }

}
