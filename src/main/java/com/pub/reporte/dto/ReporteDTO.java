package com.pub.reporte.dto;

import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class ReporteDTO {

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class GenerarRequest {

        @NotNull(message = "La fecha de inicio es obligatoria")
        private LocalDateTime fechaInicio;

        @NotNull(message = "La fecha de fin es obligatoria")
        private LocalDateTime fechaFin;
    }

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class Response {
        private Long idReporte;
        private LocalDateTime fechaInicio;
        private LocalDateTime fechaFin;
        private LocalDateTime fechaGeneracion;
        private BigDecimal totalVentas;
        private Integer totalBoletas;
        private String datosJson;
    }

    // DTO para consumir boletas desde ms-boleta
    @Data @NoArgsConstructor
    public static class BoletaInfo {
        private Long idBoleta;
        private Long idPedido;
        private Long idCliente;
        private Long idMesa;
        private LocalDateTime fechaEmision;
        private BigDecimal subtotal;
        private BigDecimal impuesto;
        private BigDecimal total;
        private String metodoPago;
        private String estado;
    }

    // Resumen para datos_json
    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class ResumenVentas {
        private int totalBoletas;
        private BigDecimal totalVentas;
        private BigDecimal totalImpuestos;
        private BigDecimal promedioVenta;
        private List<ResumenMetodoPago> porMetodoPago;
    }

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class ResumenMetodoPago {
        private String metodoPago;
        private int cantidad;
        private BigDecimal total;
    }
}
