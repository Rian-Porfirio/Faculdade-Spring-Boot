package hospital.runner;

import hospital.model.Medico;
import hospital.model.Paciente;
import hospital.repository.MedicoRepository;
import hospital.repository.PacienteRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Component
public class CargaInicialRunner implements CommandLineRunner {

    private final MedicoRepository medicoRepository;
    private final PacienteRepository pacienteRepository;

    public CargaInicialRunner(MedicoRepository medicoRepository, PacienteRepository pacienteRepository) {
        this.medicoRepository = medicoRepository;
        this.pacienteRepository = pacienteRepository;
    }

    @Override
    public void run(String... args) {
        cadastrarMedicosIniciais();
        cadastrarPacientesIniciais();
    }

    private void cadastrarMedicosIniciais() {
        if (medicoRepository.count() > 0) {
            return;
        }
        medicoRepository.saveAll(List.of(
                new Medico("Carlos Andrade", "CRM-SP-100345", "Cardiologia"),
                new Medico("Beatriz Lima", "CRM-SP-100872", "Ortopedia")));
    }

    private void cadastrarPacientesIniciais() {
        if (pacienteRepository.count() > 0) {
            return;
        }
        pacienteRepository.saveAll(List.of(
                new Paciente("João Silva", "52998224725", LocalDate.of(1985, 4, 12), "(11) 98765-4321"),
                new Paciente("Maria Oliveira", "11144477735", LocalDate.of(1990, 9, 23), "(11) 99876-5432")));
    }
}
