package com.manoelcampos.retornoboleto;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;



/**
 * @author Manoel Campos da Silva Filho
 */
public class ProcessarBoletos {

    public static final DateTimeFormatter FORMATO_DATA =
            DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public static final DateTimeFormatter FORMATO_DATA_HORA =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    private Function<URI, List<Boleto>> leituraRetorno;

    public ProcessarBoletos(Function<URI, List<Boleto>> leituraRetorno) {
        this.leituraRetorno = leituraRetorno;
    }

    /* ================= BANCO DO BRASIL ================= */
    public static List<Boleto> lerBancoBrasil(URI caminhoArquivo) {
        try (BufferedReader reader =
                     Files.newBufferedReader(Paths.get(caminhoArquivo))) {

            List<Boleto> boletos = new ArrayList<>();
            String line;

            while ((line = reader.readLine()) != null) {
                String[] v = line.split(";");

                Boleto b = new Boleto();
                b.setId(Integer.parseInt(v[0]));
                b.setCodBanco(v[1]);
                b.setDataVencimento(
                        LocalDate.parse(v[2], FORMATO_DATA));
                b.setDataPagamento(
                        LocalDate.parse(v[3], FORMATO_DATA).atTime(0, 0));
                b.setCpfCliente(v[4]);
                b.setValor(Double.parseDouble(v[5]));
                b.setMulta(Double.parseDouble(v[6]));
                b.setJuros(Double.parseDouble(v[7]));

                boletos.add(b);
            }
            return boletos;

        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /* ================= BRADESCO ================= */
    public static List<Boleto> lerBradesco(URI caminhoArquivo) {
        try (BufferedReader reader =
                     Files.newBufferedReader(Paths.get(caminhoArquivo))) {

            List<Boleto> boletos = new ArrayList<>();
            String line;

            while ((line = reader.readLine()) != null) {
                String[] v = line.split(",");

                Boleto b = new Boleto();
                b.setId(Integer.parseInt(v[0]));
                b.setCodBanco(v[1]);
                b.setAgencia(v[2]);
                b.setContaBancaria(v[3]);
                b.setDataVencimento(
                        LocalDate.parse(v[4], FORMATO_DATA));
                b.setDataPagamento(
                        LocalDateTime.parse(v[5], FORMATO_DATA_HORA));
                b.setCpfCliente(v[6]);
                b.setValor(Double.parseDouble(v[7]));
                b.setMulta(Double.parseDouble(v[8]));
                b.setJuros(Double.parseDouble(v[9]));

                boletos.add(b);
            }
            return boletos;

        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public void processar(URI caminhoArquivo) {
        leituraRetorno
                .apply(caminhoArquivo)
                .forEach(System.out::println);
    }
}