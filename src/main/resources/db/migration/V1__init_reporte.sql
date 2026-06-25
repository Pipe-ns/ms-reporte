CREATE TABLE IF NOT EXISTS reporte (
    id_reporte        BIGINT AUTO_INCREMENT PRIMARY KEY,
    fecha_inicio      TIMESTAMP     NOT NULL,
    fecha_fin         TIMESTAMP     NOT NULL,
    fecha_generacion  TIMESTAMP     DEFAULT CURRENT_TIMESTAMP,
    total_ventas      DECIMAL(10,2) NOT NULL,
    total_boletas     INT           NOT NULL,
    datos_json        TEXT
);
