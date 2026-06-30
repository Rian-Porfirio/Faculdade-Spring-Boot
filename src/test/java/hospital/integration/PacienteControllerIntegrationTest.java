package hospital.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import hospital.dto.request.PacienteRequest;
import hospital.model.Paciente;
import hospital.repository.PacienteRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class PacienteControllerIntegrationTest extends IntegrationTestBase {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private PacienteRepository pacienteRepository;

    @BeforeEach
    void limparBaseDeDados() {
        pacienteRepository.deleteAll();
    }

    private PacienteRequest criarRequisicaoValida() {
        PacienteRequest requisicao = new PacienteRequest();
        requisicao.setNome("João Silva");
        requisicao.setCpf("52998224725");
        requisicao.setDataNascimento(LocalDate.of(1985, 4, 12));
        requisicao.setTelefone("(11) 98765-4321");
        return requisicao;
    }

    @Test
    void deveCadastrarPacienteEPersistirNoBanco() throws Exception {
        PacienteRequest requisicao = criarRequisicaoValida();

        mockMvc.perform(post("/api/pacientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requisicao)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.nome").value("João Silva"))
                .andExpect(jsonPath("$.cpf").value("52998224725"));

        assertEquals(1, pacienteRepository.count());
    }

    @Test
    void deveBuscarPacienteCadastrado() throws Exception {
        Paciente paciente = pacienteRepository.save(
                new Paciente("Maria Oliveira", "11144477735", LocalDate.of(1990, 9, 23), "(11) 99876-5432"));

        mockMvc.perform(get("/api/pacientes/{id}", paciente.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(paciente.getId()))
                .andExpect(jsonPath("$.nome").value("Maria Oliveira"));
    }

    @Test
    void deveListarPacientesCadastrados() throws Exception {
        pacienteRepository.save(new Paciente("João Silva", "52998224725", LocalDate.of(1985, 4, 12), "11988887777"));
        pacienteRepository.save(new Paciente("Maria Oliveira", "11144477735", LocalDate.of(1990, 9, 23), "11999998888"));

        mockMvc.perform(get("/api/pacientes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void deveRemoverPacienteCadastrado() throws Exception {
        Paciente paciente = pacienteRepository.save(
                new Paciente("João Silva", "52998224725", LocalDate.of(1985, 4, 12), "11988887777"));

        mockMvc.perform(delete("/api/pacientes/{id}", paciente.getId()))
                .andExpect(status().isNoContent());

        assertEquals(0, pacienteRepository.count());
    }
}
