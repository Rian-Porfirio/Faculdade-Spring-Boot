package hospital.dto.response;

public class MedicoRankingResponse {

    private final Long medicoId;
    private final String nome;
    private final String especialidade;
    private final long totalConsultas;

    public MedicoRankingResponse(Long medicoId, String nome, String especialidade, long totalConsultas) {
        this.medicoId = medicoId;
        this.nome = nome;
        this.especialidade = especialidade;
        this.totalConsultas = totalConsultas;
    }

    public Long getMedicoId() {
        return medicoId;
    }

    public String getNome() {
        return nome;
    }

    public String getEspecialidade() {
        return especialidade;
    }

    public long getTotalConsultas() {
        return totalConsultas;
    }
}
