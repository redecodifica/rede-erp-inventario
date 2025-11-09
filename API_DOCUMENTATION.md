# 📦 API de Inventario - Documentación para Frontend

## 🌐 Información General

- **Base URL**: `http://localhost:8083/api/inventario`
- **Autenticación**: Header `X-Empresa-ID` (requerido en todas las peticiones)
- **Content-Type**: `application/json`
- **Formato de Respuesta**: JSON

## 📋 Headers Requeridos

Todas las peticiones deben incluir:

```javascript
{
  "X-Empresa-ID": "1",
  "Content-Type": "application/json"
}
```

---

## 🛍️ ENDPOINTS DE PRODUCTOS

### 1. Listar Productos (GET)

**Endpoint**: `GET /productos`

**Descripción**: Obtiene una lista paginada de productos activos

**Query Parameters**:
- `page` (opcional): Número de página (default: 0)
- `size` (opcional): Tamaño de página (default: 20)
- `sort` (opcional): Campo para ordenar

**Ejemplo de Request**:
```javascript
fetch('http://localhost:8083/api/inventario/productos?page=0&size=20', {
  method: 'GET',
  headers: {
    'X-Empresa-ID': '1'
  }
})
```

**Ejemplo de Response**:
```json
{
  "content": [
    {
      "id": 9,
      "empresaId": 1,
      "codigo": "PROD001",
      "nombre": "Laptop HP Pavilion 15 - REACTIVADO",
      "descripcion": "Laptop HP Pavilion 15 pulgadas",
      "categoriaId": null,
      "categoriaNombre": null,
      "marcaId": null,
      "marcaNombre": null,
      "codigoSunat": "43211500",
      "tipoProducto": "BIEN",
      "tipoAfectacionIgv": "10",
      "unidadMedidaId": 1,
      "unidadMedidaCodigo": null,
      "precioCompra": 2000.0000,
      "precioVenta": 2800.0000,
      "monedaId": null,
      "monedaCodigo": null,
      "stockMinimo": 10.0000,
      "stockMaximo": 100.0000,
      "controlLote": false,
      "controlSerie": true,
      "permiteDecimales": false,
      "imagenUrl": null,
      "activo": true,
      "stockActual": 0,
      "stockDisponible": 0
    }
  ],
  "pageable": {
    "pageNumber": 0,
    "pageSize": 20,
    "offset": 0
  },
  "totalElements": 1,
  "totalPages": 1,
  "first": true,
  "last": true,
  "empty": false
}
```

---

### 2. Obtener Producto por ID (GET)

**Endpoint**: `GET /productos/{id}`

**Descripción**: Obtiene un producto específico por su ID

**Parámetros**:
- `id`: ID del producto

**Ejemplo de Request**:
```javascript
fetch('http://localhost:8083/api/inventario/productos/9', {
  method: 'GET',
  headers: {
    'X-Empresa-ID': '1'
  }
})
```

**Response**: Objeto producto (igual estructura que en listar)

---

### 3. Crear Producto (POST)

**Endpoint**: `POST /productos`

**Descripción**: Crea un nuevo producto

**Body (JSON)**:
```json
{
  "codigo": "PROD001",
  "nombre": "Laptop HP Pavilion",
  "descripcion": "Laptop HP Pavilion 15 pulgadas",
  "codigoSunat": "43211500",
  "tipoProducto": "BIEN",
  "tipoAfectacionIgv": "10",
  "unidadMedidaId": 1,
  "precioCompra": 2000.00,
  "precioVenta": 2500.00,
  "monedaId": 1,
  "stockMinimo": 5.0,
  "stockMaximo": 50.0,
  "controlLote": false,
  "controlSerie": true,
  "permiteDecimales": false,
  "activo": true
}
```

**Campos Requeridos** (⚠️ Obligatorios):
- `codigo` (String): Código/SKU del producto
- `nombre` (String): Nombre del producto
- `codigoSunat` (String): Código SUNAT (catálogo 25)
- `tipoProducto` (String): "BIEN" o "SERVICIO"
- `tipoAfectacionIgv` (String): Código catálogo 07 SUNAT (ej: "10")
- `unidadMedidaId` (Long): ID de unidad de medida
- `precioVenta` (Decimal): Precio de venta
- `monedaId` (Long): 1=PEN, otro=USD

**Campos Opcionales**:
- `descripcion` (String)
- `categoriaId` (Long)
- `marcaId` (Long)
- `precioCompra` (Decimal)
- `stockMinimo` (Decimal)
- `stockMaximo` (Decimal)
- `controlLote` (Boolean): default false
- `controlSerie` (Boolean): default false
- `permiteDecimales` (Boolean): default false
- `imagenUrl` (String)
- `activo` (Boolean): default true

**Ejemplo de Request en React**:
```javascript
const crearProducto = async (producto) => {
  const response = await fetch('http://localhost:8083/api/inventario/productos', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      'X-Empresa-ID': '1'
    },
    body: JSON.stringify(producto)
  });
  
  if (!response.ok) {
    throw new Error('Error al crear producto');
  }
  
  return await response.json();
};
```

**Response**: Objeto producto creado con su ID

---

### 4. Actualizar Producto (PUT)

**Endpoint**: `PUT /productos/{id}`

**Descripción**: Actualiza un producto existente

**Parámetros**:
- `id`: ID del producto a actualizar

**Body (JSON)**: Misma estructura que POST

**⚠️ IMPORTANTE**: Para actualizar, se debe enviar **TODOS** los campos requeridos, incluyendo `precioCompra`

**Ejemplo de Request**:
```javascript
const actualizarProducto = async (id, producto) => {
  const response = await fetch(`http://localhost:8083/api/inventario/productos/${id}`, {
    method: 'PUT',
    headers: {
      'Content-Type': 'application/json',
      'X-Empresa-ID': '1'
    },
    body: JSON.stringify(producto)
  });
  
  if (!response.ok) {
    throw new Error('Error al actualizar producto');
  }
  
  return await response.json();
};
```

**Response**: Objeto producto actualizado

---

### 5. Eliminar Producto (DELETE)

**Endpoint**: `DELETE /productos/{id}`

**Descripción**: Elimina (desactiva) un producto (soft delete)

**⚠️ NOTA**: No elimina físicamente, solo marca como `activo: false`

**Parámetros**:
- `id`: ID del producto a eliminar

**Ejemplo de Request**:
```javascript
const eliminarProducto = async (id) => {
  const response = await fetch(`http://localhost:8083/api/inventario/productos/${id}`, {
    method: 'DELETE',
    headers: {
      'X-Empresa-ID': '1'
    }
  });
  
  if (!response.ok) {
    throw new Error('Error al eliminar producto');
  }
  
  // No retorna contenido (204 No Content)
};
```

**Response**: Sin contenido (status 200)

---

### 6. Buscar Productos (GET)

**Endpoint**: `GET /productos/buscar`

**Descripción**: Busca productos por nombre, código o código de barras

**Query Parameters**:
- `busqueda` (requerido): Texto a buscar
- `page` (opcional): Número de página
- `size` (opcional): Tamaño de página

**Ejemplo de Request**:
```javascript
const buscarProductos = async (texto) => {
  const response = await fetch(
    `http://localhost:8083/api/inventario/productos/buscar?busqueda=${encodeURIComponent(texto)}`,
    {
      method: 'GET',
      headers: {
        'X-Empresa-ID': '1'
      }
    }
  );
  
  return await response.json();
};
```

**Response**: Lista paginada de productos (misma estructura que listar)

---

## 🎯 Ejemplos Prácticos para React

### Service completo para Productos

```javascript
// src/services/productoService.js

const API_BASE_URL = 'http://localhost:8083/api/inventario';
const EMPRESA_ID = '1';

const getHeaders = () => ({
  'Content-Type': 'application/json',
  'X-Empresa-ID': EMPRESA_ID
});

export const productoService = {
  // Listar todos los productos
  listarProductos: async (page = 0, size = 20) => {
    const response = await fetch(
      `${API_BASE_URL}/productos?page=${page}&size=${size}`,
      {
        method: 'GET',
        headers: getHeaders()
      }
    );
    if (!response.ok) throw new Error('Error al listar productos');
    return await response.json();
  },

  // Obtener producto por ID
  obtenerProducto: async (id) => {
    const response = await fetch(
      `${API_BASE_URL}/productos/${id}`,
      {
        method: 'GET',
        headers: getHeaders()
      }
    );
    if (!response.ok) throw new Error('Error al obtener producto');
    return await response.json();
  },

  // Crear producto
  crearProducto: async (producto) => {
    const response = await fetch(
      `${API_BASE_URL}/productos`,
      {
        method: 'POST',
        headers: getHeaders(),
        body: JSON.stringify(producto)
      }
    );
    if (!response.ok) throw new Error('Error al crear producto');
    return await response.json();
  },

  // Actualizar producto
  actualizarProducto: async (id, producto) => {
    const response = await fetch(
      `${API_BASE_URL}/productos/${id}`,
      {
        method: 'PUT',
        headers: getHeaders(),
        body: JSON.stringify(producto)
      }
    );
    if (!response.ok) throw new Error('Error al actualizar producto');
    return await response.json();
  },

  // Eliminar producto
  eliminarProducto: async (id) => {
    const response = await fetch(
      `${API_BASE_URL}/productos/${id}`,
      {
        method: 'DELETE',
        headers: getHeaders()
      }
    );
    if (!response.ok) throw new Error('Error al eliminar producto');
  },

  // Buscar productos
  buscarProductos: async (busqueda, page = 0, size = 20) => {
    const response = await fetch(
      `${API_BASE_URL}/productos/buscar?busqueda=${encodeURIComponent(busqueda)}&page=${page}&size=${size}`,
      {
        method: 'GET',
        headers: getHeaders()
      }
    );
    if (!response.ok) throw new Error('Error al buscar productos');
    return await response.json();
  }
};
```

### Componente de ejemplo (Lista de Productos)

```jsx
// src/components/ProductosList.jsx
import { useState, useEffect } from 'react';
import { productoService } from '../services/productoService';

export const ProductosList = () => {
  const [productos, setProductos] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  useEffect(() => {
    cargarProductos();
  }, []);

  const cargarProductos = async () => {
    try {
      setLoading(true);
      const data = await productoService.listarProductos();
      setProductos(data.content);
      setError(null);
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  };

  const handleEliminar = async (id) => {
    if (window.confirm('¿Eliminar producto?')) {
      try {
        await productoService.eliminarProducto(id);
        cargarProductos(); // Recargar lista
      } catch (err) {
        alert('Error al eliminar: ' + err.message);
      }
    }
  };

  if (loading) return <div>Cargando...</div>;
  if (error) return <div>Error: {error}</div>;

  return (
    <div>
      <h2>Productos</h2>
      <table>
        <thead>
          <tr>
            <th>Código</th>
            <th>Nombre</th>
            <th>Precio Venta</th>
            <th>Stock</th>
            <th>Acciones</th>
          </tr>
        </thead>
        <tbody>
          {productos.map(producto => (
            <tr key={producto.id}>
              <td>{producto.codigo}</td>
              <td>{producto.nombre}</td>
              <td>S/ {producto.precioVenta}</td>
              <td>{producto.stockActual}</td>
              <td>
                <button onClick={() => handleEliminar(producto.id)}>
                  Eliminar
                </button>
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
};
```

---

## 🔍 Códigos y Catálogos SUNAT

### Tipos de Producto
- `BIEN`: Producto físico
- `SERVICIO`: Servicio

### Tipo de Afectación IGV (catálogo 07)
- `10`: Gravado - Operación Onerosa
- `20`: Exonerado - Operación Onerosa
- `30`: Inafecto - Operación Onerosa
- `40`: Exportación

### Moneda
- `1`: PEN (Soles)
- `2`: USD (Dólares)

---

## ⚠️ Validaciones y Reglas de Negocio

1. **Código único**: El `codigo` (SKU) debe ser único por empresa
2. **Campos obligatorios**: codigo, nombre, codigoSunat, tipoProducto, tipoAfectacionIgv, unidadMedidaId, precioVenta, monedaId
3. **Precios**: Deben ser números positivos
4. **Stock**: stockMinimo debe ser menor que stockMaximo
5. **Soft delete**: Los productos eliminados se marcan como `activo: false` pero no se borran de la BD

---

## 🐛 Manejo de Errores

### Códigos HTTP
- `200`: Éxito
- `201`: Creado
- `400`: Error de validación (datos incorrectos)
- `404`: No encontrado
- `500`: Error del servidor

### Ejemplo de manejo de errores en React

```javascript
try {
  const producto = await productoService.crearProducto(datos);
  // Éxito
  console.log('Producto creado:', producto);
} catch (error) {
  // Error
  if (error.message.includes('400')) {
    alert('Datos incorrectos, verifica los campos requeridos');
  } else if (error.message.includes('404')) {
    alert('Producto no encontrado');
  } else {
    alert('Error del servidor');
  }
}
```

---

## 📦 Estructura de Datos Completa

```typescript
interface Producto {
  id?: number;                    // Auto-generado
  empresaId?: number;             // Auto-asignado
  codigo: string;                 // SKU único
  nombre: string;
  descripcion?: string;
  categoriaId?: number;
  categoriaNombre?: string;       // Solo lectura
  marcaId?: number;
  marcaNombre?: string;           // Solo lectura
  codigoSunat: string;            // Catálogo 25 SUNAT
  tipoProducto: 'BIEN' | 'SERVICIO';
  tipoAfectacionIgv: string;      // Catálogo 07 SUNAT
  unidadMedidaId: number;
  unidadMedidaCodigo?: string;    // Solo lectura
  precioCompra?: number;
  precioVenta: number;
  monedaId: number;               // 1=PEN, 2=USD
  monedaCodigo?: string;          // Solo lectura
  stockMinimo?: number;
  stockMaximo?: number;
  controlLote?: boolean;
  controlSerie?: boolean;
  permiteDecimales?: boolean;
  imagenUrl?: string;
  activo?: boolean;
  stockActual?: number;           // Solo lectura
  stockDisponible?: number;       // Solo lectura
}
```

---

## 🚀 Endpoints Próximos (En Desarrollo)

- `/almacenes` - Gestión de almacenes
- `/stock` - Control de stock por almacén
- `/kardex` - Movimientos de inventario
- `/lotes` - Control de lotes y vencimientos

---

## 📞 Soporte

Para dudas o problemas:
- Revisar logs del servicio en la consola
- Puerto del servicio: **8083**
- Base de datos: PostgreSQL en puerto **5432**
- Base de datos: **inventario_db**

---

**Última actualización**: 2 de noviembre de 2025
**Versión del API**: 1.0.0
