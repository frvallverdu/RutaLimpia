package cl.duoc.solicitudesMS.service;

import cl.duoc.solicitudesMS.dto.CrearSolicitudDTO;
import cl.duoc.solicitudesMS.dto.SolicitudCreadaDTO;
import cl.duoc.solicitudesMS.model.EstadoSolicitud;
import cl.duoc.solicitudesMS.model.SolicitudRetiro;
import cl.duoc.solicitudesMS.repository.SolicitudRetiroRepository;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class SolicitudRetiroService {

    private final SolicitudRetiroRepository repository;

    public SolicitudRetiroService(SolicitudRetiroRepository repository) {
        this.repository = repository;
    }

    public SolicitudCreadaDTO crearSolicitud(CrearSolicitudDTO datos) {
        SolicitudRetiro solicitud = new SolicitudRetiro();

        solicitud.setVecinoId(datos.getVecinoId());
        solicitud.setDireccion(datos.getDireccion());
        solicitud.setFolio(UUID.randomUUID().toString());
        solicitud.setTipoResiduo(datos.getTipoResiduo());
        solicitud.setHorarioPreferido(datos.getHorarioPreferido());
        solicitud.setCantidadKg(datos.getCantidadKg());
        solicitud.setEstado(EstadoSolicitud.PENDIENTE);

        SolicitudRetiro guardada = repository.save(solicitud);

        return new SolicitudCreadaDTO(
                guardada.getFolio(),
                guardada.getEstado()
        );
    }


}
