package hospital.service;

import hospital.dto.request.PacienteRequest;
import hospital.dto.response.PacienteResponse;
import hospital.exception.RegistroNaoEncontradoException;
import hospital.exception.RegraNegocioException;
import hospital.model.Paciente;
import hospital.repository.PacienteRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PacienteServiceTest {

    @Mock
    private PacienteRepository pacienteRepository;

    @InjectMocks
    private PacienteService pacienteService;

    private PacienteRequest criarRequisicaoValida() {
        PacienteRequest requisicao = new PacienteRequest();
        requisicao.setNome("João Silva");
        requisicao.setCpf("52998224725");
        requisicao.setDataNascimento(LocalDate.of(1990, 1, 1));
        requisicao.setTelefone("(11) 99999-0000");
        return requisicao;
    }

    @Test
    void deveCadastrarPacienteComSucesso() {
        PacienteRequest requisicao = criarRequisicaoValida();
        Paciente pacienteSalvo = new Paciente(requisicao.getNome(), requisicao.getCpf(),
                requisicao.getDataNascimento(), requisicao.getTelefone());
        pacienteSalvo.setId(1L);

        when(pacienteRepository.existsByCpf(requisicao.getCpf())).thenReturn(false);
        when(pacienteRepository.save(any(Paciente.class))).thenReturn(pacienteSalvo);

        PacienteResponse resposta = pacienteService.cadastrar(requisicao);

        assertEquals(1L, resposta.getId());
        assertEquals("João Silva", resposta.getNome());
        verify(pacienteRepository, times(1)).save(any(Paciente.class));
    }

    @Test
    void deveLancarExcecaoAoCadastrarPacienteComCpfDuplicado() {
        PacienteRequest requisicao = criarRequisicaoValida();
        when(pacienteRepository.existsByCpf(requisicao.getCpf())).thenReturn(true);

        assertThrows(RegraNegocioException.class, () -> pacienteService.cadastrar(requisicao));
        verify(pacienteRepository, never()).save(any(Paciente.class));
    }

    @Test
    void deveLancarExcecaoAoCadastrarPacienteComCpfInvalido() {
        PacienteRequest requisicao = criarRequisicaoValida();
        requisicao.setCpf("11111111111");

        assertThrows(RegraNegocioException.class, () -> pacienteService.cadastrar(requisicao));
        verify(pacienteRepository, never()).existsByCpf(anyString());
        verify(pacienteRepository, never()).save(any(Paciente.class));
    }

    @Test
    void deveBuscarPacientePorId() {
        Paciente paciente = new Paciente("Maria Oliveira", "11144477735", LocalDate.of(1992, 5, 10), "11988887777");
        paciente.setId(2L);
        when(pacienteRepository.findById(2L)).thenReturn(Optional.of(paciente));

        PacienteResponse resposta = pacienteService.buscarPorId(2L);

        assertEquals("Maria Oliveira", resposta.getNome());
    }

    @Test
    void deveLancarExcecaoQuandoPacienteNaoExiste() {
        when(pacienteRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RegistroNaoEncontradoException.class, () -> pacienteService.buscarPorId(99L));
    }

    @Test
    void deveRemoverPacienteComSucesso() {
        Paciente paciente = new Paciente("João Silva", "52998224725", LocalDate.of(1990, 1, 1), "11999990000");
        paciente.setId(3L);
        when(pacienteRepository.findById(3L)).thenReturn(Optional.of(paciente));

        pacienteService.remover(3L);

        verify(pacienteRepository, times(1)).delete(paciente);
    }

    @Test
    void deveLancarExcecaoAoRemoverPacienteInexistente() {
        when(pacienteRepository.findById(50L)).thenReturn(Optional.empty());

        assertThrows(RegistroNaoEncontradoException.class, () -> pacienteService.remover(50L));
        verify(pacienteRepository, never()).delete(any(Paciente.class));
    }

    @Test
    void deveListarTodosOsPacientes() {
        Paciente paciente = new Paciente("João Silva", "52998224725", LocalDate.of(1990, 1, 1), "11999990000");
        paciente.setId(1L);
        when(pacienteRepository.findAll()).thenReturn(List.of(paciente));

        List<PacienteResponse> resposta = pacienteService.listarTodos();

        assertEquals(1, resposta.size());
    }
}
