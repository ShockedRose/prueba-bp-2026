package com.acme.banco;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

abstract class ControllerApiTestSupport {
  @Autowired protected MockMvc mvc;

  @Autowired private ObjectMapper objectMapper;

  protected String unique(String prefix) {
    return prefix + "-" + UUID.randomUUID().toString().substring(0, 8);
  }

  protected UUID createCliente(String identificacion) throws Exception {
    String body =
        "{\"nombre\":\"Marianela Montalvo\",\"genero\":\"FEMENINO\",\"edad\":29,\"identificacion\":\"%s\",\"direccion\":\"Amazonas y NNUU\",\"telefono\":\"097548965\",\"contrasena\":\"5678\",\"estado\":true}"
            .formatted(identificacion);
    MvcResult result =
        mvc.perform(post("/clientes").contentType(MediaType.APPLICATION_JSON).content(body))
            .andExpect(status().isCreated())
            .andReturn();
    return readClienteId(result);
  }

  protected Long createCuenta(UUID clienteId, String numeroCuenta, int saldoInicial)
      throws Exception {
    String body =
        "{\"numeroCuenta\":\"%s\",\"tipoCuenta\":\"AHORRO\",\"saldoInicial\":%d,\"estado\":true,\"clienteId\":\"%s\"}"
            .formatted(numeroCuenta, saldoInicial, clienteId);
    MvcResult result =
        mvc.perform(post("/cuentas").contentType(MediaType.APPLICATION_JSON).content(body))
            .andExpect(status().isCreated())
            .andReturn();
    return readId(result);
  }

  protected Long createMovimiento(Long cuentaId, String tipoMovimiento, int valor)
      throws Exception {
    return createMovimiento(cuentaId, tipoMovimiento, valor, null);
  }

  protected Long createMovimiento(Long cuentaId, String tipoMovimiento, int valor, String fecha)
      throws Exception {
    String fechaField = fecha == null ? "" : "\"fecha\":\"%s\",".formatted(fecha);
    String body =
        "{%s\"tipoMovimiento\":\"%s\",\"valor\":%d,\"cuentaId\":%d}"
            .formatted(fechaField, tipoMovimiento, valor, cuentaId);
    MvcResult result =
        mvc.perform(post("/movimientos").contentType(MediaType.APPLICATION_JSON).content(body))
            .andExpect(status().isCreated())
            .andReturn();
    return readId(result);
  }

  protected Long readId(MvcResult result) throws Exception {
    return objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asLong();
  }

  protected UUID readClienteId(MvcResult result) throws Exception {
    return UUID.fromString(
        objectMapper.readTree(result.getResponse().getContentAsString()).get("clienteId").asText());
  }
}
