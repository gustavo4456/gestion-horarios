package com.gustavo.proyecto_persona.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.gustavo.proyecto_persona.model.Evaluacion;

public interface EvaluacionRepository extends JpaRepository<Evaluacion, Long> {
    // Para la API REST: trae todas las evaluaciones de un usuario ordenadas por fecha más próxima
    List<Evaluacion> findByMateriaUsuarioUsernameOrderByFechaHoraAsc(String username);

    // Para buscar una evaluación verificando que pertenezca al usuario autenticado
    Optional<Evaluacion> findByIdAndMateriaUsuarioUsername(Long id, String username);

    // Para filtrar por materia específica
    List<Evaluacion> findByMateriaIdAndMateriaUsuarioUsernameOrderByFechaHoraAsc(Long materiaId, String username);

    // Para el @Scheduled: trae evaluaciones pendientes de notificar, haciendo JOIN FETCH
    // para evitar LazyInitializationException cuando corra en segundo plano sin sesión HTTP
    @Query("SELECT e FROM Evaluacion e JOIN FETCH e.materia m JOIN FETCH m.usuario u " +
            "WHERE e.completado = false AND e.notificado = false AND u.email IS NOT NULL")
    List<Evaluacion> findPendientesDeNotificacion();
}
