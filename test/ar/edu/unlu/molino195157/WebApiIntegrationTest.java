package ar.edu.unlu.molino195157;

import ar.edu.unlu.molino195157.Web.MolinoWebApplication;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(classes = MolinoWebApplication.class)
@AutoConfigureMockMvc
class WebApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void healthEndpointRespondeOk() throws Exception {
        mockMvc.perform(get("/api/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ok"))
                .andExpect(jsonPath("$.service").value("GameMolino API"));
    }

    @Test
    void salaContraBotRespondeAutomaticamenteAlTurnoHumano() throws Exception {
        MvcResult crearRes = mockMvc.perform(post("/api/salas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"alias\":\"Salvador\",\"modo\":\"BOT_INTERMEDIO\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.miBando").value("BLANCAS"))
                .andExpect(jsonPath("$.estado.fase").value("PRIMERA_FASE"))
                .andExpect(jsonPath("$.estado.esperandoOponente").value(false))
                .andReturn();

        JsonNode json = objectMapper.readTree(crearRes.getResponse().getContentAsString());
        String codigo = json.get("codigo").asText();
        String token = json.get("token").asText();

        mockMvc.perform(post("/api/salas/" + codigo + "/ingresar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"token\":\"" + token + "\",\"posicion\":\"A1\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tablero.A1").value("BLANCAS"))
                .andExpect(jsonPath("$.porColocarBlancas").value(8))
                .andExpect(jsonPath("$.porColocarNegras").value(8))
                .andExpect(jsonPath("$.turno").value("Salvador"));
    }

    @Test
    void flujoPvpCompletoConUnionJugadasRendicionYRevancha() throws Exception {
        MvcResult resP1 = mockMvc.perform(post("/api/salas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"alias\":\"Ana\",\"modo\":\"PVP\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.estado.esperandoOponente").value(true))
                .andExpect(jsonPath("$.estado.fase").value("SIN_COMENZAR"))
                .andReturn();

        JsonNode p1 = objectMapper.readTree(resP1.getResponse().getContentAsString());
        String codigo = p1.get("codigo").asText();
        String tokenAna = p1.get("token").asText();

        MvcResult resP2 = mockMvc.perform(post("/api/salas/" + codigo + "/unirse")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"alias\":\"Luis\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.miBando").value("NEGRAS"))
                .andExpect(jsonPath("$.estado.esperandoOponente").value(false))
                .andExpect(jsonPath("$.estado.fase").value("PRIMERA_FASE"))
                .andExpect(jsonPath("$.estado.turno").value("Ana"))
                .andReturn();

        String tokenLuis = objectMapper.readTree(resP2.getResponse().getContentAsString()).get("token").asText();

        mockMvc.perform(post("/api/salas/" + codigo + "/ingresar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"token\":\"" + tokenAna + "\",\"posicion\":\"A1\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tablero.A1").value("BLANCAS"))
                .andExpect(jsonPath("$.turno").value("Luis"));

        // Token inválido debe rechazar con HTTP 400
        mockMvc.perform(post("/api/salas/" + codigo + "/ingresar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"token\":\"token-invalido\",\"posicion\":\"G1\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error", not(emptyString())));

        mockMvc.perform(post("/api/salas/" + codigo + "/ingresar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"token\":\"" + tokenLuis + "\",\"posicion\":\"G1\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tablero.G1").value("NEGRAS"));

        mockMvc.perform(post("/api/salas/" + codigo + "/rendirse")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"token\":\"" + tokenAna + "\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fase").value("FINALIZADO"))
                .andExpect(jsonPath("$.ganador").value("Luis"));

        mockMvc.perform(post("/api/salas/" + codigo + "/revancha")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"token\":\"" + tokenLuis + "\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fase").value("PRIMERA_FASE"))
                .andExpect(jsonPath("$.ganador").value(nullValue()))
                .andExpect(jsonPath("$.tablero", aMapWithSize(0)));
    }
}
