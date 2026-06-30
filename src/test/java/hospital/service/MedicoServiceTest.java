package hospital.service;

import hospital.dto.request.MedicoRequest;
import hospital.dto.response.MedicoRankingResponse;
import hospital.dto.response.MedicoResponse;
import hospital.exception.RegraNegocioException;
import hospital.model.Medico;
import hospital.repository.ConsultaRepository;
import hospital.repository.MedicoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MedicoServiceTest {

    @Mock
    private MedicoRepository medicoRepository;

    @Mock
    private ConsultaRepository consultaRepository;

    @InjectMocks
    private MedicoService medicoService;

    @Test
    void deveCadastrarMedicoComSucesso() {
        MedicoRequest requisicao = new MedicoRequest();
        requisicao.setNome("Carlos Andrade");
        requisicao.setCrm("CRM-SP-100345");
        requisicao.setEspecialidade("Cardiologia");

        Medico medicoSalvo = new Medico(requisicao.getNome(), requisicao.getCrm(), requisicao.getEspecialidade());
        medicoSalvo.setId(1L);

        when(medicoRepository.existsByCrm(requisicao.getCrm())).thenReturn(false);
        when(medicoRepository.save(any(Medico.class))).thenReturn(medicoSalvo);

        MedicoResponse resposta = medicoService.cadastrar(requisicao);

        assertEquals(1L, resposta.getId());
        assertEquals("Cardiologia", resposta.getEspecialidade());
        verify(medicoRepository, times(1)).save(any(Medico.class));
    }

    @Test
    void deveLancarExcecaoAoCadastrarMedicoComCrmDuplicado() {
        MedicoRequest requisicao = new MedicoRequest();
        requisicao.setNome("Beatriz Lima");
        requisicao.setCrm("CRM-SP-100872");
        requisicao.setEspecialidade("Ortopedia");

        when(medicoRepository.existsByCrm(requisicao.getCrm())).thenReturn(true);

        assertThrows(RegraNegocioException.class, () -> medicoService.cadastrar(requisicao));
        verify(medicoRepository, never()).save(any(Medico.class));
    }

    @Test
    void deveOrdenarRankingDeMedicosPorTotalDeConsultasDecrescente() {
        Medico medicoA = new Medico("Carlos Andrade", "CRM-SP-100345", "Cardiologia");
        medicoA.setId(1L);
        Medico medicoB = new Medico("Beatriz Lima", "CRM-SP-100872", "Ortopedia");
        medicoB.setId(2L);

        when(medicoRepository.findAll()).thenReturn(List.of(medicoA, medicoB));
        when(consultaRepository.countByMedicoId(1L)).thenReturn(2L);
        when(consultaRepository.countByMedicoId(2L)).thenReturn(5L);

        List<MedicoRankingResponse> ranking = medicoService.buscarRankingPorConsultas();

        assertEquals(2L, ranking.get(0).getMedicoId());
        assertEquals(5L, ranking.get(0).getTotalConsultas());
        assertEquals(1L, ranking.get(1).getMedicoId());
    }
}
