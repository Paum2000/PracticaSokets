package org.example;


import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.concurrent.ConcurrentHashMap;

public class ClientHandler extends Thread {
    private Socket socket;
    private ConcurrentHashMap<String, String> ultimosDatos;

    public ClientHandler(Socket socket, ConcurrentHashMap<String, String> ultimosDatos) {
        this.socket = socket;
        this.ultimosDatos = ultimosDatos;
    }

    @Override
    public void run() {
        try (
                BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                PrintWriter out = new PrintWriter(socket.getOutputStream(), true)
        ) {
            // ... (mensajes de bienvenida, bucle while son los mismos) ...
            out.println("Conexión establecida con el servidor. Comandos: ESTADO | SENSOR <tipo> <id> | SALIR");
            out.println("---FIN---");

            String linea;
            while ((linea = in.readLine()) != null) {

                linea = linea.trim();

                if (linea.equalsIgnoreCase("SALIR")) {
                    out.println("Cerrando conexión...");
                    out.println("---FIN---");
                    break;
                }

                if (linea.equalsIgnoreCase("ESTADO")) {
                    out.println(generarResumen());
                    out.println("---FIN---");
                    continue;
                }

                if (linea.toUpperCase().startsWith("SENSOR")) {
                    String[] partes = linea.split(" ");
                    if (partes.length != 3) {
                        out.println("ERROR: Formato inválido. Use: SENSOR <tipo> <id>");
                        out.println("---FIN---");
                        continue;
                    }

                    String tipo = partes[1];
                    String id = partes[2];
                    // Clave consistente: TIPO|ID usando pipe
                    String clave = tipo + "|" + id;

                    String dato = ultimosDatos.get(clave);

                    if (dato == null) {
                        out.println("No existe información para el sensor " + clave);
                        out.println("---FIN---");
                    } else {
                        out.println("Último dato de " + clave + ": " + dato);
                        out.println("---FIN---");
                    }

                    continue;
                }

                out.println("Comando no reconocido.");
                out.println("---FIN---");
            }

        } catch (IOException e) {
            System.err.println("Error gestionando cliente: " + e.getMessage());
        } finally {
            try {
                socket.close();
            } catch (IOException ignored) {}
        }
    }

    private String generarResumen() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== ESTADO DEL SISTEMA ===\n");
        sb.append("Total sensores: ").append(ultimosDatos.size()).append("\n\n");

        ultimosDatos.forEach((clave, valor) -> {
            sb.append(clave)
                    .append(" => ")
                    .append(valor)
                    .append("\n");
        });

        return sb.toString();
    }
}


