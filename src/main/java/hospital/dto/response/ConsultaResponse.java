package hospital.dto.response;

import hospital.model.Consulta;

import java.time.LocalDateTime;

public class ConsultaResponse {

    private final Long id;
    private final LocalDateTime dataConsulta;
    private final String observacoes;
    private final String nomePaciente;
    private final String nomeMedico;

    public ConsultaResponse(Consulta consulta) {
        this.id = consulta.getId();
        this.dataConsulta = consulta.getDataConsulta();
        this.observacoes = consulta.getObservacoes();
        this.nomePaciente = consulta.getPaciente().getNome();
        this.nomeMedico = consulta.getMedico().getNome();
    }

    public Long getId() {
        return id;
    }

    public LocalDateTime getDataConsulta() {
        return dataConsulta;
    }

    public String getObservacoes() {
        return observacoes;
    }

    public String getNomePaciente() {
        return nomePaciente;
    }

    public String getNomeMedico() {
        return nomeMedico;
    }
}
