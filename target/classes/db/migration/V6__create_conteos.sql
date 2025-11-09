-- =====================================================
-- MIGRACIÓN V6: CONTEOS DE INVENTARIO FÍSICO
-- =====================================================
-- Autor: Rede ERP
-- Fecha: 2025-11-08
-- Descripción: Tablas para gestión de conteos físicos de inventario
-- =====================================================

-- Tabla: conteos
-- Sesiones de conteo de inventario físico
CREATE TABLE inventario.conteos (
    id_conteo BIGSERIAL PRIMARY KEY,
    empresa_id BIGINT NOT NULL,
    
    -- Datos del conteo
    codigo VARCHAR(20) NOT NULL UNIQUE,
    nombre VARCHAR(200) NOT NULL,
    descripcion TEXT,
    
    -- Alcance del conteo
    almacen_id BIGINT NOT NULL,
    tipo_conteo VARCHAR(20) NOT NULL, -- TOTAL, CICLICO, SELECTIVO
    
    -- Estado del conteo
    estado VARCHAR(20) NOT NULL DEFAULT 'PLANIFICADO',
    -- PLANIFICADO -> EN_PROCESO -> FINALIZADO -> APROBADO -> RECHAZADO
    
    -- Fechas
    fecha_planificada TIMESTAMP NOT NULL,
    fecha_inicio TIMESTAMP,
    fecha_fin TIMESTAMP,
    fecha_aprobacion TIMESTAMP,
    
    -- Usuarios
    usuario_creacion_id BIGINT NOT NULL,
    usuario_responsable_id BIGINT NOT NULL,
    usuario_aprobacion_id BIGINT,
    
    -- Observaciones
    observaciones TEXT,
    motivo_rechazo TEXT,
    
    -- Auditoría
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    fecha_actualizacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    -- Constraints
    CONSTRAINT fk_conteo_almacen FOREIGN KEY (almacen_id) 
        REFERENCES inventario.almacenes(id_almacen),
    CONSTRAINT chk_tipo_conteo CHECK (tipo_conteo IN ('TOTAL', 'CICLICO', 'SELECTIVO')),
    CONSTRAINT chk_estado_conteo CHECK (estado IN ('PLANIFICADO', 'EN_PROCESO', 'FINALIZADO', 'APROBADO', 'RECHAZADO'))
);

-- Tabla: conteo_detalle
-- Detalle de productos contados
CREATE TABLE inventario.conteo_detalle (
    id_conteo_detalle BIGSERIAL PRIMARY KEY,
    conteo_id BIGINT NOT NULL,
    producto_id BIGINT NOT NULL,
    
    -- Cantidades
    cantidad_sistema DECIMAL(12,2) NOT NULL DEFAULT 0, -- Stock según sistema
    cantidad_contada DECIMAL(12,2), -- Stock físico contado
    diferencia DECIMAL(12,2), -- Diferencia calculada
    
    -- Estado del item
    estado VARCHAR(20) NOT NULL DEFAULT 'PENDIENTE',
    -- PENDIENTE -> CONTADO -> APROBADO
    
    -- Usuario que contó
    usuario_conteo_id BIGINT,
    fecha_conteo TIMESTAMP,
    
    -- Observaciones
    observaciones TEXT,
    
    -- Auditoría
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    fecha_actualizacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    -- Constraints
    CONSTRAINT fk_conteo_detalle_conteo FOREIGN KEY (conteo_id) 
        REFERENCES inventario.conteos(id_conteo) ON DELETE CASCADE,
    CONSTRAINT fk_conteo_detalle_producto FOREIGN KEY (producto_id) 
        REFERENCES inventario.productos(id_producto),
    CONSTRAINT chk_estado_detalle CHECK (estado IN ('PENDIENTE', 'CONTADO', 'APROBADO')),
    CONSTRAINT uq_conteo_producto UNIQUE (conteo_id, producto_id)
);

-- Tabla: conteo_ajustes
-- Ajustes generados automáticamente después de aprobar un conteo
CREATE TABLE inventario.conteo_ajustes (
    id_ajuste BIGSERIAL PRIMARY KEY,
    conteo_id BIGINT NOT NULL,
    movimiento_id BIGINT, -- Referencia al movimiento de ajuste generado
    
    -- Datos del ajuste
    producto_id BIGINT NOT NULL,
    cantidad_ajuste DECIMAL(12,2) NOT NULL,
    tipo_ajuste VARCHAR(20) NOT NULL, -- POSITIVO, NEGATIVO
    
    -- Observaciones
    observaciones TEXT,
    
    -- Auditoría
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    usuario_creacion_id BIGINT NOT NULL,
    
    -- Constraints
    CONSTRAINT fk_ajuste_conteo FOREIGN KEY (conteo_id) 
        REFERENCES inventario.conteos(id_conteo),
    CONSTRAINT fk_ajuste_producto FOREIGN KEY (producto_id) 
        REFERENCES inventario.productos(id_producto),
    CONSTRAINT fk_ajuste_movimiento FOREIGN KEY (movimiento_id) 
        REFERENCES inventario.movimientos_inventario(id_movimiento),
    CONSTRAINT chk_tipo_ajuste CHECK (tipo_ajuste IN ('POSITIVO', 'NEGATIVO'))
);

-- =====================================================
-- ÍNDICES PARA OPTIMIZACIÓN
-- =====================================================

-- Conteos
CREATE INDEX idx_conteo_empresa ON inventario.conteos(empresa_id);
CREATE INDEX idx_conteo_almacen ON inventario.conteos(almacen_id);
CREATE INDEX idx_conteo_estado ON inventario.conteos(estado);
CREATE INDEX idx_conteo_fecha_planificada ON inventario.conteos(fecha_planificada);
CREATE INDEX idx_conteo_codigo ON inventario.conteos(codigo);

-- Conteo Detalle
CREATE INDEX idx_conteo_detalle_conteo ON inventario.conteo_detalle(conteo_id);
CREATE INDEX idx_conteo_detalle_producto ON inventario.conteo_detalle(producto_id);
CREATE INDEX idx_conteo_detalle_estado ON inventario.conteo_detalle(estado);

-- Conteo Ajustes
CREATE INDEX idx_ajuste_conteo ON inventario.conteo_ajustes(conteo_id);
CREATE INDEX idx_ajuste_producto ON inventario.conteo_ajustes(producto_id);
CREATE INDEX idx_ajuste_movimiento ON inventario.conteo_ajustes(movimiento_id);

-- =====================================================
-- COMENTARIOS
-- =====================================================

COMMENT ON TABLE inventario.conteos IS 'Sesiones de conteo físico de inventario';
COMMENT ON TABLE inventario.conteo_detalle IS 'Detalle de productos contados en cada sesión';
COMMENT ON TABLE inventario.conteo_ajustes IS 'Ajustes automáticos generados después de aprobar un conteo';

COMMENT ON COLUMN inventario.conteos.tipo_conteo IS 'TOTAL: Todo el almacén, CICLICO: Rotativo por categorías, SELECTIVO: Productos específicos';
COMMENT ON COLUMN inventario.conteos.estado IS 'PLANIFICADO -> EN_PROCESO -> FINALIZADO -> APROBADO/RECHAZADO';
COMMENT ON COLUMN inventario.conteo_detalle.diferencia IS 'cantidad_contada - cantidad_sistema';
