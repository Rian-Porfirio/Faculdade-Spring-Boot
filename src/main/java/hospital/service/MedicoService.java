package hospital.service;

import hospital.dto.request.MedicoRequest;
import hospital.dto.response.MedicoRankingResponse;
import hospital.dto.response.MedicoResponse;
import hospital.exception.RegraNegocioException;
import hospital.model.Medico;
import hospital.repository.ConsultaRepository;
import hospital.repository.MedicoRepository;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;

@Service
public class MedicoService {

    private final MedicoRepository medicoRepository;
    private final ConsultaRepository consultaRepository;

    public MedicoService(MedicoRepository medicoRepository, ConsultaRepository consultaRepository) {
        this.medicoRepository = medicoRepository;
        this.consultaRepository = consultaRepository;
    }

    public MedicoResponse cadastrar(MedicoRequest requisicao) {
        validarCrmDisponivel(requisicao.getCrm());
        Medico medico = new Medico(requisicao.getNome(), requisicao.getCrm(), requisicao.getEspecialidade());
        Medico medicoSalvo = medicoRepository.save(medico);
        return new MedicoResponse(medicoSalvo);
    }

    public List<MedicoResponse> listarTodos() {
        return medicoRepository.findAll().stream()
                .map(MedicoResponse::new)
                .toList();
    }

    public List<MedicoRankingResponse> buscarRankingPorConsultas() {
        return medicoRepository.findAll().stream()
                .map(this::montarRanking)
                .sorted(Comparator.comparingLong(MedicoRankingResponse::getTotalConsultas).reversed())
                .toList();
    }

    private MedicoRankingResponse montarRanking(Medico medico) {
        long totalConsultas = consultaRepository.countByMedicoId(medico.getId());
        return new MedicoRankingResponse(medico.getId(), medico.getNome(), medico.getEspecialidade(), totalConsultas);
    }

    private void validarCrmDisponivel(String crm) {
        if (medicoRepository.existsByCrm(crm)) {
            throw new RegraNegocioException("Já existe um médico cadastrado com este CRM");
        }
    }
}
