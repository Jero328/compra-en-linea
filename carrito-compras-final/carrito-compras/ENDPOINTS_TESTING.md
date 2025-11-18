# Endpoints para Pruebas - Sistema de Carrito de Compras

## URL Base
```
http://localhost:8080
```

## 1. GESTIÓN DE PRODUCTOS

### Listar todos los productos (Catálogo)
```
GET /productos
```
**Respuesta esperada**: Lista de productos con id, nombre, categoría y precio

### Crear producto
```
POST /productos
Content-Type: application/json

{
    "id": 4,
    "nombre": "Laptop",
    "categoria": "Electrónica",
    "precio": 1500000
}
```

### Consultar producto por ID
```
GET /productos/1
```

### Actualizar producto
```
PUT /productos/1
Content-Type: application/json

{
    "id": 1,
    "nombre": "Smartphone",
    "categoria": "Electrónica",
    "precio": 900000
}
```

### Eliminar producto
```
DELETE /productos/1
```

### Consultar productos por categoría
```
GET /productos/categoria/Electrónica
```

### Consultar productos con precio mayor a X
```
GET /productos/precio/mayor/100000
```

### Consultar productos en rango de precio
```
GET /productos/precio/rango?min=50000&max=200000
```

## 2. GESTIÓN DEL CARRITO

### Ver carrito de compras
```
GET /carrito
```
**Respuesta esperada**: Lista de items con producto, cantidad y subtotal

### Agregar producto al carrito
```
POST /carrito/agregar/1?cantidad=2
```
**Validaciones**: 
- ID de producto debe existir
- Cantidad debe ser > 0

### Actualizar cantidad en carrito
```
PUT /carrito/cantidad/1?cantidad=3
```
**Nota**: Si cantidad = 0, elimina el item del carrito

### Eliminar producto del carrito
```
DELETE /carrito/eliminar/1
```

## 3. GESTIÓN DE PEDIDOS

### Cerrar pedido (Checkout)
```
POST /pedido/cerrar
```
**Validaciones**:
- Carrito no puede estar vacío
- Aplica descuento del 5% si total > $100,000

**Respuesta esperada**: Resumen con:
- ID de pedido
- Fecha y hora
- Lista de items
- Total antes de descuento
- Descuento aplicado
- Total final

### Cancelar pedido
```
POST /pedido/cancelar
```
**Nota**: Solo funciona si hay un carrito activo (no cerrado)

### Ver historial de pedidos
```
GET /pedido/historial
```

## FLUJO DE PRUEBA COMPLETO

### Paso 1: Verificar productos iniciales
```
GET /productos
```

### Paso 2: Agregar productos al carrito
```
POST /carrito/agregar/1?cantidad=2
POST /carrito/agregar/2?cantidad=1
POST /carrito/agregar/3?cantidad=1
```

### Paso 3: Ver carrito
```
GET /carrito
```

### Paso 4: Actualizar cantidad
```
PUT /carrito/cantidad/1?cantidad=3
```

### Paso 5: Cerrar pedido
```
POST /pedido/cerrar
```

### Paso 6: Verificar historial
```
GET /pedido/historial
```

### Paso 7: Verificar que carrito está vacío
```
GET /carrito
```

## CASOS DE PRUEBA DE VALIDACIÓN

### Validaciones de Producto
- Crear producto con ID duplicado (debe fallar)
- Crear producto sin nombre (debe fallar)
- Crear producto con precio negativo (debe fallar)

### Validaciones de Carrito
- Agregar producto inexistente (debe fallar)
- Agregar cantidad 0 o negativa (debe fallar)
- Actualizar cantidad de producto no en carrito (debe fallar)

### Validaciones de Pedido
- Cerrar pedido con carrito vacío (debe fallar)
- Cancelar pedido cuando no hay carrito activo (debe fallar)

## PRUEBA DE DESCUENTO

### Para probar descuento del 5%:
```
POST /carrito/agregar/1?cantidad=3
```
(3 celulares = 2,400,000 > 100,000, debe aplicar descuento)

### Verificar en el cierre:
```
POST /pedido/cerrar
```
**Resultado esperado**:
- Total antes descuento: 2,400,000
- Descuento aplicado: 120,000 (5%)
- Total final: 2,280,000
