// Habilitación individual: el uso de IA está prohibido por las reglas del curso.
package co.edu.cue.cinecue.web;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class VentaApiTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void consultaUnaFuncionQueExiste() throws Exception {
        mockMvc.perform(get("/api/funciones/F-101"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pelicula").value("El último faro"))
                .andExpect(jsonPath("$.sala").value("3D"))
                .andExpect(jsonPath("$.fecha").value("2026-12-16"))
                .andExpect(jsonPath("$.sillasDisponibles").value(40));
    }
}
