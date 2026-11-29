package cl.duoc.solicitudesMS.service;

import cl.duoc.solicitudesMS.model.SolicitudRetiro;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Map;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.services.sqs.SqsClient;

@Service
@ConditionalOnProperty(name = "aws.sqs.enabled", havingValue = "true")
public class SolicitudSqsPublisher {
    private static final Logger LOGGER = LoggerFactory.getLogger(SolicitudSqsPublisher.class);

    private final SqsClient sqsClient;
    private final ObjectMapper objectMapper;
    private final String queueUrl;

    public SolicitudSqsPublisher(
            SqsClient sqsClient,
            ObjectMapper objectMapper,
            @Value("${SOLICITUDES_QUEUE_URL}") String queueUrl) {
        this.sqsClient = sqsClient;
        this.objectMapper = objectMapper;
        this.queueUrl = queueUrl;
    }

    public String publicarSolicitud(SolicitudRetiro solicitud) {
        String pruebaId = UUID.randomUUID().toString();
        String cuerpo;
        try {
            cuerpo = objectMapper.writeValueAsString(Map.of(
                    "evento", "SOLICITUD_CREADA",
                    "folio", solicitud.getFolio(),
                    "vecinoId", solicitud.getVecinoId(),
                    "direccion", solicitud.getDireccion(),
                    "tipoResiduo", solicitud.getTipoResiduo().getNombre(),
                    "cantidadKg", solicitud.getCantidadKg(),
                    "horarioPreferido", solicitud.getHorarioPreferido().toString(),
                    "estado", solicitud.getEstado().name(),
                    "pruebaId", pruebaId));
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("No se pudo serializar el evento SQS", exception);
        }

        String messageId = sqsClient.sendMessage(request -> request
                .queueUrl(queueUrl)
                .messageBody(cuerpo)).messageId();
        LOGGER.info("Evento SOLICITUD_CREADA enviado a SQS: folio={}, pruebaId={}, messageId={}",
                solicitud.getFolio(), pruebaId, messageId);
        return messageId;
    }
}
