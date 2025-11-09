-- V4__insert_almacenes_prueba.sql
-- Insertar almacenes de prueba para desarrollo

INSERT INTO inventario.almacenes (
    empresa_id, establecimiento_id, codigo, nombre, descripcion, 
    tipo_almacen, direccion, es_principal, activo
) VALUES
(1, 1, 'ALM-001', 'Almacén Principal', 'Almacén principal de la empresa', 'PRINCIPAL', 'Av. Principal 123, Lima', TRUE, TRUE),
(1, 1, 'ALM-002', 'Almacén Secundario', 'Almacén de respaldo', 'SECUNDARIO', 'Jr. Secundario 456, Lima', FALSE, TRUE),
(1, 1, 'ALM-003', 'Almacén en Tránsito', 'Para mercancía en movimiento', 'TRANSITO', 'Zona Industrial', FALSE, TRUE)
ON CONFLICT DO NOTHING;

-- Comentario
COMMENT ON TABLE inventario.almacenes IS 'Almacenes físicos para gestión de inventario';
