package luizrd.mensageria.services;

import luizrd.mensageria.config.EnvConfig;
import luizrd.mensageria.data.dto.NotaFiscalFilasDTO;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

@Service
public class NotaFiscalService {

    private final RestTemplate restTemplate = new RestTemplate();


    private final String url = EnvConfig.dotenv.get("RABBIT_URL_QUEUES");
    private final String user = EnvConfig.dotenv.get("RABBIT_USER");
    private final String pass = EnvConfig.dotenv.get("RABBIT_PASS");

    public NotaFiscalFilasDTO obterStatusFilas() {

        HttpHeaders headers = new HttpHeaders();
        headers.setBasicAuth(user, pass);

        HttpEntity<String> entity = new HttpEntity<>(headers);

        ResponseEntity<List> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                entity,
                List.class
        );

        List<Map<String, Object>> filas = response.getBody();

        NotaFiscalFilasDTO dto = new NotaFiscalFilasDTO();

        for (Map<String, Object> fila : filas) {

            String nome = (String) fila.get("name");

            int ready = (int) fila.get("messages_ready");
            int unacked = (int) fila.get("messages_unacknowledged");

            NotaFiscalFilasDTO.FilaDTO f = new NotaFiscalFilasDTO.FilaDTO();
            f.ready = ready;
            f.unacked = unacked;

            if (nome.equals("notas.queue")) {
                dto.fila_principal = f;
            } else if (nome.equals("notas.retry.queue")) {
                dto.fila_retry = f;
            } else if (nome.equals("notas.dlq")) {
                dto.dlq = f;
            }
        }

        return dto;
    }

}
