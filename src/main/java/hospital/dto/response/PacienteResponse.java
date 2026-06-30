package hospital.dto.response;

import hospital.model.Paciente;

import java.time.LocalDate;

public class PacienteResponse {

    private final Long id;
    private final String nome;
    private final String cpf;
    private final LocalDate dataNascimento;
    private final String telefone;

    public PacienteResponse(Paciente paciente) {
        this.id = paciente.getId();
        this.nome = paciente.getNome();
        this.cpf = paciente.getCpf();
        this.dataNascimento = paciente.getDataNascimento();
        this.telefone = paciente.getTelefone();
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getCpf() {
        return cpf;
    }

    public LocalDate getDataNascimento() {
        return dataNascimento;
    }

    public String getTelefone() {
        return telefone;
    }
}
