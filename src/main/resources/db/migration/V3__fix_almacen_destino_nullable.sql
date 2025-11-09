-- V3__fix_almacen_destino_nullable.sql
-- Fix: Hacer que almacen_destino_id sea nullable ya que solo se usa en TRANSFERENCIA

ALTER TABLE inventario.movimientos_inventario 
ALTER COLUMN almacen_destino_id DROP NOT NULL;

-- Comentario actualizado
COMMENT ON COLUMN inventario.movimientos_inventario.almacen_destino_id IS 'ID del almacén destino (solo para TRANSFERENCIA)';
