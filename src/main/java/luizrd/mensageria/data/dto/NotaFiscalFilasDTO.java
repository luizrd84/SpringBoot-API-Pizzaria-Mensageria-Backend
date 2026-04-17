package luizrd.mensageria.data.dto;

import lombok.Getter;
import lombok.Setter;

public class NotaFiscalFilasDTO {

    @Getter @Setter
    public FilaDTO fila_principal;

    @Getter @Setter
    public FilaDTO fila_retry;

    @Getter @Setter
    public FilaDTO dlq;

    public static class FilaDTO {

        @Getter @Setter
        public int ready;

        @Getter @Setter
        public int unacked;
    }

}
