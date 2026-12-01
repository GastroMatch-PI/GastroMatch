package com.gastromatch.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.gastromatch.entity.Restaurante;

public interface RestauranteRepository
        extends JpaRepository<Restaurante, Integer>, JpaSpecificationExecutor<Restaurante> {

    boolean existsByCnpj(String cnpj);

    @EntityGraph(attributePaths = {"profissional"})
    Optional<Restaurante> findByProfissionalId(Integer idProfissional);

    /** Imagens cadastradas para os restaurantes, priorizando capa e depois a galeria. */
    @Query(value = """
            select ri.restaurante_id, ri.url
            from restaurante_imagem ri
            where ri.restaurante_id in (:ids)
              and lower(ri.tipo) in ('capa', 'galeria')
            order by ri.restaurante_id,
                     case when lower(ri.tipo) = 'capa' then 0 else 1 end,
                     ri.ordem nulls last,
                     ri.id
            """, nativeQuery = true)
    List<Object[]> buscarImagensOrdenadas(@Param("ids") List<Integer> ids);
}
