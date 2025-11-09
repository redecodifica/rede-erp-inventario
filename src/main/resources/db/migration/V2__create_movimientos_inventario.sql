-- V2: Crear tabla de movimientos de inventario
-- Autor: Rede ERP
-- Fecha: 2025-11-07

-- =====================================================
-- TABLA: movimientos_inventario
-- Descripción: Registra todos los movimientos de stock
-- =====================================================

CREATE TABLE IF NOT EXISTS inventario.movimientos_inventario (
    id_movimiento BIGSERIAL PRIMARY KEY,
    empresa_id BIGINT NOT NULL,
    tipo_movimiento VARCHAR(20) NOT NULL CHECK (tipo_movimiento IN ('INGRESO', 'SALIDA', 'TRANSFERENCIA', 'AJUSTE')),
    
    -- Almacenes
    almacen_origen_id BIGINT NOT NULL,
    almacen_destino_id BIGINT,  -- Solo para TRANSFERENCIAS
    
    -- Producto y cantidad
    producto_id BIGINT NOT NULL,
    cantidad NUMERIC(10,2) NOT NULL CHECK (cantidad > 0),
    
    -- Costos
    costo_unitario NUMERIC(10,2),
    costo_total NUMERIC(12,2),
    
    -- Stock antes y después
    stock_anterior NUMERIC(10,2),
    stock_actual NUMERIC(10,2),
    
    -- Referencias
    motivo VARCHAR(500),
    documento_referencia VARCHAR(50),
    tipo_documento_referencia VARCHAR(30),
    
    -- Lotes y series (opcional)
    lote_id BIGINT,
    serie_id BIGINT,
    
    -- Auditoría
    usuario_id BIGINT NOT NULL,
    fecha_movimiento TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    fecha_creacion TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    observaciones VARCHAR(1000),
    
    -- Anulación
    anulado BOOLEAN DEFAULT FALSE,
    fecha_anulacion TIMESTAMP,
    motivo_anulacion VARCHAR(500),
    usuario_anulacion_id BIGINT,
    
    -- Foreign Keys (comentadas por ahora, descomentar cuando existan las tablas)
    -- CONSTRAINT fk_movimiento_producto FOREIGN KEY (producto_id) REFERENCES inventario.productos(id_producto),
    -- CONSTRAINT fk_movimiento_usuario FOREIGN KEY (usuario_id) REFERENCES core.usuarios(id_usuario),
    -- CONSTRAINT fk_movimiento_usuario_anulacion FOREIGN KEY (usuario_anulacion_id) REFERENCES core.usuarios(id_usuario)
    
    CONSTRAINT chk_transferencia_destino CHECK (
        (tipo_movimiento = 'TRANSFERENCIA' AND almacen_destino_id IS NOT NULL) OR
        (tipo_movimiento != 'TRANSFERENCIA')
    )
);

-- =====================================================
-- ÍNDICES para optimizar consultas
-- =====================================================

-- Índice por empresa y fecha (consultas principales)
CREATE INDEX IF NOT EXISTS idx_movimientos_empresa_fecha 
ON inventario.movimientos_inventario(empresa_id, fecha_movimiento DESC);

-- Índice por producto (para Kardex)
CREATE INDEX IF NOT EXISTS idx_movimientos_producto 
ON inventario.movimientos_inventario(producto_id, fecha_movimiento ASC);

-- Índice por almacén origen
CREATE INDEX IF NOT EXISTS idx_movimientos_almacen_origen 
ON inventario.movimientos_inventario(almacen_origen_id);

-- Índice por almacén destino (para transferencias)
CREATE INDEX IF NOT EXISTS idx_movimientos_almacen_destino 
ON inventario.movimientos_inventario(almacen_destino_id) 
WHERE almacen_destino_id IS NOT NULL;

-- Índice por tipo de movimiento
CREATE INDEX IF NOT EXISTS idx_movimientos_tipo 
ON inventario.movimientos_inventario(tipo_movimiento);

-- Índice por documento de referencia
CREATE INDEX IF NOT EXISTS idx_movimientos_documento 
ON inventario.movimientos_inventario(documento_referencia) 
WHERE documento_referencia IS NOT NULL;

-- Índice compuesto para búsqueda de Kardex
CREATE INDEX IF NOT EXISTS idx_movimientos_kardex 
ON inventario.movimientos_inventario(empresa_id, producto_id, almacen_origen_id, fecha_movimiento ASC, anulado);

-- Índice para movimientos no anulados
CREATE INDEX IF NOT EXISTS idx_movimientos_activos 
ON inventario.movimientos_inventario(empresa_id, anulado, fecha_movimiento DESC) 
WHERE anulado = FALSE;

-- =====================================================
-- COMENTARIOS en columnas
-- =====================================================

COMMENT ON TABLE inventario.movimientos_inventario IS 'Registro de todos los movimientos de inventario (ingresos, salidas, transferencias, ajustes)';

COMMENT ON COLUMN inventario.movimientos_inventario.tipo_movimiento IS 'INGRESO: entrada de mercancía | SALIDA: salida de mercancía | TRANSFERENCIA: movimiento entre almacenes | AJUSTE: corrección de inventario';
COMMENT ON COLUMN inventario.movimientos_inventario.almacen_destino_id IS 'Obligatorio solo para TRANSFERENCIAS';
COMMENT ON COLUMN inventario.movimientos_inventario.cantidad IS 'Cantidad del movimiento (siempre positiva)';
COMMENT ON COLUMN inventario.movimientos_inventario.stock_anterior IS 'Stock del producto antes del movimiento';
COMMENT ON COLUMN inventario.movimientos_inventario.stock_actual IS 'Stock del producto después del movimiento';
COMMENT ON COLUMN inventario.movimientos_inventario.documento_referencia IS 'Número de documento asociado (factura, guía, orden, etc)';
COMMENT ON COLUMN inventario.movimientos_inventario.tipo_documento_referencia IS 'Tipo de documento (FACTURA, GUIA_REMISION, ORDEN_COMPRA, etc)';
COMMENT ON COLUMN inventario.movimientos_inventario.anulado IS 'Indica si el movimiento fue anulado (revierte el stock)';
