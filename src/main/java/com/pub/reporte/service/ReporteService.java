package com.pub.reporte.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.pub.reporte.client.BoletaClient;
import com.pub.reporte.dto.ReporteDTO;
import com.pub.reporte.model.Reporte;
import com.pub.reporte.repository.ReporteRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class ReporteService {

    private final ReporteRepository reporteRepository;
    private final BoletaClient boletaClient;

    public List<ReporteDTO.Response> listarTodos() {
        return reporteRepository.findAllByOrderByFechaGeneracionDesc()
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    public ReporteDTO.Response obtenerPorId(Long id) {
        return toResponse(buscarPorId(id));
    }

    /**
     * Genera un reporte de ventas para el rango de fechas dado.
     * Consulta ms-boleta via Feign y persiste el resumen en reportes_db.
     */
    public ReporteDTO.Response generarReporte(ReporteDTO.GenerarRequest req) {
        if (req.getFechaFin().isBefore(req.getFechaInicio())) {
            throw new IllegalArgumentException("La fecha fin no puede ser anterior a la fecha inicio");
        }

        // Obtener boletas del rango via Feign
        List<ReporteDTO.BoletaInfo> boletas = boletaClient
                .obtenerBoletasPorRango(req.getFechaInicio(), req.getFechaFin());

        // Filtrar solo pagadas
        List<ReporteDTO.BoletaInfo> pagadas = boletas.stream()
                .filter(b -> "PAGADA".equals(b.getEstado()))
                .collect(Collectors.toList());

        BigDecimal totalVentas = pagadas.stream()
                .map(ReporteDTO.BoletaInfo::getTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalImpuestos = pagadas.stream()
                .map(ReporteDTO.BoletaInfo::getImpuesto)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal promedio = pagadas.isEmpty() ? BigDecimal.ZERO
                : totalVentas.divide(BigDecimal.valueOf(pagadas.size()), 2, RoundingMode.HALF_UP);

        // Agrupar por método de pago
        Map<String, List<ReporteDTO.BoletaInfo>> porMetodo = pagadas.stream()
                .collect(Collectors.groupingBy(ReporteDTO.BoletaInfo::getMetodoPago));

        List<ReporteDTO.ResumenMetodoPago> resumenMetodos = porMetodo.entrySet().stream()
                .map(e -> ReporteDTO.ResumenMetodoPago.builder()
                        .metodoPago(e.getKey())
                        .cantidad(e.getValue().size())
                        .total(e.getValue().stream().map(ReporteDTO.BoletaInfo::getTotal)
                                .reduce(BigDecimal.ZERO, BigDecimal::add))
                        .build())
                .collect(Collectors.toList());

        ReporteDTO.ResumenVentas resumen = ReporteDTO.ResumenVentas.builder()
                .totalBoletas(pagadas.size())
                .totalVentas(totalVentas)
                .totalImpuestos(totalImpuestos)
                .promedioVenta(promedio)
                .porMetodoPago(resumenMetodos)
                .build();

        String datosJson = serializarJson(resumen);

        Reporte reporte = Reporte.builder()
                .fechaInicio(req.getFechaInicio())
                .fechaFin(req.getFechaFin())
                .totalVentas(totalVentas)
                .totalBoletas(pagadas.size())
                .datosJson(datosJson)
                .build();

        return toResponse(reporteRepository.save(reporte));
    }

    public void eliminar(Long id) {
        buscarPorId(id);
        reporteRepository.deleteById(id);
    }

    private Reporte buscarPorId(Long id) {
        return reporteRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Reporte con ID " + id + " no encontrado"));
    }

    private String serializarJson(Object obj) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            mapper.registerModule(new JavaTimeModule());
            return mapper.writeValueAsString(obj);
        } catch (JsonProcessingException e) {
            return "{}";
        }
    }

    private ReporteDTO.Response toResponse(Reporte r) {
        return ReporteDTO.Response.builder()
                .idReporte(r.getIdReporte())
                .fechaInicio(r.getFechaInicio())
                .fechaFin(r.getFechaFin())
                .fechaGeneracion(r.getFechaGeneracion())
                .totalVentas(r.getTotalVentas())
                .totalBoletas(r.getTotalBoletas())
                .datosJson(r.getDatosJson())
                .build();
    }
}
