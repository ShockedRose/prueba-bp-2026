package com.acme.banco;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.blankOrNullString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
class ReportControllerTest extends ControllerApiTestSupport {
  @Test
  void returnsJsonReportWithMovements() throws Exception {
    UUID clienteId = createCliente(unique("6101"));
    Long cuentaId = createCuenta(clienteId, unique("CTA"), 500);
    createMovimiento(cuentaId, "CREDITO", 100, "2026-04-20T10:00:00");
    createMovimiento(cuentaId, "DEBITO", 25, "2026-04-20T11:00:00");

    mvc.perform(
            get("/reportes")
                .param("clienteId", clienteId.toString())
                .param("fechaInicio", "2026-04-20")
                .param("fechaFin", "2026-04-20"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.clienteId").value(clienteId.toString()))
        .andExpect(jsonPath("$.cliente").value("Marianela Montalvo"))
        .andExpect(jsonPath("$.totalCreditos").value(100))
        .andExpect(jsonPath("$.totalDebitos").value(25))
        .andExpect(jsonPath("$.movimientos.length()").value(2))
        .andExpect(jsonPath("$.movimientos[0].saldoInicial").value(500))
        .andExpect(jsonPath("$.movimientos[1].saldoInicial").value(600))
        .andExpect(jsonPath("$.pdfBase64", not(blankOrNullString())));
  }

  @Test
  void returnsPdfReport() throws Exception {
    UUID clienteId = createCliente(unique("6201"));
    String numeroCuenta = unique("CTA");
    Long cuentaId = createCuenta(clienteId, numeroCuenta, 300);
    createMovimiento(cuentaId, "CREDITO", 50, "2026-04-21T10:00:00");

    MvcResult result =
        mvc.perform(
                get("/reportes/pdf")
                    .param("clienteId", clienteId.toString())
                    .param("fechaInicio", "2026-04-21")
                    .param("fechaFin", "2026-04-21"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_PDF))
            .andExpect(
                header()
                    .string(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=estado-cuenta-%s-AHORRO.pdf".formatted(numeroCuenta)))
            .andReturn();

    assertThat(result.getResponse().getContentAsByteArray())
        .startsWith("%PDF".getBytes(java.nio.charset.StandardCharsets.ISO_8859_1));
  }
}
