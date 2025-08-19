package org.example;

import com.google.gson.Gson;
import com.google.gson.JsonObject;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Scanner;
import java.util.Set;
import java.util.HashSet;

public class Main {
    private static final String API_KEY = "SUA-CHAVE-API";
    private static final String API_BASE_URL = "https://www.exchangerate-api.com/";

    private static final Set<String> MOEDAS_VALIDAS = new HashSet<>();

    static {
        MOEDAS_VALIDAS.add("ARS");
        MOEDAS_VALIDAS.add("BOB");
        MOEDAS_VALIDAS.add("BRL");
        MOEDAS_VALIDAS.add("CLP");
        MOEDAS_VALIDAS.add("COP");
        MOEDAS_VALIDAS.add("USD");
        MOEDAS_VALIDAS.add("EUR");
        MOEDAS_VALIDAS.add("GBP");
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        boolean continuar = true;

        System.out.println("--- Bem-vindo ao Conversor de Moedas (Real Brasileiro para outras moedas - Tempo Real) ---");

        while (continuar) {
            System.out.println("\n------------------------------------------------------------------");
            System.out.println("Moeda de origem: BRL (Real Brasileiro)");
            System.out.println("Moedas de destino disponíveis:");
            MOEDAS_VALIDAS.stream()
                    .filter(c -> !c.equals("BRL"))
                    .forEach(c -> System.out.println("  - " + c + " (" + obterNomeMoeda(c) + ")"));
            System.out.println("------------------------------------------------------------------");

            System.out.print("Digite o valor em BRL a ser convertido: ");
            double valor = -1;
            try {
                valor = scanner.nextDouble();
            } catch (java.util.InputMismatchException e) {
                System.err.println("Entrada inválida. Por favor, digite um número para o valor.");
                scanner.next();
                continue;
            }

            String moedaOrigem = "BRL";
            System.out.print("Digite o código da moeda de destino: ");
            String moedaDestino = scanner.next().toUpperCase();


            if (!MOEDAS_VALIDAS.contains(moedaDestino) || moedaDestino.equals("BRL")) {
                System.err.println("Erro: Moeda de destino inválida ou igual à moeda de origem (BRL). Escolha uma das moedas listadas e diferente de BRL.");
                continue;
            }

            try {
                double valorConvertido = converter(valor, moedaOrigem, moedaDestino);
                System.out.printf("%.2f %s equivale a %.2f %s%n", valor, moedaOrigem, valorConvertido, moedaDestino);
            } catch (IOException | InterruptedException e) {
                System.err.println("-------------------------- ERRO --------------------------");
                System.err.println("Ocorreu um erro ao conectar à API ou processar a requisição:");
                System.err.println("Detalhes: " + e.getMessage());
                System.err.println("Verifique:");
                System.err.println("  1. Sua conexão com a internet.");
                System.err.println("  2. Se a sua API_KEY está correta no código.");
                System.err.println("  3. Se você não excedeu o limite de requisições da API.");
                System.err.println("  4. Se a moeda de destino que você digitou é suportada pela API (a lista exibida é um guia).");
                System.err.println("----------------------------------------------------------");
            } catch (IllegalArgumentException e) {
                System.err.println("Erro de argumento: " + e.getMessage());
            }


            System.out.print("\nDeseja fazer outra conversão? (sim/não): ");
            String resposta = scanner.next().toLowerCase();
            if (!resposta.equals("sim")) {
                continuar = false;
            }
        }
        System.out.println("Obrigado por usar o conversor de moedas! Até a próxima.");
        scanner.close();
    }
    public static double converter(double valor, String moedaOrigem, String moedaDestino) throws IOException, InterruptedException {

        if (moedaOrigem.equals(moedaDestino)) {
            return valor;
        }
        HttpClient client = HttpClient.newHttpClient();
        String url = API_BASE_URL + API_KEY + "/pair/" + moedaOrigem + "/" + moedaDestino + "/" + valor;

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new IOException("Erro na requisição à API: Código " + response.statusCode() + " - " + response.body());
        }

        Gson gson = new Gson();
        JsonObject jsonResponse = gson.fromJson(response.body(), JsonObject.class);

        String result = jsonResponse.get("result").getAsString();
        if ("success".equals(result)) {

            return jsonResponse.get("conversion_result").getAsDouble();
        } else {

            String errorType = jsonResponse.get("error-type").getAsString();
            throw new IOException("Erro da API: " + errorType + " (Verifique sua API Key ou limites de uso)");
        }
    }

    /**
     * Retorna o nome completo da moeda a partir do seu código.
     * @param codigoMoeda O código da moeda (ex: "BRL").
     * @return O nome completo da moeda.
     */
    private static String obterNomeMoeda(String codigoMoeda) {
        return switch (codigoMoeda) {
            case "ARS" -> "Peso Argentino";
            case "BOB" -> "Boliviano Boliviano";
            case "BRL" -> "Real Brasileiro";
            case "CLP" -> "Peso Chileno";
            case "COP" -> "Peso Colombiano";
            case "USD" -> "Dólar Americano";
            case "EUR" -> "Euro";
            case "GBP" -> "Libra Esterlina";
            default -> "Moeda Desconhecida";
        };
    }
}
