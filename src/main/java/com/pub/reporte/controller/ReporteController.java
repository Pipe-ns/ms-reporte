package com.pub.reporte.controller;

import com.pub.reporte.dto.ReporteDTO;
import com.pub.reporte.service.ReporteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.Link;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@RestController
@RequestMapping("/api/reportes")
@RequiredArgsConstructor
@Tag(name = "Reportes", description = "Todas las operaciones relacionadas a los reportes y las bases de datos asociadas.")
public class ReporteController {

    private final ReporteService reporteService;

    @GetMapping
    @Operation(summary = "Listar reportes", description = "Enlista todos los reportes generados.")
    public ResponseEntity<CollectionModel<EntityModel<ReporteDTO.Response>>> listarTodos() {
        List<EntityModel<ReporteDTO.Response>> reportes = reporteService.listarTodos()
                .stream()
                .map(this::toModel)
                .collect(Collectors.toList());

        Link selfLink = linkTo(methodOn(ReporteController.class).listarTodos()).withSelfRel();
        return ResponseEntity.ok(CollectionModel.of(reportes, selfLink));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Reporte por ID", description = "Retorna un reporte segun su ID.")
    public ResponseEntity<EntityModel<ReporteDTO.Response>> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(toModel(reporteService.obtenerPorId(id)));
    }

    private EntityModel<ReporteDTO.Response> toModel(ReporteDTO.Response reporte) {
        return EntityModel.of(reporte,
                linkTo(methodOn(ReporteController.class).obtenerPorId(reporte.getIdReporte())).withSelfRel(),
                linkTo(methodOn(ReporteController.class).listarTodos()).withRel("reportes"));
    }

    @PostMapping("/generar")
    @Operation(summary = "Generar reporte", description = "Genera un reporte segun fecha de inicio y fecha final.")
    public ResponseEntity<ReporteDTO.Response> generarReporte(
            @Valid @RequestBody ReporteDTO.GenerarRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(reporteService.generarReporte(req));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar reporte", description = "Elimina un reporte segun su ID.")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        reporteService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
