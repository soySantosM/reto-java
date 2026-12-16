package com.banco.controller;

import com.banco.dto.ClienteRequest;
import com.banco.dto.ClienteResponse;
import com.banco.exception.ResourceNotFoundException;
import com.banco.service.ClienteService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ClienteController.class)
class ClienteControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ClienteService clienteService;

    @Test
    void crearCliente_devuelve201ConElClienteCreado() throws Exception {
        ClienteRequest request = new ClienteRequest("Jose Lema", "Masculino", 35, "1710000001",
                "Otavalo sn y principal", "098254785", "jose.lema", "1234", true);
        ClienteResponse response = new ClienteResponse(1L, "Jose Lema", "Masculino", 35, "1710000001",
                "Otavalo sn y principal", "098254785", "jose.lema", true);
        when(clienteService.crear(any(ClienteRequest.class))).thenReturn(response);

        mockMvc.perform(post("/clientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nombre").value("Jose Lema"))
                .andExpect(jsonPath("$.clienteId").value("jose.lema"))
                .andExpect(jsonPath("$.contrasena").doesNotExist());
    }

    @Test
    void crearCliente_conDatosInvalidos_devuelve400() throws Exception {
        // nombre vacío y sin identificación
        String body = "{\"nombre\":\"\",\"genero\":\"Masculino\",\"edad\":30,"
                + "\"direccion\":\"X\",\"telefono\":\"1\",\"clienteId\":\"a\",\"contrasena\":\"1\"}";

        mockMvc.perform(post("/clientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Datos de entrada inválidos"))
                .andExpect(jsonPath("$.detalles").isArray());
    }

    @Test
    void obtenerCliente_inexistente_devuelve404() throws Exception {
        when(clienteService.obtener(99L)).thenThrow(new ResourceNotFoundException("Cliente no encontrado con id 99"));

        mockMvc.perform(get("/clientes/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Cliente no encontrado con id 99"));
    }
}
