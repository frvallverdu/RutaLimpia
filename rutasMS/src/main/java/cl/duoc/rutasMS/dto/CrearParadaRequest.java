package cl.duoc.rutasMS.dto;

public record CrearParadaRequest(
        Long idSolicitud,
        String direccion,
        Integer orden) {
}