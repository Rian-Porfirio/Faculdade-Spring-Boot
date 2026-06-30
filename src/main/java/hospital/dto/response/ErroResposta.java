package hospital.dto.response;

import java.time.LocalDateTime;
import java.util.Map;

public class ErroResposta {

    private final LocalDateTime momento;
    private final int status;
    private final String erro;
    private final String mensagem;
    private final Map<String, String> campos;

    public ErroResposta(int status, String erro, String mensagem) {
        this(status, erro, mensagem, null);
    }

    public ErroResposta(int status, String erro, String mensagem, Map<String, String> campos) {
        this.momento = LocalDateTime.now();
        this.status = status;
        this.erro = erro;
        this.mensagem = mensagem;
        this.campos = campos;
    }

    public LocalDateTime getMomento() {
        return momento;
    }

    public int getStatus() {
        return status;
    }

    public String getErro() {
        return erro;
    }

    public String getMensagem() {
        return mensagem;
    }

    public Map<String, String> getCampos() {
        return campos;
    }
}
