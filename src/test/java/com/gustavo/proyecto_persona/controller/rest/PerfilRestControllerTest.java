package com.gustavo.proyecto_persona.controller.rest;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gustavo.proyecto_persona.DataProvider;
import com.gustavo.proyecto_persona.dto.rest.PerfilAEditarRDto;
import com.gustavo.proyecto_persona.dto.rest.PerfilAGuardarRDto;
import com.gustavo.proyecto_persona.service.DetalleUsuarioService;
import com.gustavo.proyecto_persona.service.JwtService;
import com.gustavo.proyecto_persona.service.PerfilService;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.MethodArgumentNotValidException;

import java.security.Principal;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;



@WebMvcTest(PerfilRestController.class)
public class PerfilRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private DetalleUsuarioService detalleUsuarioService;

    @MockitoBean
    private PerfilService perfilService;

    @Nested
    class GetPerfilesTests {
        @Test
        @WithMockUser(username = "Gus123")
        public void testGetPerfilesIsOk () throws  Exception {

            when(perfilService.getPersonas("Gus123"))
                    .thenReturn(DataProvider.getPerfilesMockParaFindByUsuarioUsername());

            mockMvc.perform(get("/api/perfil/todos"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$[2].nombreUsuario").value("Gus123"))
                    .andExpect(jsonPath("$.size()").value(3))
                    .andExpect(jsonPath("$[0].id").value(1));
        }

        @Test
        @WithMockUser(username = "Gus123")
        public void testGetPerfilesIsInternalError() throws Exception {
            when(perfilService.getPersonas("Gus123"))
                    .thenThrow(new RuntimeException("Error inesperado al consultar perfiles"));

            mockMvc.perform(get("/api/perfil/todos"))
                    .andExpect(status().isInternalServerError())
                    .andExpect(jsonPath("$.error").value("Error interno del servidor"))
                    .andExpect(jsonPath("$.mensaje").value("Error inesperado al consultar perfiles"));
        }



    }

    @Nested
    class GetPerfilPorIdTests {

        @Test
        @WithMockUser(username = "Gus123")
        public void testGetPerfilPorIdIsInternalError() throws  Exception {
            Long id = 9999L;
            when(perfilService.getPersonaPorId(id, "Gus123"))
                    .thenThrow(new RuntimeException("Error bd."));

            mockMvc.perform(get("/api/perfil/{id}", id))
                    .andExpect(status().isInternalServerError())
                    .andExpect(jsonPath("$.mensaje").value("Error bd."))
                    .andExpect(jsonPath("$.error").value("Error interno del servidor"));
        }

        @Test
        @WithMockUser(username = "Gus123")
        public void testGetPerfilPorIdIsNotFound() throws  Exception {
            Long id = 9999L;
            when(perfilService.getPersonaPorId(id, "Gus123"))
                    .thenThrow(new EntityNotFoundException("No se encontro el perfil."));

            mockMvc.perform(get("/api/perfil/{id}", id))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.mensaje").value("No se encontro el perfil."))
                    .andExpect(jsonPath("$.error").value("No encontrado"));
        }

        @Test
        @WithMockUser(username = "Gus123")
        public void testGetPerfilPorIdIsOk() throws Exception {
            Long id = 99999L;
            when(perfilService.getPersonaPorId(99999L, "Gus123"))
                    .thenReturn(DataProvider.getPerfilMock());

            mockMvc.perform(get("/api/perfil/{id}", id))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(99999L))
                    .andExpect(jsonPath("$.nombrePerfil").value("gustavo f"));

            verify(perfilService, times(1))
                    .getPersonaPorId(id, "Gus123");

        }
    }

    @Nested
    class CrearPerilTests {

        @Test
        @WithMockUser(username = "Gus123")
        public void crearPerfilIsInternalErrorServer() throws  Exception {
            PerfilAGuardarRDto perfilAGuardarRDto = new PerfilAGuardarRDto("Gus123");
            doThrow(new RuntimeException("Error interno en crear perfil."))
                    .when(perfilService).guardarPersonaRest(perfilAGuardarRDto, "Gus123");


            mockMvc.perform(post("/api/perfil/nuevo")
                            .with(csrf())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(perfilAGuardarRDto)))
                    .andExpect(status().isInternalServerError())
                    .andExpect(jsonPath("$.error").value("Error interno del servidor"))
                    .andExpect(jsonPath("$.mensaje").value("Error interno en crear perfil."));
        }

        @Test
        @WithMockUser(username = "Gus123")
        public void crearPerfilIsBadRequest() throws  Exception {
            PerfilAGuardarRDto perfilAGuardarRDto = new PerfilAGuardarRDto("");


            mockMvc.perform(post("/api/perfil/nuevo")
                            .with(csrf())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(perfilAGuardarRDto)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.error").value("Datos inválidos"))
                    .andExpect(jsonPath("$.mensaje").value("El nombre de la persona es obligatorio."));
        }

        @Test
        @WithMockUser(username = "Gus123")
        public void crearPerfilIsOk () throws  Exception {
            PerfilAGuardarRDto perfilAGuardarRDto = new PerfilAGuardarRDto("Universidad");

            mockMvc.perform(post("/api/perfil/nuevo")
                            .with(csrf())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(perfilAGuardarRDto)))
                    .andExpect(status().isOk())
                    .andExpect(content().string("Se creo el Perfil correctamente."));

            verify(perfilService, times(1))
                    .guardarPersonaRest(perfilAGuardarRDto, "Gus123");
        }
    }

    @Nested
    class ActualizarPerfilTests {

        @Test
        @WithMockUser(username = "Gus123")
        public void actualizarPerfilIsOk() throws Exception  {
            PerfilAEditarRDto perfilAEditarRDto = new PerfilAEditarRDto(1L, "Universidad Editado");

            mockMvc.perform(patch("/api/perfil/actualizar")
                            .with(csrf())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(perfilAEditarRDto)))
                    .andExpect(status().isOk())
                    .andExpect(content().string("Se actualizar los datos del perfil."));

            verify(perfilService, times(1))
                    .actualizarPersonaRest(perfilAEditarRDto, "Gus123");
        }

        @Test
        @WithMockUser(username = "Gus123")
        public void actualizarPerfilIsBadRequest() throws Exception {
            PerfilAEditarRDto perfilAEditarRDto = new PerfilAEditarRDto(null, "");

            mockMvc.perform(patch("/api/perfil/actualizar")
                            .with(csrf())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(perfilAEditarRDto)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.error").value("Datos inválidos"))
                    .andExpect(jsonPath("$.mensaje").isNotEmpty());

            verifyNoInteractions(perfilService);
        }

        @Test
        @WithMockUser(username = "Gus123")
        public void actualizarPerfilIsNotFound() throws Exception {
            PerfilAEditarRDto perfilAEditarRDto = new PerfilAEditarRDto(9999L, "Universidad Editado");

            doThrow(new EntityNotFoundException("No se encontro el perfil."))
                    .when(perfilService).actualizarPersonaRest(perfilAEditarRDto, "Gus123");

            mockMvc.perform(patch("/api/perfil/actualizar")
                            .with(csrf())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(perfilAEditarRDto)))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.error").value("No encontrado"))
                    .andExpect(jsonPath("$.mensaje").value("No se encontro el perfil."));
        }

        @Test
        @WithMockUser(username = "Gus123")
        public void actualizarPerfilIsInternalErrorServer() throws Exception {
            PerfilAEditarRDto perfilAEditarRDto = new PerfilAEditarRDto(1L, "Universidad Editado");

            doThrow(new RuntimeException("Error interno al actualizar perfil."))
                    .when(perfilService).actualizarPersonaRest(perfilAEditarRDto, "Gus123");

            mockMvc.perform(patch("/api/perfil/actualizar")
                            .with(csrf())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(perfilAEditarRDto)))
                    .andExpect(status().isInternalServerError())
                    .andExpect(jsonPath("$.error").value("Error interno del servidor"))
                    .andExpect(jsonPath("$.mensaje").value("Error interno al actualizar perfil."));
        }
    }

    @Nested
    class BorrarPerfilTests {

        @Test
        @WithMockUser(username = "Gus123")
        public void borrarPerfilIsOk() throws Exception {
            Long id = 1L;

            mockMvc.perform(delete("/api/perfil/borrar/{id}", id)
                            .with(csrf()))
                    .andExpect(status().isOk())
                    .andExpect(content().string("Se elimino un perfil."));

            verify(perfilService, times(1))
                    .borrarPersona(id, "Gus123");
        }

        @Test
        @WithMockUser(username = "Gus123")
        public void borrarPerfilIsNotFound() throws Exception {
            Long id = 9999L;

            doThrow(new EntityNotFoundException("No se encontro el perfil."))
                    .when(perfilService).borrarPersona(id, "Gus123");

            mockMvc.perform(delete("/api/perfil/borrar/{id}", id)
                            .with(csrf()))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.error").value("No encontrado"))
                    .andExpect(jsonPath("$.mensaje").value("No se encontro el perfil."));
        }

        @Test
        @WithMockUser(username = "Gus123")
        public void borrarPerfilIsInternalErrorServer() throws Exception {
            Long id = 1L;

            doThrow(new RuntimeException("Error interno al borrar perfil."))
                    .when(perfilService).borrarPersona(id, "Gus123");

            mockMvc.perform(delete("/api/perfil/borrar/{id}", id)
                            .with(csrf()))
                    .andExpect(status().isInternalServerError())
                    .andExpect(jsonPath("$.error").value("Error interno del servidor"))
                    .andExpect(jsonPath("$.mensaje").value("Error interno al borrar perfil."));
        }
    }

}
