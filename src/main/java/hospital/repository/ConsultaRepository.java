package hospital.repository;

import hospital.model.Consulta;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ConsultaRepository extends JpaRepository<Consulta, Long> {

    long countByMedicoId(Long medicoId);
}
