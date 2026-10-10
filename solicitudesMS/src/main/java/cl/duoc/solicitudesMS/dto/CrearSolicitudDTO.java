package cl.duoc.solicitudesMS.dto;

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
    private Long tipoResiduoId;
    private Integer cantidadKg;
    private LocalDateTime horarioPreferido;
}
