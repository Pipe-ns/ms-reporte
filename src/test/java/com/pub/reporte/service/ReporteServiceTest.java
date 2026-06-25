package com.pub.reporte.service;

import com.pub.reporte.client.BoletaClient;
import com.pub.reporte.dto.ReporteDTO;
import com.pub.reporte.model.Reporte;
import com.pub.reporte.repository.ReporteRepository;
import net.datafaker.Faker;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

/**
 * Pruebas unitarias de ReporteService usando JUnit 5 + Mockito.
 * Los datos de prueba se generan dinámicamente con Datafaker.
 * El Feign Client (BoletaClient) se simula con mock.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("ReporteService - pruebas unitarias")
class ReporteServiceTest {

    @Mock
    private ReporteRepository reporteRepository;

    @Mock
    private BoletaClient boletaClient;

    @InjectMocks
    private ReporteService reporteService;

    private final Faker faker = new Faker();

    private Reporte reporteDePrueba;

    @BeforeEach
    void setUp() {
        BigDecimal totalVentas = BigDecimal.valueOf(faker.number().randomDouble(2, 10000, 200000));
        Integer totalBoletas = faker.number().numberBetween(1, 100);

        reporteDePrueba = Reporte.builder()
                .idReporte(1L)
                .fechaInicio(LocalDateTime.now().minusDays(7))
                .fechaFin(LocalDateTime.now())
                .fechaGeneracion(LocalDateTime.now())
                .totalVentas(totalVentas)
                .totalBoletas(totalBoletas)
                .datosJson("{}")
                .build();
    }

    @Test
    @DisplayName("Debe retornar el reporte cuando el ID existe")
    void obtenerPorId_DeberiaRetornarReporte_CuandoExiste() {
        when(reporteRepository.findById(1L)).thenReturn(Optional.of(reporteDePrueba));

        ReporteDTO.Response respuesta = reporteService.obtenerPorId(1L);

        assertThat(respuesta.getIdReporte()).isEqualTo(1L);
        assertThat(respuesta.getTotalVentas()).isEqualTo(reporteDePrueba.getTotalVentas());
    }

    @Test
    @DisplayName("Debe listar todos los reportes ordenados por fecha de generación")
    void listarTodos_DeberiaRetornarListaDeReportes() {
        when(reporteRepository.findAllByOrderByFechaGeneracionDesc()).thenReturn(List.of(reporteDePrueba));

        List<ReporteDTO.Response> resultado = reporteService.listarTodos();

        assertThat(resultado).hasSize(1);
        assertThat(resultado.get(0).getTotalBoletas()).isEqualTo(reporteDePrueba.getTotalBoletas());
    }
}
