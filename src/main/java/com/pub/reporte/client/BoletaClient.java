package com.pub.reporte.client;

import com.pub.reporte.dto.ReporteDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDateTime;
import java.util.List;

@FeignClient(name = "ms-boleta", url = "${feign.boleta.url}")
public interface BoletaClient {

    @GetMapping("/api/boletas/rango")
    List<ReporteDTO.BoletaInfo> obtenerBoletasPorRango(
            @RequestParam("inicio") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime inicio,
            @RequestParam("fin") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fin);

    @GetMapping("/api/boletas/estado/PAGADA")
    List<ReporteDTO.BoletaInfo> obtenerBoletasPagadas();
}
