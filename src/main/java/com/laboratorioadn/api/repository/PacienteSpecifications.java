package com.laboratorioadn.api.repository;

import com.laboratorioadn.api.model.Paciente;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;

// Cada metodo regresa un predicado SOLO si el filtro fue realmente enviado.
// Esto evita mandar parametros null directo al JPQL (que en Postgres
// causaba el error "no existe la funcion lower(bytea)" que ya resolvimos
// antes en la busqueda de pacientes).
public class PacienteSpecifications {

    private PacienteSpecifications() {}

    public static Specification<Paciente> activos() {
        return (root, query, cb) -> cb.isTrue(root.get("activo"));
    }

    public static Specification<Paciente> buscarPorTexto(String texto) {
        if (texto == null || texto.isBlank()) return null;
        String patron = "%" + texto.toLowerCase() + "%";
        return (root, query, cb) -> cb.or(
                cb.like(cb.lower(root.get("nombreCompleto")), patron),
                cb.like(cb.lower(root.get("codigo")), patron)
        );
    }

    public static Specification<Paciente> conSexo(String sexo) {
        if (sexo == null || sexo.isBlank()) return null;
        return (root, query, cb) -> cb.equal(root.get("sexo"), sexo);
    }

    public static Specification<Paciente> registradoDesde(LocalDate desde) {
        if (desde == null) return null;
        return (root, query, cb) -> cb.greaterThanOrEqualTo(root.get("fechaRegistro"), desde);
    }

    public static Specification<Paciente> registradoHasta(LocalDate hasta) {
        if (hasta == null) return null;
        return (root, query, cb) -> cb.lessThanOrEqualTo(root.get("fechaRegistro"), hasta);
    }
}