package com.tienda;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Clase principal de la aplicación Spring Boot para el sistema de carrito de compras.
 * 
 * @SpringBootApplication habilita:
 * - @Configuration: Permite definir beans de configuración
 * - @EnableAutoConfiguration: Configura automáticamente Spring basado en las dependencias
 * - @ComponentScan: Escanea el paquete com.tienda y subpaquetes buscando componentes
 * 
 * Esta clase inicia el servidor web embebido Tomcat en el puerto 8080
 * y configura toda la infraestructura necesaria para la aplicación.
 */
@SpringBootApplication
public class CarritoComprasApplication {
    
    /**
     * Método principal que inicia la aplicación Spring Boot.
     * 
     * @param args argumentos de línea de comandos (no utilizados en esta aplicación)
     */
    public static void main(String[] args) {
        SpringApplication.run(CarritoComprasApplication.class, args);
    }
}