import com.manoelcampos.retornoboleto.ProcessarBoletos;

import java.net.URI;
import java.net.URISyntaxException;

/**
 * Executa a aplicação para ler um arquivo de
 * retorno de boleto e imprimir no terminal.
 * @author manoelcampos
 */
public class Principal {

    public static void main(String[] args) throws Exception {

        ProcessarBoletos processador =
                new ProcessarBoletos(
                        ProcessarBoletos::lerBancoBrasil
                        // ProcessarBoletos::lerBradesco
                );

        URI arquivo =
                Principal.class
                        .getResource("/banco-brasil-1.csv")
                        .toURI();

        processador.processar(arquivo);
    }
}
