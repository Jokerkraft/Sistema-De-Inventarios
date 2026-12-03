    -- Datos de demostración para el sistema de inventario.

    USE sistema_inventarios;

    -- Agrega ocho proveedores de muestra; Distribuidora ABC y Suministros XYZ
    -- se crean en database_script.sql.
    INSERT INTO proveedores (nombre, contacto, telefono, email, direccion, activo)
    SELECT datos.nombre, datos.contacto, datos.telefono, datos.email, datos.direccion, TRUE
    FROM (
        SELECT 'TecnoDistribuciones Demo' AS nombre, 'María López' AS contacto,
               '555-0303' AS telefono, 'ventas@tecnodemo.com' AS email,
               'Av. Central 123, Ciudad' AS direccion
        UNION ALL SELECT 'Papelería Central', 'Roberto Díaz', '555-0404',
               'contacto@papeleriacentral.com', 'Calle Reforma 45, Ciudad'
        UNION ALL SELECT 'Hogar y Más', 'Patricia Ruiz', '555-0505',
               'ventas@hogarymas.com', 'Av. Los Pinos 220, Ciudad'
        UNION ALL SELECT 'Limpieza Total', 'Carlos Méndez', '555-0606',
               'pedidos@limpiezatotal.com', 'Calle Industria 18, Ciudad'
        UNION ALL SELECT 'AudioVisión', 'Laura Torres', '555-0707',
               'info@audiovision.com', 'Blvd. del Sol 70, Ciudad'
        UNION ALL SELECT 'Computación Norte', 'Jorge Herrera', '555-0808',
               'ventas@computacionnorte.com', 'Av. Norte 310, Ciudad'
        UNION ALL SELECT 'Comercial del Centro', 'Elena Castro', '555-0909',
               'contacto@comercialcentro.com', 'Calle Hidalgo 12, Ciudad'
        UNION ALL SELECT 'Distribuciones Modernas', 'Miguel Flores', '555-1010',
               'pedidos@distribucionesmodernas.com', 'Av. Universidad 88, Ciudad'
    ) AS datos
    WHERE NOT EXISTS (
        SELECT 1 FROM proveedores existente WHERE existente.nombre = datos.nombre
    );

    -- Carga 50 productos con códigos correlativos PROD-001 a PROD-050.
    -- Hay distintos precios, categorías y existencias para que se luzcan las vistas.
    INSERT INTO productos
        (codigo, nombre, descripcion, precio_compra, precio_venta, stock_actual,
         id_categoria, id_proveedor, activo)
    SELECT datos.codigo, datos.nombre, datos.descripcion, datos.precio_compra,
           datos.precio_venta, datos.stock_actual, c.id_categoria, p.id_proveedor, TRUE
    FROM (
        SELECT 'PROD-001' AS codigo, 'Mouse inalámbrico' AS nombre,
               'Mouse óptico inalámbrico USB' AS descripcion, 180.00 AS precio_compra,
               299.00 AS precio_venta, 18 AS stock_actual, 'Tecnología' AS categoria,
               'TecnoDistribuciones Demo' AS proveedor
        UNION ALL SELECT 'PROD-002', 'Teclado compacto', 'Teclado USB de tamaño compacto', 250.00, 399.00, 0, 'Tecnología', 'Computación Norte'
        UNION ALL SELECT 'PROD-003', 'Cámara web HD', 'Cámara web con micrófono integrado', 420.00, 649.00, 7, 'Tecnología', 'AudioVisión'
        UNION ALL SELECT 'PROD-004', 'Audífonos estéreo', 'Audífonos con conexión alámbrica', 310.00, 499.00, 4, 'Tecnología', 'AudioVisión'
        UNION ALL SELECT 'PROD-005', 'Lámpara de escritorio', 'Lámpara LED para escritorio', 280.00, 450.00, 12, 'Hogar', 'Hogar y Más'
        UNION ALL SELECT 'PROD-006', 'Taza de cerámica', 'Taza de cerámica de 350 ml', 45.00, 89.00, 2, 'Hogar', 'Comercial del Centro'
        UNION ALL SELECT 'PROD-007', 'Limpiador multiusos', 'Limpiador líquido de 1 litro', 32.00, 59.00, 3, 'Limpieza', 'Limpieza Total'
        UNION ALL SELECT 'PROD-008', 'Paño de microfibra', 'Paño reutilizable para limpieza', 18.00, 35.00, 0, 'Limpieza', 'Limpieza Total'
        UNION ALL SELECT 'PROD-009', 'Monitor LED 24 pulgadas', 'Monitor Full HD con entrada HDMI', 2100.00, 2899.00, 9, 'Tecnología', 'Computación Norte'
        UNION ALL SELECT 'PROD-010', 'Disco SSD 1 TB', 'Unidad de estado sólido SATA de 1 TB', 1250.00, 1699.00, 6, 'Tecnología', 'TecnoDistribuciones Demo'
        UNION ALL SELECT 'PROD-011', 'Memoria USB 64 GB', 'Memoria USB 3.0 de 64 GB', 95.00, 159.00, 25, 'Tecnología', 'Computación Norte'
        UNION ALL SELECT 'PROD-012', 'Cargador USB-C', 'Cargador rápido USB-C de 30 W', 180.00, 299.00, 5, 'Tecnología', 'Distribuciones Modernas'
        UNION ALL SELECT 'PROD-013', 'Bocina Bluetooth', 'Bocina portátil recargable', 390.00, 649.00, 11, 'Tecnología', 'AudioVisión'
        UNION ALL SELECT 'PROD-014', 'Router inalámbrico', 'Router de doble banda para el hogar', 680.00, 999.00, 4, 'Tecnología', 'Computación Norte'
        UNION ALL SELECT 'PROD-015', 'Cable HDMI 2 m', 'Cable HDMI de alta velocidad', 70.00, 129.00, 0, 'Tecnología', 'Distribuciones Modernas'
        UNION ALL SELECT 'PROD-016', 'Tableta digitalizadora', 'Tableta compacta para dibujo digital', 850.00, 1299.00, 3, 'Tecnología', 'AudioVisión'
        UNION ALL SELECT 'PROD-017', 'Base para laptop', 'Base ajustable con ventilación', 320.00, 549.00, 8, 'Tecnología', 'TecnoDistribuciones Demo'
        UNION ALL SELECT 'PROD-018', 'Micrófono USB', 'Micrófono USB para videollamadas', 540.00, 899.00, 2, 'Tecnología', 'AudioVisión'
        UNION ALL SELECT 'PROD-019', 'Regulador de voltaje', 'Regulador de voltaje de 8 contactos', 460.00, 749.00, 6, 'Tecnología', 'Distribuciones Modernas'
        UNION ALL SELECT 'PROD-020', 'Impresora multifuncional', 'Impresora con escáner y conexión Wi-Fi', 1850.00, 2499.00, 1, 'Tecnología', 'Computación Norte'
        UNION ALL SELECT 'PROD-021', 'Cuaderno profesional', 'Cuaderno de 100 hojas tamaño carta', 38.00, 65.00, 30, 'Hogar', 'Papelería Central'
        UNION ALL SELECT 'PROD-022', 'Paquete de bolígrafos', 'Paquete con 10 bolígrafos de tinta azul', 42.00, 75.00, 17, 'Hogar', 'Papelería Central'
        UNION ALL SELECT 'PROD-023', 'Carpeta tamaño carta', 'Carpeta de plástico con broche', 16.00, 29.00, 22, 'Hogar', 'Papelería Central'
        UNION ALL SELECT 'PROD-024', 'Organizador de escritorio', 'Organizador con compartimentos múltiples', 95.00, 159.00, 5, 'Hogar', 'Comercial del Centro'
        UNION ALL SELECT 'PROD-025', 'Botella reutilizable', 'Botella de acero inoxidable de 750 ml', 140.00, 239.00, 9, 'Hogar', 'Hogar y Más'
        UNION ALL SELECT 'PROD-026', 'Cojín decorativo', 'Cojín decorativo de 40 por 40 cm', 110.00, 189.00, 3, 'Hogar', 'Hogar y Más'
        UNION ALL SELECT 'PROD-027', 'Juego de cubiertos', 'Juego de 16 cubiertos de acero', 260.00, 429.00, 7, 'Hogar', 'Comercial del Centro'
        UNION ALL SELECT 'PROD-028', 'Contenedor hermético', 'Recipiente hermético de 1 litro', 55.00, 95.00, 0, 'Hogar', 'Hogar y Más'
        UNION ALL SELECT 'PROD-029', 'Reloj despertador digital', 'Reloj con alarma y pantalla LED', 175.00, 289.00, 4, 'Hogar', 'Distribuciones Modernas'
        UNION ALL SELECT 'PROD-030', 'Extensión eléctrica', 'Extensión de 5 metros con 6 contactos', 125.00, 209.00, 13, 'Hogar', 'Comercial del Centro'
        UNION ALL SELECT 'PROD-031', 'Jabón líquido', 'Jabón líquido para manos de 500 ml', 28.00, 49.00, 16, 'Limpieza', 'Limpieza Total'
        UNION ALL SELECT 'PROD-032', 'Detergente en polvo', 'Detergente para ropa en presentación de 1 kg', 48.00, 79.00, 10, 'Limpieza', 'Limpieza Total'
        UNION ALL SELECT 'PROD-033', 'Desinfectante de pisos', 'Desinfectante con aroma fresco de 1 litro', 35.00, 59.00, 2, 'Limpieza', 'Distribuciones Modernas'
        UNION ALL SELECT 'PROD-034', 'Esponja multiusos', 'Paquete de 3 esponjas para cocina', 20.00, 35.00, 24, 'Limpieza', 'Comercial del Centro'
        UNION ALL SELECT 'PROD-035', 'Bolsas para basura', 'Rollo de 20 bolsas resistentes', 32.00, 55.00, 8, 'Limpieza', 'Limpieza Total'
        UNION ALL SELECT 'PROD-036', 'Limpiavidrios', 'Limpiador para vidrio en atomizador', 30.00, 52.00, 0, 'Limpieza', 'Distribuciones Modernas'
        UNION ALL SELECT 'PROD-037', 'Guantes de limpieza', 'Guantes reutilizables talla mediana', 25.00, 45.00, 6, 'Limpieza', 'Limpieza Total'
        UNION ALL SELECT 'PROD-038', 'Escoba multiusos', 'Escoba para interiores con mango largo', 75.00, 129.00, 3, 'Limpieza', 'Comercial del Centro'
        UNION ALL SELECT 'PROD-039', 'Trapeador de microfibra', 'Trapeador con repuesto lavable', 95.00, 159.00, 5, 'Limpieza', 'Limpieza Total'
        UNION ALL SELECT 'PROD-040', 'Cubeta con exprimidor', 'Cubeta plástica con sistema exprimidor', 130.00, 219.00, 1, 'Limpieza', 'Hogar y Más'
        UNION ALL SELECT 'PROD-041', 'Papel para impresión', 'Resma de papel blanco tamaño carta', 78.00, 119.00, 14, 'Hogar', 'Papelería Central'
        UNION ALL SELECT 'PROD-042', 'Marcadores de colores', 'Estuche con 12 marcadores lavables', 52.00, 89.00, 7, 'Hogar', 'Papelería Central'
        UNION ALL SELECT 'PROD-043', 'Tijeras escolares', 'Tijeras de punta redonda de 13 cm', 22.00, 39.00, 0, 'Hogar', 'Papelería Central'
        UNION ALL SELECT 'PROD-044', 'Cinta adhesiva', 'Rollo de cinta transparente de 50 m', 15.00, 27.00, 19, 'Hogar', 'Comercial del Centro'
        UNION ALL SELECT 'PROD-045', 'Calculadora básica', 'Calculadora de 12 dígitos con batería', 85.00, 139.00, 4, 'Hogar', 'Papelería Central'
        UNION ALL SELECT 'PROD-046', 'Audífonos inalámbricos', 'Audífonos Bluetooth con estuche de carga', 620.00, 999.00, 6, 'Tecnología', 'AudioVisión'
        UNION ALL SELECT 'PROD-047', 'Teclado inalámbrico', 'Teclado inalámbrico compacto USB', 340.00, 559.00, 2, 'Tecnología', 'Computación Norte'
        UNION ALL SELECT 'PROD-048', 'Luz LED inteligente', 'Foco LED inteligente compatible con Wi-Fi', 135.00, 229.00, 10, 'Hogar', 'Hogar y Más'
        UNION ALL SELECT 'PROD-049', 'Aspiradora compacta', 'Aspiradora para limpieza de superficies', 980.00, 1499.00, 3, 'Hogar', 'Distribuciones Modernas'
        UNION ALL SELECT 'PROD-050', 'Kit de limpieza para pantalla', 'Solución y paño para pantallas electrónicas', 60.00, 99.00, 12, 'Limpieza', 'TecnoDistribuciones Demo'
    ) AS datos
    LEFT JOIN categorias c ON c.nombre = datos.categoria
    LEFT JOIN proveedores p ON p.nombre = datos.proveedor
    ON DUPLICATE KEY UPDATE codigo = VALUES(codigo);

    -- Registra entradas y salidas históricas para cada producto de muestra una sola vez.
    -- Los movimientos reflejan el stock inicial y no vuelven a modificarlo al reejecutar.
    INSERT INTO movimientos
        (tipo, id_producto, cantidad, motivo, fecha, referencia, id_usuario)
    SELECT datos.tipo, p.id_producto, datos.cantidad, datos.motivo,
           DATE_SUB(NOW(), INTERVAL datos.horas HOUR), datos.referencia, u.id_usuario
    FROM (
        SELECT 'ENTRADA' AS tipo, codigo, stock_actual + salida AS cantidad,
               'Existencias iniciales para demostración' AS motivo, 336 AS horas,
               CONCAT('DEMO-ENTRADA-', codigo) AS referencia, salida
        FROM (
            SELECT 'PROD-001' AS codigo, 18 AS stock_actual, 2 AS salida
            UNION ALL SELECT 'PROD-002', 0, 8
            UNION ALL SELECT 'PROD-003', 7, 3
            UNION ALL SELECT 'PROD-004', 4, 2
            UNION ALL SELECT 'PROD-005', 12, 3
            UNION ALL SELECT 'PROD-006', 2, 3
            UNION ALL SELECT 'PROD-007', 3, 7
            UNION ALL SELECT 'PROD-008', 0, 4
            UNION ALL SELECT 'PROD-009', 9, 2
            UNION ALL SELECT 'PROD-010', 6, 3
            UNION ALL SELECT 'PROD-011', 25, 5
            UNION ALL SELECT 'PROD-012', 5, 2
            UNION ALL SELECT 'PROD-013', 11, 3
            UNION ALL SELECT 'PROD-014', 4, 2
            UNION ALL SELECT 'PROD-015', 0, 6
            UNION ALL SELECT 'PROD-016', 3, 2
            UNION ALL SELECT 'PROD-017', 8, 2
            UNION ALL SELECT 'PROD-018', 2, 2
            UNION ALL SELECT 'PROD-019', 6, 2
            UNION ALL SELECT 'PROD-020', 1, 2
            UNION ALL SELECT 'PROD-021', 30, 5
            UNION ALL SELECT 'PROD-022', 17, 3
            UNION ALL SELECT 'PROD-023', 22, 4
            UNION ALL SELECT 'PROD-024', 5, 2
            UNION ALL SELECT 'PROD-025', 9, 3
            UNION ALL SELECT 'PROD-026', 3, 2
            UNION ALL SELECT 'PROD-027', 7, 2
            UNION ALL SELECT 'PROD-028', 0, 4
            UNION ALL SELECT 'PROD-029', 4, 2
            UNION ALL SELECT 'PROD-030', 13, 3
            UNION ALL SELECT 'PROD-031', 16, 4
            UNION ALL SELECT 'PROD-032', 10, 3
            UNION ALL SELECT 'PROD-033', 2, 2
            UNION ALL SELECT 'PROD-034', 24, 5
            UNION ALL SELECT 'PROD-035', 8, 3
            UNION ALL SELECT 'PROD-036', 0, 4
            UNION ALL SELECT 'PROD-037', 6, 2
            UNION ALL SELECT 'PROD-038', 3, 2
            UNION ALL SELECT 'PROD-039', 5, 2
            UNION ALL SELECT 'PROD-040', 1, 2
            UNION ALL SELECT 'PROD-041', 14, 3
            UNION ALL SELECT 'PROD-042', 7, 2
            UNION ALL SELECT 'PROD-043', 0, 3
            UNION ALL SELECT 'PROD-044', 19, 4
            UNION ALL SELECT 'PROD-045', 4, 2
            UNION ALL SELECT 'PROD-046', 6, 2
            UNION ALL SELECT 'PROD-047', 2, 2
            UNION ALL SELECT 'PROD-048', 10, 3
            UNION ALL SELECT 'PROD-049', 3, 2
            UNION ALL SELECT 'PROD-050', 12, 3
        ) AS existencias
        UNION ALL
        SELECT 'SALIDA', codigo, salida, 'Salida de demostración', 120,
               CONCAT('DEMO-SALIDA-', codigo), salida
        FROM (
            SELECT 'PROD-001' AS codigo, 18 AS stock_actual, 2 AS salida
            UNION ALL SELECT 'PROD-002', 0, 8
            UNION ALL SELECT 'PROD-003', 7, 3
            UNION ALL SELECT 'PROD-004', 4, 2
            UNION ALL SELECT 'PROD-005', 12, 3
            UNION ALL SELECT 'PROD-006', 2, 3
            UNION ALL SELECT 'PROD-007', 3, 7
            UNION ALL SELECT 'PROD-008', 0, 4
            UNION ALL SELECT 'PROD-009', 9, 2
            UNION ALL SELECT 'PROD-010', 6, 3
            UNION ALL SELECT 'PROD-011', 25, 5
            UNION ALL SELECT 'PROD-012', 5, 2
            UNION ALL SELECT 'PROD-013', 11, 3
            UNION ALL SELECT 'PROD-014', 4, 2
            UNION ALL SELECT 'PROD-015', 0, 6
            UNION ALL SELECT 'PROD-016', 3, 2
            UNION ALL SELECT 'PROD-017', 8, 2
            UNION ALL SELECT 'PROD-018', 2, 2
            UNION ALL SELECT 'PROD-019', 6, 2
            UNION ALL SELECT 'PROD-020', 1, 2
            UNION ALL SELECT 'PROD-021', 30, 5
            UNION ALL SELECT 'PROD-022', 17, 3
            UNION ALL SELECT 'PROD-023', 22, 4
            UNION ALL SELECT 'PROD-024', 5, 2
            UNION ALL SELECT 'PROD-025', 9, 3
            UNION ALL SELECT 'PROD-026', 3, 2
            UNION ALL SELECT 'PROD-027', 7, 2
            UNION ALL SELECT 'PROD-028', 0, 4
            UNION ALL SELECT 'PROD-029', 4, 2
            UNION ALL SELECT 'PROD-030', 13, 3
            UNION ALL SELECT 'PROD-031', 16, 4
            UNION ALL SELECT 'PROD-032', 10, 3
            UNION ALL SELECT 'PROD-033', 2, 2
            UNION ALL SELECT 'PROD-034', 24, 5
            UNION ALL SELECT 'PROD-035', 8, 3
            UNION ALL SELECT 'PROD-036', 0, 4
            UNION ALL SELECT 'PROD-037', 6, 2
            UNION ALL SELECT 'PROD-038', 3, 2
            UNION ALL SELECT 'PROD-039', 5, 2
            UNION ALL SELECT 'PROD-040', 1, 2
            UNION ALL SELECT 'PROD-041', 14, 3
            UNION ALL SELECT 'PROD-042', 7, 2
            UNION ALL SELECT 'PROD-043', 0, 3
            UNION ALL SELECT 'PROD-044', 19, 4
            UNION ALL SELECT 'PROD-045', 4, 2
            UNION ALL SELECT 'PROD-046', 6, 2
            UNION ALL SELECT 'PROD-047', 2, 2
            UNION ALL SELECT 'PROD-048', 10, 3
            UNION ALL SELECT 'PROD-049', 3, 2
            UNION ALL SELECT 'PROD-050', 12, 3
        ) AS salidas
    ) AS datos
    JOIN productos p ON p.codigo = datos.codigo
    JOIN usuarios u ON u.username = 'admin'
    WHERE NOT EXISTS (
        SELECT 1 FROM movimientos existente WHERE existente.referencia = datos.referencia
    );
