# Flujo del Código - Sistema de Carrito de Compras

## Introducción

Este documento explica paso a paso cómo funciona el sistema de carrito de compras, desde que se inicia la aplicación hasta que se completa una compra. Se describe el flujo de datos a través de las diferentes capas de la arquitectura hexagonal.

## 1. INICIALIZACIÓN DEL SISTEMA

### Archivo: `src/main/java/com/tienda/CarritoComprasApplication.java`
**¿Qué hace?**
- Es el punto de entrada de la aplicación Spring Boot
- Configura automáticamente todos los componentes del sistema
- Inicia el servidor web en el puerto 8080

**Flujo:**
1. Spring Boot escanea el paquete `com.tienda` y sus subpaquetes
2. Detecta automáticamente todos los `@Controller`, `@Service`, `@Repository`, `@Component`
3. Crea las instancias y maneja la inyección de dependencias
4. Configura la base de datos H2 en memoria (configuración en `src/main/resources/application.properties`)
5. Ejecuta las migraciones de Hibernate (crear tablas basadas en entidades JPA)
6. Llama al método `@PostConstruct` de ProductoService para cargar datos iniciales

### Archivo: `src/main/java/com/tienda/service/ProductoService.java` - Método `inicializarDatos()`
**¿Qué hace?**
- Verifica si la base de datos está vacía usando `ProductoRepository.count()`
- Si no hay productos, carga los 3 productos iniciales:
  - Celular ($800,000) - Categoría: Electrónica
  - Camiseta ($50,000) - Categoría: Ropa
  - Silla ($120,000) - Categoría: Hogar

## 2. GESTIÓN DEL CATÁLOGO DE PRODUCTOS

### Flujo: Ver Catálogo (GET /productos)

**Archivos involucrados:**
```
Cliente → src/main/java/com/tienda/controller/ProductoController.java (método listar())
       → src/main/java/com/tienda/usecase/ProductoUseCase.java (método obtenerCatalogo())
       → src/main/java/com/tienda/service/ProductoService.java (método listar())
       → src/main/java/com/tienda/repository/ProductoRepository.java (método findAll())
       → Base de Datos
```

**Paso a paso:**
1. **Cliente** hace petición GET a `/productos`
2. **ProductoController.listar()** (línea 47-50) recibe la petición HTTP
3. **ProductoUseCase.obtenerCatalogo()** (línea 25-27) coordina la lógica de negocio
4. **ProductoService.listar()** (línea 55-57) maneja la persistencia
5. **ProductoRepository.findAll()** (interfaz JPA) ejecuta la consulta SQL
6. **Base de Datos** retorna todos los productos
7. La respuesta viaja de vuelta por la misma ruta hasta el cliente

### Flujo: Crear Producto (POST /productos)

**Archivos involucrados:**
```
Cliente → src/main/java/com/tienda/controller/ProductoController.java (método crear())
       → src/main/java/com/tienda/usecase/ProductoUseCase.java (método crearProducto())
       → src/main/java/com/tienda/service/ProductoService.java (método crear())
       → src/main/java/com/tienda/repository/ProductoRepository.java (método save())
       → Base de Datos
```

**Validaciones aplicadas:**
1. **@Valid** en ProductoController.crear() (línea 58) valida campos obligatorios usando anotaciones en `src/main/java/com/tienda/model/Producto.java`
2. **ProductoUseCase.validarProducto()** (línea 54-67) aplica reglas de negocio:
   - ID no puede ser nulo o ≤ 0
   - Nombre no puede estar vacío
   - Categoría no puede estar vacía
   - Precio no puede ser negativo
3. **ProductoUseCase.crearProducto()** (línea 29-35) verifica que el ID no exista
4. Si todo es válido, se guarda usando ProductoService.crear()

### Flujo: Buscar Productos

**Por categoría (GET /productos/categoria/{categoria}):**
- **Archivo**: `src/main/java/com/tienda/controller/ProductoController.java` (método porCategoria(), línea 122-125)
- **UseCase**: `src/main/java/com/tienda/usecase/ProductoUseCase.java` (método buscarPorCategoria(), línea 49-51)
- **Repository**: `src/main/java/com/tienda/repository/ProductoRepository.java` (método findByCategoriaIgnoreCase())

**Por precio (GET /productos/precio/mayor/{precio}):**
- **Archivo**: `src/main/java/com/tienda/controller/ProductoController.java` (método precioMayorA(), línea 133-136)
- **Repository**: `src/main/java/com/tienda/repository/ProductoRepository.java` (método findByPrecioGreaterThan())

**Por rango de precio (GET /productos/precio/rango?min=X&max=Y):**
- **Archivo**: `src/main/java/com/tienda/controller/ProductoController.java` (método precioEntre(), línea 145-152)
- **Repository**: `src/main/java/com/tienda/repository/ProductoRepository.java` (método findByPrecioBetween())

## 3. GESTIÓN DEL CARRITO DE COMPRAS

### Flujo: Agregar Producto al Carrito (POST /carrito/agregar/{id}?cantidad=X)

**Archivos involucrados:**
```
Cliente → src/main/java/com/tienda/controller/CarritoController.java (método agregar(), línea 54-62)
       → src/main/java/com/tienda/usecase/CarritoUseCase.java (método agregarProductoAlCarrito(), línea 25-32)
       → src/main/java/com/tienda/service/ProductoService.java (método porId(), línea 59-61)
       → src/main/java/com/tienda/service/CarritoService.java (método agregar(), línea 25-37)
       → src/main/java/com/tienda/repository/ItemCarritoRepository.java (método save())
       → Base de Datos
```

**Paso a paso:**
1. **Cliente** envía POST con ID del producto y cantidad
2. **CarritoController.agregar()** (línea 54-62) recibe los parámetros
3. **CarritoUseCase.agregarProductoAlCarrito()** (línea 25-32) coordina la operación:
   - Valida que cantidad > 0 usando validarCantidad() (línea 64-68)
   - Busca el producto por ID usando ProductoService.porId()
   - Si el producto no existe, lanza IllegalArgumentException
4. **CarritoService.agregar()** (línea 25-37) maneja la lógica del carrito:
   - Busca si el producto ya está en el carrito usando ItemCarritoRepository.findByProductoId()
   - Si existe: suma la cantidad al item existente
   - Si no existe: crea un nuevo ItemCarrito
5. **ItemCarritoRepository.save()** persiste el cambio en la base de datos

**Estructura de ItemCarrito** (archivo: `src/main/java/com/tienda/model/ItemCarrito.java`):
- `id`: Identificador único del item (línea 22-23)
- `producto`: Referencia al producto (relación @ManyToOne, línea 30-32)
- `cantidad`: Cantidad del producto en el carrito (línea 38-39)
- `pedidoId`: NULL mientras está en el carrito, se asigna cuando se cierra el pedido (línea 46-47)

### Flujo: Ver Carrito (GET /carrito)

**Archivos involucrados:**
```
Cliente → src/main/java/com/tienda/controller/CarritoController.java (método ver(), línea 69-72)
       → src/main/java/com/tienda/usecase/CarritoUseCase.java (método verCarrito(), línea 34-36)
       → src/main/java/com/tienda/service/CarritoService.java (método verCarrito(), línea 21-23)
       → src/main/java/com/tienda/repository/ItemCarritoRepository.java (método findItemsEnCarrito(), línea 18-19)
       → Base de Datos
```

**Consulta SQL ejecutada** (definida en ItemCarritoRepository.java, línea 18):
```sql
SELECT * FROM items_carrito WHERE pedido_id IS NULL
```

**¿Por qué pedido_id IS NULL?**
- Los items en el carrito tienen `pedidoId = null`
- Cuando se cierra un pedido, se asigna el ID del pedido
- Esto permite mantener historial de compras sin duplicar datos

### Flujo: Actualizar Cantidad (PUT /carrito/cantidad/{id}?cantidad=X)

**Archivos involucrados:**
```
Cliente → src/main/java/com/tienda/controller/CarritoController.java (método actualizar(), línea 82-90)
       → src/main/java/com/tienda/usecase/CarritoUseCase.java (método actualizarCantidadEnCarrito(), línea 38-41)
       → src/main/java/com/tienda/service/CarritoService.java (método actualizarCantidad(), línea 39-54)
```

**Casos manejados** (en CarritoService.actualizarCantidad()):
1. **Cantidad > 0**: Actualiza la cantidad del item (línea 52-53)
2. **Cantidad = 0**: Elimina el item del carrito (línea 47-48)
3. **Cantidad < 0**: Lanza IllegalArgumentException (línea 45)
4. **Producto no en carrito**: Lanza NoSuchElementException (línea 42)

### Flujo: Eliminar del Carrito (DELETE /carrito/eliminar/{id})

**Archivos involucrados:**
```
Cliente → src/main/java/com/tienda/controller/CarritoController.java (método eliminar(), línea 98-106)
       → src/main/java/com/tienda/usecase/CarritoUseCase.java (método eliminarProductoDelCarrito(), línea 43-45)
       → src/main/java/com/tienda/service/CarritoService.java (método eliminar(), línea 56-58)
       → src/main/java/com/tienda/repository/ItemCarritoRepository.java (método deleteByProductoId(), línea 21)
```

## 4. PROCESAMIENTO DE PEDIDOS

### Flujo: Cerrar Pedido (POST /pedido/cerrar)

**Archivos involucrados:**
```
Cliente → src/main/java/com/tienda/controller/PedidoController.java (método cerrar(), línea 20-28)
       → src/main/java/com/tienda/usecase/PedidoUseCase.java (método cerrarPedido(), línea 20-35)
       → src/main/java/com/tienda/usecase/CarritoUseCase.java (múltiples métodos)
       → src/main/java/com/tienda/service/PedidoService.java (método cerrar(), línea 37-55)
       → src/main/java/com/tienda/repository/PedidoRepository.java (método save())
       → Base de Datos
```

**Paso a paso detallado:**

1. **Validación inicial** (PedidoUseCase.cerrarPedido(), línea 21-23):
   - `CarritoUseCase.carritoEstaVacio()` (línea 52-54) verifica que hay items en el carrito
   - Si está vacío, lanza IllegalStateException

2. **Cálculo de totales** (PedidoUseCase.cerrarPedido(), línea 25-27):
   - `CarritoUseCase.verCarrito()` (línea 34-36) obtiene todos los items del carrito
   - `CarritoUseCase.calcularTotalCarrito()` (línea 47-49) suma todos los subtotales
   - Cada subtotal = precio del producto × cantidad (ItemCarrito.getSubtotal(), línea 84-86)

3. **Aplicación de descuento** (CarritoUseCase.aplicarDescuento(), línea 59-62):
   - Si total > $100,000 → descuento = total × 0.05 (5%)
   - Si total ≤ $100,000 → descuento = 0

4. **Creación del pedido** (PedidoService.cerrar(), línea 40-46):
   - Crea nueva entidad Pedido (archivo: `src/main/java/com/tienda/model/Pedido.java`)
     - `fechaHora`: Timestamp actual (línea 41)
     - `items`: Lista de items del carrito (línea 42)
     - `totalAntesDescuento`: Total sin descuento (línea 43)
     - `descuentoAplicado`: Monto del descuento (línea 44)
     - `totalFinal`: Total - descuento (línea 45)

5. **Persistencia** (PedidoService.cerrar(), línea 47):
   - `PedidoRepository.save()` guarda el pedido en la base de datos
   - Se asigna automáticamente un ID al pedido

6. **Actualización de items** (PedidoService.cerrar(), línea 49-52):
   - Para cada ItemCarrito, se asigna `pedidoId = pedido.getId()`
   - Esto "mueve" los items del carrito al pedido cerrado

7. **Limpieza del carrito** (PedidoUseCase.cerrarPedido(), línea 33):
   - `CarritoUseCase.vaciarCarrito()` (línea 56-58) elimina los items que ahora pertenecen al pedido
   - El carrito queda vacío para futuras compras

### Flujo: Cancelar Pedido (POST /pedido/cancelar)

**Archivos involucrados:**
```
Cliente → src/main/java/com/tienda/controller/PedidoController.java (método cancelar(), línea 30-38)
       → src/main/java/com/tienda/usecase/PedidoUseCase.java (método cancelarPedido(), línea 37-42)
       → src/main/java/com/tienda/usecase/CarritoUseCase.java (método vaciarCarrito(), línea 56-58)
```

**¿Qué hace?**
- Verifica que hay items en el carrito activo (PedidoUseCase.cancelarPedido(), línea 38-40)
- Si el carrito está vacío, lanza IllegalStateException
- Si hay items, los elimina usando CarritoUseCase.vaciarCarrito()
- **Nota importante:** Solo cancela el carrito activo, NO los pedidos ya cerrados

### Flujo: Ver Historial (GET /pedido/historial)

**Archivos involucrados:**
```
Cliente → src/main/java/com/tienda/controller/PedidoController.java (método historial(), línea 40-43)
       → src/main/java/com/tienda/usecase/PedidoUseCase.java (método obtenerHistorialPedidos(), línea 44-46)
       → src/main/java/com/tienda/service/PedidoService.java (método historial(), línea 57-59)
       → src/main/java/com/tienda/repository/PedidoRepository.java (método findAllOrderByFechaHoraDesc(), línea 14-15)
```

**Consulta SQL ejecutada** (definida en PedidoRepository.java):
```sql
SELECT * FROM pedidos ORDER BY fecha_hora DESC
```

**Datos incluidos en cada pedido** (estructura en Pedido.java):
- ID del pedido (línea 12)
- Fecha y hora de creación (línea 15)
- Lista de items con detalles del producto y cantidad (línea 19)
- Total antes de descuento (línea 22)
- Descuento aplicado (línea 25)
- Total final (línea 28)

## 5. MANEJO DE ERRORES Y VALIDACIONES

### Archivo: `src/main/java/com/tienda/controller/ApiExceptionHandler.java`

**¿Qué hace?**
- Intercepta todas las excepciones lanzadas por los controllers usando `@RestControllerAdvice` (línea 8)
- Convierte las excepciones en respuestas HTTP apropiadas
- Proporciona mensajes de error claros al cliente

**Tipos de errores manejados:**

1. **MethodArgumentNotValidException** (método validarCampos(), línea 12-19):
   - Se lanza cuando fallan las validaciones @Valid
   - Ejemplo: crear producto sin nombre (validaciones en Producto.java, líneas 32-33)
   - Respuesta: HTTP 400 con mensaje específico del campo

2. **IllegalArgumentException** (método argumentosInvalidos(), línea 22-25):
   - Se lanza por errores de lógica de negocio
   - Ejemplo: cantidad negativa (CarritoService.agregar(), línea 26), producto duplicado (ProductoUseCase.crearProducto(), línea 31-33)
   - Respuesta: HTTP 400 con mensaje de la excepción

3. **NoSuchElementException** (manejado implícitamente):
   - Se lanza cuando no se encuentra un recurso
   - Ejemplo: actualizar producto que no está en el carrito (CarritoService.actualizarCantidad(), línea 42)
   - Respuesta: HTTP 400 con mensaje descriptivo

## 6. ARQUITECTURA DE DATOS

### Base de Datos H2

**Configuración** (archivo: `src/main/resources/application.properties`):
- Base de datos en memoria (se reinicia al cerrar la aplicación)
- URL: `jdbc:h2:mem:testdb` (línea 2)
- Usuario: `sa`, Password: `password` (líneas 3-4)
- Consola web disponible en: `http://localhost:8080/h2-console` (línea 5)

**Tablas creadas automáticamente por Hibernate:**

1. **productos** (basada en `src/main/java/com/tienda/model/Producto.java`):
   ```sql
   CREATE TABLE productos (
       id INTEGER PRIMARY KEY,                    -- @Id (línea 24-26)
       nombre VARCHAR(255) NOT NULL,              -- @Column(nullable = false) (línea 32-34)
       categoria VARCHAR(255) NOT NULL,           -- @Column(nullable = false) (línea 41-43)
       precio DOUBLE NOT NULL CHECK (precio >= 0) -- @Min(0) (línea 49-51)
   );
   ```

2. **items_carrito** (basada en `src/main/java/com/tienda/model/ItemCarrito.java`):
   ```sql
   CREATE TABLE items_carrito (
       id BIGINT PRIMARY KEY AUTO_INCREMENT,     -- @GeneratedValue (línea 21-23)
       producto_id INTEGER NOT NULL,             -- @JoinColumn (línea 30-32)
       cantidad INTEGER NOT NULL,                -- @Column(nullable = false) (línea 38-39)
       pedido_id INTEGER,                        -- @Column(name = "pedido_id") (línea 46-47)
       FOREIGN KEY (producto_id) REFERENCES productos(id)
   );
   ```

3. **pedidos** (basada en `src/main/java/com/tienda/model/Pedido.java`):
   ```sql
   CREATE TABLE pedidos (
       id INTEGER PRIMARY KEY AUTO_INCREMENT,    -- @GeneratedValue (línea 10-12)
       fecha_hora TIMESTAMP NOT NULL,            -- @Column(nullable = false) (línea 14-15)
       total_antes_descuento DOUBLE NOT NULL,    -- @Column(nullable = false) (línea 21-22)
       descuento_aplicado DOUBLE NOT NULL,       -- @Column(nullable = false) (línea 24-25)
       total_final DOUBLE NOT NULL               -- @Column(nullable = false) (línea 27-28)
   );
   ```

### Relaciones entre Entidades

**Producto ← ItemCarrito** (definida en ItemCarrito.java, línea 30-32):
- Relación @ManyToOne con @JoinColumn(name = "producto_id")
- Un producto puede estar en múltiples items de carrito
- Un item de carrito pertenece a un solo producto

**Pedido ← ItemCarrito** (definida en Pedido.java, línea 17-19):
- Relación @OneToMany con @JoinColumn(name = "pedido_id")
- Un pedido puede tener múltiples items
- Un item pertenece a un solo pedido (cuando pedidoId no es null)

## 7. FLUJO COMPLETO DE UNA COMPRA

### Escenario: Usuario compra 2 celulares y 1 silla

**Paso 1: Ver catálogo**
```
GET /productos
→ Ejecuta: ProductoController.listar() → ProductoUseCase.obtenerCatalogo() → ProductoService.listar()
→ Retorna: [Celular $800,000, Camiseta $50,000, Silla $120,000]
```

**Paso 2: Agregar celular al carrito**
```
POST /carrito/agregar/1?cantidad=2
→ Ejecuta: CarritoController.agregar() → CarritoUseCase.agregarProductoAlCarrito() → CarritoService.agregar()
→ Crea ItemCarrito: {producto: Celular, cantidad: 2, pedidoId: null}
→ Persiste en: ItemCarritoRepository.save()
```

**Paso 3: Agregar silla al carrito**
```
POST /carrito/agregar/3?cantidad=1
→ Ejecuta: CarritoController.agregar() → CarritoUseCase.agregarProductoAlCarrito() → CarritoService.agregar()
→ Crea ItemCarrito: {producto: Silla, cantidad: 1, pedidoId: null}
→ Persiste en: ItemCarritoRepository.save()
```

**Paso 4: Ver carrito**
```
GET /carrito
→ Ejecuta: CarritoController.ver() → CarritoUseCase.verCarrito() → CarritoService.verCarrito()
→ Consulta: ItemCarritoRepository.findItemsEnCarrito() (WHERE pedido_id IS NULL)
→ Retorna: [
    {producto: Celular, cantidad: 2, subtotal: $1,600,000},
    {producto: Silla, cantidad: 1, subtotal: $120,000}
]
```

**Paso 5: Cerrar pedido**
```
POST /pedido/cerrar
→ Ejecuta: PedidoController.cerrar() → PedidoUseCase.cerrarPedido()
→ Cálculos (CarritoUseCase.aplicarDescuento()):
   - Total antes descuento: $1,720,000
   - Descuento (5%): $86,000 (porque $1,720,000 > $100,000)
   - Total final: $1,634,000
→ Crea Pedido con PedidoService.cerrar() → PedidoRepository.save()
→ Asigna pedidoId = 1 a ambos items (PedidoService.cerrar(), línea 49-52)
→ Vacía el carrito con CarritoUseCase.vaciarCarrito()
```

**Paso 6: Verificar historial**
```
GET /pedido/historial
→ Ejecuta: PedidoController.historial() → PedidoUseCase.obtenerHistorialPedidos() → PedidoService.historial()
→ Consulta: PedidoRepository.findAllOrderByFechaHoraDesc()
→ Retorna: [Pedido ID 1 con todos los detalles]
```

**Paso 7: Verificar carrito vacío**
```
GET /carrito
→ Ejecuta: CarritoController.ver() → CarritoUseCase.verCarrito() → CarritoService.verCarrito()
→ Consulta: ItemCarritoRepository.findItemsEnCarrito() (WHERE pedido_id IS NULL)
→ Retorna: [] (lista vacía porque todos los items tienen pedidoId = 1)
```

## 8. CONSIDERACIONES TÉCNICAS

### Transacciones
- **CarritoService** y **PedidoService** usan `@Transactional` (líneas 12 y 13 respectivamente)
- Si ocurre un error durante el cierre del pedido, se revierte toda la operación
- Garantiza consistencia de datos entre ItemCarrito y Pedido

### Inyección de Dependencias
- Todas las clases usan constructor injection:
  - **Controllers**: Inyectan UseCases (ej: ProductoController, línea 38)
  - **UseCases**: Inyectan Services (ej: ProductoUseCase, línea 18)
  - **Services**: Inyectan Repositories (ej: ProductoService, línea 33)
- Spring maneja automáticamente el ciclo de vida con `@Component`, `@Service`, `@Repository`
- Facilita las pruebas unitarias

### Validaciones en Capas
1. **Controller**: Validaciones de formato usando `@Valid` (ej: ProductoController.crear(), línea 58)
2. **UseCase**: Validaciones de lógica de negocio (ej: ProductoUseCase.validarProducto(), línea 54-67)
3. **Service**: Validaciones de persistencia (ej: CarritoService.agregar(), línea 26)
4. **Repository**: Constraints de base de datos definidos en entidades JPA

### Separación de Responsabilidades (Arquitectura Hexagonal)
- **Controller** (`src/main/java/com/tienda/controller/`): Solo maneja HTTP (request/response)
- **UseCase** (`src/main/java/com/tienda/usecase/`): Solo lógica de negocio y coordinación
- **Service** (`src/main/java/com/tienda/service/`): Solo persistencia y transacciones
- **Repository** (`src/main/java/com/tienda/repository/`): Solo acceso a datos y consultas

### Archivos de Configuración
- **application.properties**: Configuración de base de datos y JPA
- **pom.xml**: Dependencias de Maven (Spring Boot, JPA, H2, Validation)

Este flujo garantiza que el sistema sea mantenible, testeable y siga las mejores prácticas de arquitectura de software, con cada archivo y método claramente ubicado en su capa correspondiente.
