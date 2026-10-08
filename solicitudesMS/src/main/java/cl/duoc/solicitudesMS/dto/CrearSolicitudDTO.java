package cl.duoc.solicitudesMS.dto;

import cl.duoc.solicitudesMS.model.TipoResiduo;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
public class CrearSolicitudDTO {

    private String vecinoId;
    private String direccion;
    private TipoResiduo tipoResiduo;
    private LocalDateTime horarioPreferido;
}
