package hospital.service;

import hospital.dto.request.ConsultaRequest;
import hospital.dto.response.ConsultaResponse;
import hospital.exception.RegistroNaoEncontradoException;
import hospital.model.Consulta;
import hospital.model.Medico;
import hospital.model.Paciente;
import hospital.repository.ConsultaRepository;
import hospital.repository.MedicoRepository;
import hospital.repository.PacienteRepository;
import org.springframework.stereotype.Service;

@Service
public class ConsultaService {

    private final ConsultaRepository consultaRepository;
    private final PacienteRepository pacienteRepository;
    private final MedicoRepository medicoRepository;

    public ConsultaService(ConsultaRepository consultaRepository,
                            PacienteRepository pacienteRepository,
                            MedicoRepository medicoRepository) {
        this.consultaRepository = consultaRepository;
        this.pacienteRepository = pacienteRepository;
        this.medicoRepository = medicoRepository;
    }

    public ConsultaResponse cadastrar(ConsultaRequest requisicao) {
        Paciente paciente = buscarPaciente(requisicao.getPacienteId());
        Medico medico = buscarMedico(requisicao.getMedicoId());
        Consulta consulta = new Consulta(requisicao.getDataConsulta(), requisicao.getObservacoes(), paciente, medico);
        Consulta consultaSalva = consultaRepository.save(consulta);
        return new ConsultaResponse(consultaSalva);
    }

    private Paciente buscarPaciente(Long id) {
        return pacienteRepository.findById(id)
                .orElseThrow(() -> new RegistroNaoEncontradoException("Paciente não encontrado com o id " + id));
    }

    private Medico buscarMedico(Long id) {
        return medicoRepository.findById(id)
                .orElseThrow(() -> new RegistroNaoEncontradoException("Médico não encontrado com o id " + id));
    }
}
