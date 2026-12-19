package com.gustavo.proyecto_persona.model;

import java.time.LocalDateTime;

import com.gustavo.proyecto_persona.enums.TipoEvaluacion;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString(exclude = { "materia" })
public class Evaluacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El título de la evaluación o entrega es obligatorio.")
    @Column(nullable = false, length = 150)
    private String titulo; // Ej: "Primer Parcial", "Entrega TP N°2"

    @Column(length = 500)
    private String descripcion; // Ej: "Unidades 1 a 4 - Aula 205"

    @NotNull(message = "El tipo de evaluación es obligatorio.")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoEvaluacion tipo;

    @NotNull(message = "La fecha y hora son obligatorias.")
    @Column(nullable = false)
    private LocalDateTime fechaHora;

    @NotNull(message = "Los días de anticipación son obligatorios.")
    @Min(value = 0, message = "Los días de anticipación no pueden ser negativos.")
    @Column(nullable = false)
    private Integer diasAnticipacion = 2; // Por defecto avisa 2 días antes

    @Column(nullable = false)
    private boolean completado = false; // Si el alumno ya rindió o entregó el TP

    @Column(nullable = false)
    private boolean notificado = false; // Evita enviar correos duplicados

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "materia_id", nullable = false)
    @NotNull(message = "La materia es obligatoria.")
    private Materia materia;
}
