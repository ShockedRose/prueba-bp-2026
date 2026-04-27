package com.acme.banco;

import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
class CuentaControllerTest extends ControllerApiTestSupport {
  @Test
  void createsListsAndFindsCuenta() throws Exception {
    UUID clienteId = createCliente(unique("3101"));
    String numeroCuenta = unique("CTA");
    String body =
        "{\"numeroCuenta\":\"%s\",\"tipoCuenta\":\"AHORRO\",\"saldoInicial\":500,\"estado\":true,\"clienteId\":\"%s\"}"
            .formatted(numeroCuenta, clienteId);
    MvcResult result =
        mvc.perform(post("/cuentas").contentType(MediaType.APPLICATION_JSON).content(body))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.numeroCuenta").value(numeroCuenta))
            .andExpect(jsonPath("$.clienteId").value(clienteId.toString()))
            .andReturn();
    Long id = readId(result);

    mvc.perform(get("/cuentas/{id}", id))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(id))
        .andExpect(jsonPath("$.numeroCuenta").value(numeroCuenta));

    mvc.perform(get("/cuentas"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[?(@.id == %d)].numeroCuenta".formatted(id), hasItem(numeroCuenta)));
  }

  @Test
  void updatesPatchesAndDeletesCuenta() throws Exception {
    UUID clienteId = createCliente(unique("3201"));
    Long id = createCuenta(clienteId, unique("CTA"), 700);
    String updatedNumeroCuenta = unique("CTA");
    String body =
        "{\"numeroCuenta\":\"%s\",\"tipoCuenta\":\"CORRIENTE\",\"saldoInicial\":750,\"estado\":true,\"clienteId\":\"%s\"}"
            .formatted(updatedNumeroCuenta, clienteId);

    mvc.perform(put("/cuentas/{id}", id).contentType(MediaType.APPLICATION_JSON).content(body))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.numeroCuenta").value(updatedNumeroCuenta))
        .andExpect(jsonPath("$.tipoCuenta").value("CORRIENTE"));

    mvc.perform(
            patch("/cuentas/{id}", id)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"saldoInicial\":800,\"estado\":false}"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.saldoInicial").value(800))
        .andExpect(jsonPath("$.estado").value(false));

    mvc.perform(delete("/cuentas/{id}", id)).andExpect(status().isNoContent());
    mvc.perform(get("/cuentas/{id}", id)).andExpect(status().isNotFound());
  }
}
