# Sistema de Gestión de Carrito de Compras

## Descripción del Proyecto

Este proyecto implementa una API RESTful en Java que simula el flujo de compra de una tienda en línea. El sistema permite gestionar productos, agregar items a un carrito de compras, y procesar pedidos con cálculo automático de descuentos.

## Tecnologías Utilizadas

- **Java 17**: Lenguaje de programación principal
- **Spring Boot 3.3.4**: Framework para desarrollo de aplicaciones
- **Spring Data JPA**: Para persistencia de datos
- **H2 Database**: Base de datos en memoria para desarrollo
- **Maven**: Gestión de dependencias y construcción del proyecto
- **Jakarta Validation**: Validación de datos de entrada

## Arquitectura del Sistema

El proyecto implementa una **arquitectura hexagonal** con separación clara de responsabilidades:

### Capas de la Arquitectura

1. **Controller Layer (Puerto de Entrada)**
   - Expone los endpoints REST
   - Maneja las peticiones HTTP
   - Valida parámetros de entrada

2. **UseCase Layer (Dominio)**
   - Contiene la lógica de negocio
   - Coordina las operaciones entre servicios
   - Aplica reglas de validación del dominio

3. **Service Layer (Infraestructura)**
   - Implementa la persistencia de datos
   - Maneja las transacciones
   - Interactúa con los repositorios

4. **Repository Layer (Puerto de Salida)**
   - Abstrae el acceso a datos
   - Implementa consultas específicas
   - Maneja la persistencia en base de datos

## Estructura del Proyecto

```
src/main/java/com/tienda/
├── controller/          # Controladores REST
│   ├── ProductoController.java
│   ├── CarritoController.java
│   ├── PedidoController.java
│   └── ApiExceptionHandler.java
├── usecase/            # Casos de uso (Lógica de negocio)
│   ├── ProductoUseCase.java
│   ├── CarritoUseCase.java
│   └── PedidoUseCase.java
├── service/            # Servicios de infraestructura
│   ├── ProductoService.java
│   ├── CarritoService.java
│   └── PedidoService.java
├── repository/         # Repositorios de datos
│   ├── ProductoRepository.java
│   ├── ItemCarritoRepository.java
│   └── PedidoRepository.java
├── model/              # Entidades del dominio
│   ├── Producto.java
│   ├── ItemCarrito.java
│   └── Pedido.java
└── CarritoComprasApplication.java
```

## Funcionalidades Implementadas

### Gestión de Productos
- Listar todos los productos (catálogo)
- Crear nuevos productos
- Consultar producto por ID
- Actualizar información de productos
- Eliminar productos
- Buscar productos por categoría
- Filtrar productos por precio (mayor a X, rango de precios)

### Gestión del Carrito
- Agregar productos al carrito con cantidad específica
- Ver contenido actual del carrito
- Actualizar cantidades de productos en el carrito
- Eliminar productos del carrito
- Si un producto ya existe en el carrito, se suma la cantidad

### Gestión de Pedidos
- Cerrar pedido (checkout) con cálculo de totales
- Aplicar descuento del 5% si el total supera $100,000
- Cancelar pedido (vaciar carrito)
- Consultar historial de pedidos cerrados
- Generar resumen detallado del pedido

## Reglas de Negocio

### Validaciones de Productos
- ID de producto es obligatorio y único
- Nombre y categoría no pueden estar vacíos
- Precio no puede ser negativo

### Validaciones del Carrito
- Solo se pueden agregar productos existentes
- La cantidad debe ser mayor a 0
- No se puede cerrar un pedido con carrito vacío

### Cálculo de Descuentos
- Si el total del pedido es mayor a $100,000, se aplica un descuento del 5%
- El descuento se calcula sobre el total antes de impuestos

## Configuración de Base de Datos

El proyecto está configurado para usar H2 Database en memoria para desarrollo:

```properties
# Base de datos H2 en memoria
spring.datasource.url=jdbc:h2:mem:testdb
spring.datasource.username=sa
spring.datasource.password=password

# Configuración JPA
spring.jpa.hibernate.ddl-auto=create-drop
spring.jpa.show-sql=true
```

Para producción, se puede cambiar a MySQL descomentando las líneas correspondientes en `application.properties`.

## Datos Iniciales

El sistema carga automáticamente los siguientes productos al iniciar:

1. **Celular** - Categoría: Electrónica - Precio: $800,000
2. **Camiseta** - Categoría: Ropa - Precio: $50,000
3. **Silla** - Categoría: Hogar - Precio: $120,000

## Instalación y Ejecución

### Prerrequisitos
- Java 17 o superior
- Maven 3.6 o superior (o usar el wrapper incluido)

### Pasos para ejecutar

1. **Clonar o descargar el proyecto**
   ```bash
   cd carrito-compras
   ```

2. **Compilar el proyecto**
   ```bash
   ./mvnw clean install
   ```

3. **Ejecutar la aplicación**
   ```bash
   ./mvnw spring-boot:run
   ```

4. **Acceder a la aplicación**
   - API REST: `http://localhost:8080`
   - Consola H2: `http://localhost:8080/h2-console`

## Endpoints de la API

### Productos
- `GET /productos` - Listar todos los productos
- `POST /productos` - Crear nuevo producto
- `GET /productos/{id}` - Consultar producto por ID
- `PUT /productos/{id}` - Actualizar producto
- `DELETE /productos/{id}` - Eliminar producto
- `GET /productos/categoria/{categoria}` - Productos por categoría
- `GET /productos/precio/mayor/{precio}` - Productos con precio mayor a X
- `GET /productos/precio/rango?min=X&max=Y` - Productos en rango de precio

### Carrito
- `GET /carrito` - Ver contenido del carrito
- `POST /carrito/agregar/{id}?cantidad=X` - Agregar producto al carrito
- `PUT /carrito/cantidad/{id}?cantidad=X` - Actualizar cantidad
- `DELETE /carrito/eliminar/{id}` - Eliminar producto del carrito

### Pedidos
- `POST /pedido/cerrar` - Cerrar pedido (checkout)
- `POST /pedido/cancelar` - Cancelar pedido
- `GET /pedido/historial` - Ver historial de pedidos

## Manejo de Errores

El sistema implementa un manejo centralizado de excepciones con `@RestControllerAdvice`:

- **Validaciones de campos**: Retorna mensajes específicos sobre campos inválidos
- **Argumentos inválidos**: Maneja errores de lógica de negocio
- **Recursos no encontrados**: Retorna códigos HTTP apropiados

## Ejemplos de Uso

### Crear un producto
```json
POST /productos
{
    "id": 4,
    "nombre": "Laptop",
    "categoria": "Electrónica",
    "precio": 1500000
}
```

### Agregar al carrito
```
POST /carrito/agregar/1?cantidad=2
```

### Cerrar pedido
```
POST /pedido/cerrar
```

Respuesta:
```json
{
    "id": 1,
    "fechaHora": "2024-11-18T02:00:00",
    "items": [...],
    "totalAntesDescuento": 1600000,
    "descuentoAplicado": 80000,
    "totalFinal": 1520000
}
```

## Pruebas

Para probar la aplicación, se recomienda:

1. Usar Postman o similar para probar los endpoints
2. Revisar el archivo `ENDPOINTS_TESTING.md` para casos de prueba específicos
3. Verificar la consola H2 para ver el estado de la base de datos

## Consideraciones Técnicas

### Transacciones
- Los servicios que modifican datos están marcados con `@Transactional`
- Las operaciones del carrito y pedidos mantienen consistencia de datos

### Persistencia
- Las entidades usan JPA con anotaciones estándar
- Los repositorios extienden `JpaRepository` para operaciones CRUD
- Se implementan consultas personalizadas con `@Query`

### Validación
- Validación de entrada con Jakarta Validation
- Validación de lógica de negocio en los casos de uso
- Manejo de errores con respuestas HTTP apropiadas

## Autor

Proyecto desarrollado como trabajo final para el curso de Programación Orientada a Objetos.

## Notas Adicionales

- El sistema no maneja stock de productos (se asume disponibilidad infinita)
- Los precios están en pesos colombianos
- La aplicación está configurada para desarrollo, no para producción
- Se recomienda configurar una base de datos persistente para uso real
