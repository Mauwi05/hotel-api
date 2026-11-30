package com.hotel.api;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Test básico de arranque.
 * @SpringBootTest levanta el contexto completo de Spring (como si ejecutaras
 * la aplicación) para comprobar que todas las piezas (beans, configuración,
 * repositorios, seguridad...) se pueden crear sin errores.
 */
@SpringBootTest
class HotelApiApplicationTests {

    @Test
    void contextLoads() {
        // Si el contexto arranca correctamente, el test pasa.
        // (Spring Boot interpreta el nombre "contextLoads" como "carga el contexto".)
    }

}
