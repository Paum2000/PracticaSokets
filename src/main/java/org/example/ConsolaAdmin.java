package org.example;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Scanner;

public class ConsolaAdmin {
    private String servidor;
    private int puerto;
    private Socket socket;
    private BufferedReader in;
    private PrintWriter out;
    private Scanner scanner;
    public ConsolaAdmin(String servidor, int puerto) {
        // TODO: Inicializar variables
        this.servidor = servidor;
        this.puerto = puerto;
        this.scanner = new Scanner(System.in);
    }
    public void conectar() throws IOException {
        // TODO:
        // 1. Crear Socket conectando a servidor:puerto
        // 2. Crear BufferedReader del InputStream
        // 3. Crear PrintWriter del OutputStream con autoFlush
        // 4. Leer mensaje de bienvenida del servidor
        System.out.println("Conectando a " + servidor + ":" + puerto + "...");
        this.socket = new Socket(servidor, puerto);
        this.in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        this.out = new PrintWriter(socket.getOutputStream(), true); // autoFlush on
        System.out.println("Conexión establecida.");

        String welcomeMessage = leerRespuesta(); // Read initial server message/prompt
        System.out.println("Servidor: " + welcomeMessage);
    }
    public void mostrarMenu() {
        // TODO: Mostrar comandos disponibles
        System.out.println("\n--- Menú de Comandos ---");
        System.out.println("AYUDA  - Muestra este menú.");
        System.out.println("SALIR  - Desconecta de forma segura.");
        System.out.println("[Otros comandos son enviados al servidor para procesamiento.]");
        System.out.println("--------------------------\n");
    }
    public void ejecutar() {
        // TODO:
        // 1. Crear Scanner para leer del usuario (ya inicializado en el constructor)
        // 2. Bucle infinito:
        //    a. Mostrar prompt
        //    b. Leer comando del usuario
        //    c. Si es "SALIR", enviar al servidor y break
        //    d. Si es "AYUDA", mostrar menú
        //    e. Si es otro comando, enviarlo al servidor
        //    f. Leer respuesta del servidor (puede ser multilínea)
        //    g. Mostrar respuesta
        // 3. Cerrar recursos

        try {
            while (true) {
                System.out.print("> ");
                if (!scanner.hasNextLine()) {
                    break; // Handle potential end of input gracefully
                }
                String comando = scanner.nextLine().trim();

                if (comando.equalsIgnoreCase("SALIR")) {
                    out.println(comando);
                    System.out.println("Cerrando consola...");
                    break;
                } else if (comando.equalsIgnoreCase("AYUDA")) {
                    mostrarMenu();
                } else if (!comando.isEmpty()) {
                    out.println(comando);
                    String respuesta = leerRespuesta();
                    System.out.println("Servidor: " + respuesta);
                }
            }
        } catch (IOException e) {
            System.err.println("Error de comunicación con el servidor: " + e.getMessage());
        } finally {
            cerrar();
        }
    }

    private String leerRespuesta() throws IOException {
        // TODO: Leer respuesta del servidor
        // Puede ser multilínea, termina con línea vacía o "---FIN---"
        StringBuilder fullResponse = new StringBuilder();
        String line;

        while ((line = in.readLine()) != null) {
            if (line.isEmpty() || line.equals("---FIN---")) {
                break; // End of message marker
            }
            fullResponse.append(line).append(System.lineSeparator());
        }

        // Remove trailing newline if present for cleaner output
        String responseStr = fullResponse.toString();
        if (!responseStr.isEmpty()) {
            return responseStr.trim();
        }
        return responseStr;
    }

    public void cerrar() {
        // TODO: Cerrar streams, socket y scanner
        try {
            if (out != null) out.close();
            if (in != null) in.close();
            if (socket != null && !socket.isClosed()) socket.close();
            if (scanner != null) scanner.close();
        } catch (IOException e) {
            System.err.println("Error al cerrar recursos: " + e.getMessage());
        }
        System.out.println("Recursos cerrados. Adiós.");
    }


    public static void main(String[] args) {
        // TODO:
        // 1. Validar args (servidor y puerto)
        // 2. Crear instancia de ConsolaAdmin
        // 3. Conectar al servidor
        // 4. Mostrar menú
        // 5. Ejecutar bucle de comandos
        // 6. Cerrar al terminar

        if (args.length != 2) {
            System.err.println("Uso: java org.example.ConsolaAdmin <servidor_ip> <puerto>");
            System.exit(1);
        }

        String servidorIp = args[0];
        int puerto = 0;
        try {
            puerto = Integer.parseInt(args[1]);
        } catch (NumberFormatException e) {
            System.err.println("El puerto debe ser un número entero válido.");
            System.exit(1);
        }

        ConsolaAdmin consola = new ConsolaAdmin(servidorIp, puerto);

        try {
            consola.conectar();
            consola.mostrarMenu();
            consola.ejecutar();
        } catch (IOException e) {
            System.err.println("Fallo en la conexión o comunicación inicial: " + e.getMessage());
            consola.cerrar();
            System.exit(1);
        }
    }
}