# Diagramas UML - Sistema de Carrito de Compras

## Instrucciones para Visualizar

### Opción 1: PlantUML Online
1. Ir a: https://www.plantuml.com/plantuml/uml/
2. Copiar el código de cada diagrama
3. Pegar en el editor online
4. Ver el diagrama generado

### Opción 2: Draw.io
1. Ir a: https://app.diagrams.net/
2. Crear nuevo diagrama
3. Usar las entidades y relaciones descritas abajo

## 1. DIAGRAMA DE CLASES - MODELO DE DOMINIO

```plantuml
@startuml
class Producto {
    -Integer id
    -String nombre
    -String categoria
    -double precio
    +getId(): Integer
    +getNombre(): String
    +getCategoria(): String
    +getPrecio(): double
    +setId(Integer): void
    +setNombre(String): void
    +setCategoria(String): void
    +setPrecio(double): void
}

class ItemCarrito {
    -Long id
    -Producto producto
    -int cantidad
    -Integer pedidoId
    +getId(): Long
    +getProducto(): Producto
    +getCantidad(): int
    +getPedidoId(): Integer
    +getSubtotal(): double
    +setId(Long): void
    +setProducto(Producto): void
    +setCantidad(int): void
    +setPedidoId(Integer): void
}

class Pedido {
    -int id
    -LocalDateTime fechaHora
    -List<ItemCarrito> items
    -double totalAntesDescuento
    -double descuentoAplicado
    -double totalFinal
    +getId(): int
    +getFechaHora(): LocalDateTime
    +getItems(): List<ItemCarrito>
    +getTotalAntesDescuento(): double
    +getDescuentoAplicado(): double
    +getTotalFinal(): double
    +setId(int): void
    +setFechaHora(LocalDateTime): void
    +setItems(List<ItemCarrito>): void
    +setTotalAntesDescuento(double): void
    +setDescuentoAplicado(double): void
    +setTotalFinal(double): void
}

ItemCarrito }o-- Producto : contiene
Pedido ||--o{ ItemCarrito : incluye
@enduml
```

## 2. DIAGRAMA DE PAQUETES - ARQUITECTURA HEXAGONAL

```plantuml
@startuml
package "Controller Layer" {
    class ProductoController
    class CarritoController
    class PedidoController
    class ApiExceptionHandler
}

package "UseCase Layer" {
    class ProductoUseCase
    class CarritoUseCase
    class PedidoUseCase
}

package "Service Layer" {
    class ProductoService
    class CarritoService
    class PedidoService
}

package "Repository Layer" {
    interface ProductoRepository
    interface ItemCarritoRepository
    interface PedidoRepository
}

package "Model Layer" {
    class Producto
    class ItemCarrito
    class Pedido
}

ProductoController --> ProductoUseCase
CarritoController --> CarritoUseCase
PedidoController --> PedidoUseCase

ProductoUseCase --> ProductoService
CarritoUseCase --> CarritoService
CarritoUseCase --> ProductoService
PedidoUseCase --> PedidoService
PedidoUseCase --> CarritoUseCase

ProductoService --> ProductoRepository
CarritoService --> ItemCarritoRepository
PedidoService --> PedidoRepository

ProductoRepository --> Producto
ItemCarritoRepository --> ItemCarrito
PedidoRepository --> Pedido
@enduml
```

## 3. DIAGRAMA DE CLASES COMPLETO - ARQUITECTURA

```plantuml
@startuml
package "com.tienda.controller" {
    class ProductoController {
        -ProductoUseCase productoUseCase
        +listar(): List<Producto>
        +crear(Producto): ResponseEntity<?>
        +porId(int): ResponseEntity<?>
        +actualizar(int, Producto): ResponseEntity<?>
        +eliminar(int): ResponseEntity<?>
        +porCategoria(String): List<Producto>
        +precioMayorA(double): List<Producto>
        +precioEntre(double, double): List<Producto>
    }

    class CarritoController {
        -CarritoUseCase carritoUseCase
        +agregar(int, int): ResponseEntity<?>
        +ver(): List<ItemCarrito>
        +actualizar(int, int): ResponseEntity<?>
        +eliminar(int): ResponseEntity<?>
    }

    class PedidoController {
        -PedidoUseCase pedidoUseCase
        +cerrar(): ResponseEntity<?>
        +cancelar(): ResponseEntity<?>
        +historial(): List<Pedido>
    }
}

package "com.tienda.usecase" {
    class ProductoUseCase {
        -ProductoService productoService
        +obtenerCatalogo(): List<Producto>
        +buscarProductoPorId(int): Optional<Producto>
        +crearProducto(Producto): Producto
        +actualizarProducto(int, Producto): Producto
        +eliminarProducto(int): void
        +buscarPorCategoria(String): List<Producto>
        +buscarPorPrecioMayorA(double): List<Producto>
        +buscarPorRangoPrecio(double, double): List<Producto>
    }

    class CarritoUseCase {
        -CarritoService carritoService
        -ProductoService productoService
        +agregarProductoAlCarrito(int, int): void
        +verCarrito(): List<ItemCarrito>
        +actualizarCantidadEnCarrito(int, int): void
        +eliminarProductoDelCarrito(int): void
        +calcularTotalCarrito(): double
        +carritoEstaVacio(): boolean
        +vaciarCarrito(): void
        +aplicarDescuento(double): double
    }

    class PedidoUseCase {
        -PedidoService pedidoService
        -CarritoUseCase carritoUseCase
        +cerrarPedido(): Pedido
        +cancelarPedido(): void
        +obtenerHistorialPedidos(): List<Pedido>
        +calcularDescuentoAplicable(double): double
    }
}

package "com.tienda.service" {
    class ProductoService {
        -ProductoRepository productoRepository
        +listar(): List<Producto>
        +porId(int): Optional<Producto>
        +existeId(int): boolean
        +crear(Producto): Producto
        +actualizar(int, Producto): Producto
        +eliminar(int): void
        +porCategoria(String): List<Producto>
        +precioMayorA(double): List<Producto>
        +precioEntre(double, double): List<Producto>
    }

    class CarritoService {
        -ItemCarritoRepository itemCarritoRepository
        +verCarrito(): List<ItemCarrito>
        +agregar(Producto, int): void
        +actualizarCantidad(int, int): void
        +eliminar(int): void
        +totalAntesDescuento(): double
        +vaciar(): void
        +estaVacio(): boolean
    }

    class PedidoService {
        -PedidoRepository pedidoRepository
        +cerrar(List<ItemCarrito>, double): Pedido
        +cerrar(List<ItemCarrito>, double, double, double): Pedido
        +historial(): List<Pedido>
    }
}

package "com.tienda.repository" {
    interface ProductoRepository {
        +findByCategoriaIgnoreCase(String): List<Producto>
        +findByPrecioGreaterThan(double): List<Producto>
        +findByPrecioBetween(double, double): List<Producto>
    }

    interface ItemCarritoRepository {
        +findByProductoId(Integer): Optional<ItemCarrito>
        +findItemsEnCarrito(): List<ItemCarrito>
        +deleteByProductoId(Integer): void
    }

    interface PedidoRepository {
        +findAllOrderByFechaHoraDesc(): List<Pedido>
    }
}

package "com.tienda.model" {
    class Producto {
        -Integer id
        -String nombre
        -String categoria
        -double precio
    }

    class ItemCarrito {
        -Long id
        -Producto producto
        -int cantidad
        -Integer pedidoId
        +getSubtotal(): double
    }

    class Pedido {
        -int id
        -LocalDateTime fechaHora
        -List<ItemCarrito> items
        -double totalAntesDescuento
        -double descuentoAplicado
        -double totalFinal
    }
}

ProductoController --> ProductoUseCase
CarritoController --> CarritoUseCase
PedidoController --> PedidoUseCase

ProductoUseCase --> ProductoService
CarritoUseCase --> CarritoService
CarritoUseCase --> ProductoService
PedidoUseCase --> PedidoService
PedidoUseCase --> CarritoUseCase

ProductoService --> ProductoRepository
CarritoService --> ItemCarritoRepository
PedidoService --> PedidoRepository

ProductoRepository --> Producto
ItemCarritoRepository --> ItemCarrito
PedidoRepository --> Pedido

ItemCarrito --> Producto
Pedido --> ItemCarrito
@enduml
```

## DESCRIPCIÓN DE RELACIONES

### Relaciones del Modelo de Dominio:
- **Producto**: Entidad independiente que representa los productos del catálogo
- **ItemCarrito**: Relaciona un producto con una cantidad específica
- **Pedido**: Contiene múltiples ItemCarrito y información del pedido cerrado

### Relaciones de la Arquitectura:
- **Controller → UseCase**: Los controladores delegan la lógica de negocio a los casos de uso
- **UseCase → Service**: Los casos de uso coordinan los servicios de infraestructura
- **Service → Repository**: Los servicios acceden a los datos a través de repositorios
- **Repository → Model**: Los repositorios manejan la persistencia de las entidades

### Flujo de Datos:
1. **Request** → Controller → UseCase → Service → Repository → Database
2. **Response** → Database → Repository → Service → UseCase → Controller → Response

## PATRONES IMPLEMENTADOS

### Arquitectura Hexagonal:
- **Puerto de Entrada**: Controllers (API REST)
- **Puerto de Salida**: Repositories (Persistencia)
- **Dominio**: UseCases (Lógica de negocio)
- **Infraestructura**: Services (Implementación técnica)

### Inyección de Dependencias:
- Todos los componentes usan constructor injection
- Spring maneja el ciclo de vida de los beans
- Bajo acoplamiento entre capas
