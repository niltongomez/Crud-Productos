-- Script para agregar la columna fecha_creacion a la tabla productos
-- Ejecutar este script en tu base de datos MySQL antes de ejecutar la aplicación

USE sistema_venta;

-- Agregar la columna fecha_creacion con valor por defecto
ALTER TABLE productos 
ADD COLUMN fecha_creacion DATETIME NULL DEFAULT CURRENT_TIMESTAMP;

-- Actualizar productos existentes con fecha actual
UPDATE productos 
SET fecha_creacion = CURRENT_TIMESTAMP 
WHERE fecha_creacion IS NULL;

-- Verificar que se agregó correctamente
SELECT COUNT(*) as total_productos, 
       COUNT(fecha_creacion) as productos_con_fecha 
FROM productos;

-- Ver estructura de la tabla
DESCRIBE productos;