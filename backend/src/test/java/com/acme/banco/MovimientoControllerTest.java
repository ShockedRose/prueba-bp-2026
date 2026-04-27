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
class MovimientoControllerTest extends ControllerApiTestSupport {
  @Test
  void rejectsDebitWhenBalanceIsUnavailable() throws Exception {
    UUID clienteId = createCliente(unique("2202"));
    Long cuentaId = createCuenta(clienteId, unique("CTA"), 0);
    mvc.perform(
            post("/movimientos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    "{\"tipoMovimiento\":\"DEBITO\",\"valor\":10,\"cuentaId\":%d}"
                        .formatted(cuentaId)))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.message").value("Saldo no disponble"));
  }

  @Test
  void rejectsDebitWhenDailyLimitIsExceeded() throws Exception {
    UUID clienteId = createCliente(unique("3303"));
    Long cuentaId = createCuenta(clienteId, unique("CTA"), 2000);
    mvc.perform(
            post("/movimientos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    "{\"tipoMovimiento\":\"DEBITO\",\"valor\":800,\"cuentaId\":%d}"
                        .formatted(cuentaId)))
        .andExpect(status().isCreated());
    mvc.perform(
            post("/movimientos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    "{\"tipoMovimiento\":\"DEBITO\",\"valor\":300,\"cuentaId\":%d}"
                        .formatted(cuentaId)))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.message").value("Cupo diario excedido"));
  }

  @Test
  void createsListsAndFindsMovimiento() throws Exception {
    UUID clienteId = createCliente(unique("4404"));
    Long cuentaId = createCuenta(clienteId, unique("CTA"), 300);
    String body =
        "{\"tipoMovimiento\":\"CREDITO\",\"valor\":125,\"cuentaId\":%d}".formatted(cuentaId);
    MvcResult result =
        mvc.perform(post("/movimientos").contentType(MediaType.APPLICATION_JSON).content(body))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.tipoMovimiento").value("CREDITO"))
            .andExpect(jsonPath("$.saldo").value(425))
            .andReturn();
    Long id = readId(result);

    mvc.perform(get("/movimientos/{id}", id))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(id))
        .andExpect(jsonPath("$.cuentaId").value(cuentaId));

    mvc.perform(get("/movimientos"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[?(@.id == %d)].tipoMovimiento".formatted(id), hasItem("CREDITO")));
  }

  @Test
  void updatesPatchesAndDeletesMovimiento() throws Exception {
    UUID clienteId = createCliente(unique("5505"));
    Long cuentaId = createCuenta(clienteId, unique("CTA"), 400);
    Long id = createMovimiento(cuentaId, "CREDITO", 100);
    String body =
        "{\"tipoMovimiento\":\"CREDITO\",\"valor\":50,\"cuentaId\":%d}".formatted(cuentaId);
    MvcResult updateResult =
        mvc.perform(
                put("/movimientos/{id}", id).contentType(MediaType.APPLICATION_JSON).content(body))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.valor").value(50))
            .andReturn();
    Long updatedId = readId(updateResult);

    MvcResult patchResult =
        mvc.perform(
                patch("/movimientos/{id}", updatedId)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{\"valor\":75}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.valor").value(75))
            .andReturn();
    Long patchedId = readId(patchResult);

    mvc.perform(delete("/movimientos/{id}", patchedId)).andExpect(status().isNoContent());
    mvc.perform(get("/movimientos/{id}", patchedId)).andExpect(status().isNotFound());
  }
}
