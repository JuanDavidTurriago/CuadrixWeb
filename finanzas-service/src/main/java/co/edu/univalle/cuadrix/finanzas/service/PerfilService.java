package co.edu.univalle.cuadrix.finanzas.service;

import co.edu.univalle.cuadrix.finanzas.dto.PerfilRequest;
import co.edu.univalle.cuadrix.finanzas.dto.PerfilResponse;

/** Perfil financiero, onboarding y presupuesto sugerido (RF-05, RF-06). */
public interface PerfilService {

    /** 404 si el usuario aún no tiene perfil (el frontend lo lleva al onboarding, RF-05.R2). */
    PerfilResponse obtener(Long usuarioId);

    /** Crea (onboarding) o actualiza el perfil y recalcula el presupuesto global sugerido. */
    PerfilResponse guardar(PerfilRequest request, Long usuarioId);
}
