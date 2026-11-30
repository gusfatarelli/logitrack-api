package br.com.fatarelli.logitrack.carga;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface CargaRepository extends JpaRepository<Carga, Long> {

    Optional<Carga> findByCodigo(String codigo);

    // transportadora chega como "" quando não foi filtrada (o service cuida disso),
    // assim o LIKE '%%' traz tudo e evita problema de tipo nulo no Postgres
    @Query("""
            select c from Carga c
            where (:status is null or c.status = :status)
              and lower(c.transportadora) like lower(concat('%', :transportadora, '%'))
            """)
    Page<Carga> buscar(@Param("status") StatusCarga status,
                       @Param("transportadora") String transportadora,
                       Pageable pageable);

    List<Carga> findByPrevisaoEntregaBetween(LocalDate inicio, LocalDate fim);

    @Query("select coalesce(max(c.id), 0) from Carga c")
    long maiorId();
}
