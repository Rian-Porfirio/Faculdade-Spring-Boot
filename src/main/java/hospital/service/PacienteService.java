package hospital.service;

import hospital.dto.request.PacienteRequest;
import hospital.dto.response.PacienteResponse;
import hospital.exception.RegistroNaoEncontradoException;
import hospital.exception.RegraNegocioException;
import hospital.model.Paciente;
import hospital.repository.PacienteRepository;
import hospital.util.ValidadorCpf;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PacienteService {

    private final PacienteRepository pacienteRepository;

    public PacienteService(PacienteRepository pacienteRepository) {
        this.pacienteRepository = pacienteRepository;
    }

    public PacienteResponse cadastrar(PacienteRequest requisicao) {
        validarCpf(requisicao.getCpf());
        Paciente paciente = new Paciente(
                requisicao.getNome(),
                requisicao.getCpf(),
                requisicao.getDataNascimento(),
                requisicao.getTelefone());
        Paciente pacienteSalvo = pacienteRepository.save(paciente);
        return new PacienteResponse(pacienteSalvo);
    }

    public PacienteResponse buscarPorId(Long id) {
        return new PacienteResponse(buscarEntidadePorId(id));
    }

    public List<PacienteResponse> listarTodos() {
        return pacienteRepository.findAll().stream()
                .map(PacienteResponse::new)
                .toList();
    }

    public void remover(Long id) {
        Paciente paciente = buscarEntidadePorId(id);
        pacienteRepository.delete(paciente);
    }

    private Paciente buscarEntidadePorId(Long id) {
        return pacienteRepository.findById(id)
                .orElseThrow(() -> new RegistroNaoEncontradoException("Paciente não encontrado com o id " + id));
    }

    private void validarCpf(String cpf) {
        if (!ValidadorCpf.isValido(cpf)) {
            throw new RegraNegocioException("O CPF informado é inválido");
        }
        if (pacienteRepository.existsByCpf(cpf)) {
            throw new RegraNegocioException("Já existe um paciente cadastrado com este CPF");
        }
    }
}
