package com.acme.banco;

import static org.hamcrest.Matchers.blankOrNullString;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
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
class ClienteControllerTest extends ControllerApiTestSupport {
  @Test
  void createsListsAndFindsCliente() throws Exception {
    String identificacion = unique("1101");
    String body =
        "{\"nombre\":\"Jose Lema\",\"genero\":\"MASCULINO\",\"edad\":32,\"identificacion\":\"%s\",\"direccion\":\"Otavalo sn y principal\",\"telefono\":\"098254785\",\"contrasena\":\"1234\",\"estado\":true}"
            .formatted(identificacion);
    MvcResult result =
        mvc.perform(post("/clientes").contentType(MediaType.APPLICATION_JSON).content(body))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.clienteId", not(blankOrNullString())))
            .andReturn();
    UUID clienteId = readClienteId(result);

    mvc.perform(get("/clientes/{clienteId}", clienteId))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.clienteId").value(clienteId.toString()))
        .andExpect(jsonPath("$.nombre").value("Jose Lema"));

    mvc.perform(get("/clientes"))
        .andExpect(status().isOk())
        .andExpect(
            jsonPath(
                "$[?(@.clienteId == '%s')].nombre".formatted(clienteId), hasItem("Jose Lema")));
  }

  @Test
  void updatesPatchesAndDeletesCliente() throws Exception {
    UUID clienteId = createCliente(unique("2201"));
    String body =
        "{\"nombre\":\"Jose Actualizado\",\"genero\":\"MASCULINO\",\"edad\":33,\"identificacion\":\"%s\",\"direccion\":\"Quito y Amazonas\",\"telefono\":\"099999999\",\"contrasena\":\"abcd\",\"estado\":true}"
            .formatted(unique("2202"));

    mvc.perform(
            put("/clientes/{clienteId}", clienteId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.nombre").value("Jose Actualizado"));

    mvc.perform(
            patch("/clientes/{clienteId}", clienteId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"telefono\":\"098000111\",\"estado\":false}"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.telefono").value("098000111"))
        .andExpect(jsonPath("$.estado").value(false));

    mvc.perform(delete("/clientes/{clienteId}", clienteId)).andExpect(status().isNoContent());
    mvc.perform(get("/clientes/{clienteId}", clienteId)).andExpect(status().isNotFound());
  }
}
