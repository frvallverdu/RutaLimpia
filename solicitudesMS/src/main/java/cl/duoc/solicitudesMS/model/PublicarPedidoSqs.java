package cl.duoc.solicitudesMS.model;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Map;
import java.util.UUID;
import software.amazon.awssdk.services.sqs.SqsClient;

public final class PublicarPedidoSqs {
    private static final ObjectMapper JSON = new ObjectMapper();

    public static void main(String[] args) throws JsonProcessingException {
        String folio = args.length == 0 ? UUID.randomUUID().toString() : args[0];
        String cola = System.getenv("PEDIDOS_QUEUE_URL");
        if (cola == null || cola.isBlank()) {
            throw new IllegalStateException("Falta PEDIDOS_QUEUE_URL");
        }
        String pruebaId = UUID.randomUUID().toString();
        try (SqsClient sqs = SqsClient.create()) {
            String mensajeId = enviar(sqs, cola, folio, pruebaId);
            System.out.printf("ENVIADO folio=%s pruebaId=%s messageId=%s%n",
                    folio, pruebaId, mensajeId);
        }
    }

    public static String enviar(SqsClient sqs, String cola,
                                String folio, String pruebaId) throws JsonProcessingException {
        String cuerpo = JSON.writeValueAsString(Map.of(
                "evento", "SOLICITUD_CREADA",
                "folio", folio,
                "pruebaId", pruebaId));
        return sqs.sendMessage(request -> request
                .queueUrl(cola)
                .messageBody(cuerpo)).messageId();
    }
}
