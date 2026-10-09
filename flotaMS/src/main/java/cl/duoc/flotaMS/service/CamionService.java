package cl.duoc.flotaMS.service;

import cl.duoc.flotaMS.model.Camion;
import cl.duoc.flotaMS.repository.CamionRepository;
import org.springframework.stereotype.Service;
import java.util.Locale;
import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@Service
public class CamionService {

    private final CamionRepository camionRepository;

    public CamionService(CamionRepository camionRepository) {
        this.camionRepository = camionRepository;
    }

    public List<Camion> listarCamiones() {
        return camionRepository.findAll();
    }
    public Camion registrarCamion(Camion camion) {

    if (camion.getIdCamion() != null) {
        throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "No debes enviar un ID al registrar un camión");
    }

    if (camion.getPatente() == null || camion.getPatente().isBlank()) {
        throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "La patente es obligatoria");
    }

    String patente = camion.getPatente().trim().toUpperCase(Locale.ROOT);
    camion.setPatente(patente);

    if (camion.getCapacidad() == null
            || !Double.isFinite(camion.getCapacidad())
            || camion.getCapacidad() <= 0) {
        throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "La capacidad debe ser un número mayor que cero");
    }

    if (camion.getEstado() == null
            || !Set.of("DISPONIBLE", "EN_RUTA", "EN_MANTENCION")
                    .contains(camion.getEstado())) {
        throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "El estado debe ser DISPONIBLE, EN_RUTA o EN_MANTENCION");
    }

    if (camionRepository.existsByPatente(patente)) {
        throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Ya existe un camión con esa patente");
    }

    return camionRepository.save(camion);
    }





}