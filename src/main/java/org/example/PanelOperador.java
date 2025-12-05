package org.example;

import java.io.IOException;
import java.net.*;
import java.util.Scanner;

public class PanelOperador {
    private static final String MULTICAST_ADDRESS = "239.0.0.1";
    private static final int MULTICAST_PORT = 4446;
    private String nombreOperador;
    private int contadorAlertas = 0;

    // Códigos ANSI para colores
    private static final String ANSI_RESET = "\u001B[0m";
    private static final String ANSI_RED = "\u001B[31m";
    private static final String ANSI_YELLOW = "\u001B[33m";
    private static final String ANSI_CYAN = "\u001B[36m";
    private static final String ANSI_BOLD = "\u001B[1m";

    public PanelOperador(String nombreOperador) {
        // TODO: Inicializar nombre del operador
        this.nombreOperador = nombreOperador;
        System.out.println("╔════════════════════════════════════════════╗");
        System.out.printf("║     PANEL DE OPERADOR - %-24s ║%n", nombreOperador);
        System.out.println("╚════════════════════════════════════════════╝");
    }

    public void iniciar() {
        // TODO:
        // 1. Crear MulticastSocket en puerto MULTICAST_PORT
        // 2. Obtener InetAddress del grupo
        // 3. Unirse al grupo con joinGroup()
        // 4. Mostrar mensaje de conexión
        // 5. Bucle infinito:
        //    a. Crear DatagramPacket con buffer
        //    b. Recibir con socket.receive()
        //    c. Convertir a String
        //    d. Parsear mensaje (split "|")
        //    e. Incrementar contador
        //    f. Mostrar alerta con formato destacado
        // 6. En finally: abandonar grupo y cerrar socket

        MulticastSocket socket = null;
        try {
            // 1, 2, 3
            socket = new MulticastSocket(MULTICAST_PORT);
            InetAddress group = InetAddress.getByName(MULTICAST_ADDRESS);
            socket.joinGroup(group);

            // 4
            System.out.println("Conectado al sistema de alertas");
            System.out.println("Grupo: " + MULTICAST_ADDRESS + ":" + MULTICAST_PORT);
            System.out.println("Esperando alertas... (Presiona Ctrl+C para salir)");

            // 5
            byte[] buffer = new byte[1024];
            while (true) {
                // a, b
                DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
                socket.receive(packet);

                // c, d
                String received = new String(packet.getData(), 0, packet.getLength()).trim();
                // Expected format: TIPO|ID|VALOR|TIMESTAMP
                String[] parts = received.split("\\|");

                if (parts.length == 4) {
                    String tipo = parts[0];
                    String id = parts[1];
                    // Convert value to double, handling potential errors
                    double valor;
                    try {
                        valor = Double.parseDouble(parts[2]);
                    } catch (NumberFormatException e) {
                        System.err.println("Error parsing value: " + parts[2]);
                        continue;
                    }
                    String timestamp = parts[3];

                    // e, f
                    contadorAlertas++;
                    mostrarAlerta(tipo, id, valor, timestamp);
                } else {
                    System.out.println("Mensaje recibido en formato incorrecto: " + received);
                }
            }

        } catch (IOException e) {
            System.err.println("Error de red o socket: " + e.getMessage());
        } finally {
            // 6
            if (socket != null && !socket.isClosed()) {
                try {
                    InetAddress group = InetAddress.getByName(MULTICAST_ADDRESS);
                    socket.leaveGroup(group);
                    socket.close();
                    System.out.println("Desconectado del grupo multicast.");
                } catch (IOException e) {
                    System.err.println("Error al cerrar el socket: " + e.getMessage());
                }
            }
        }
    }

    private void mostrarAlerta(String tipo, String id, double valor, String timestamp) {
        // TODO: Mostrar alerta con formato visual
        // Usar colores si está disponible
        // Incluir contador de alertas

        String nivelAlerta = obtenerNivelAlerta(tipo, valor);
        String color = nivelAlerta.equals("CRÍTICA") ? ANSI_RED + ANSI_BOLD : ANSI_YELLOW;
        String reset = ANSI_RESET;

        // Assume specific thresholds for a better demo based on expected output
        String umbralInfo = "";
        if (tipo.equalsIgnoreCase("TEMPERATURA")) {
            umbralInfo = "(Umbral: 30.0°C)";
        } else if (tipo.equalsIgnoreCase("PRESION")) {
            umbralInfo = "(Fuera de rango)";
        }

        System.out.println(color);
        System.out.println("┌────────────────────────────────────────────┐");
        System.out.printf("│ ⚠ ALERTA #%d - NIVEL %-22s │%n", contadorAlertas, nivelAlerta);
        System.out.println("├────────────────────────────────────────────┤");
        System.out.printf("│ Sensor: %s|%s%-19s │%n", tipo, id, "");
        System.out.printf("│ Valor: %.1f %s %-16s │%n", valor, (tipo.equalsIgnoreCase("TEMPERATURA") ? "°C" : "hPa"), umbralInfo);
        System.out.printf("│ Hora: %-37s │%n", timestamp);
        System.out.println("└────────────────────────────────────────────┘");
        System.out.println(reset);
    }

    private String obtenerNivelAlerta(String tipo, double valor) {
        // TODO: Determinar si es alerta MEDIA o CRÍTICA
        // Retornar "MEDIA" o "CRÍTICA"
        if (tipo.equalsIgnoreCase("TEMPERATURA")) {
            return (valor > 30.0) ? "CRÍTICA" : "MEDIA";
        } else if (tipo.equalsIgnoreCase("PRESION")) {
            return (valor < 1000.0) ? "CRÍTICA" : "MEDIA";
        }
        return "DESCONOCIDO";
    }

    public static void main(String[] args) {
        // TODO:
        // 1. Validar o solicitar nombre del operador
        // 2. Crear instancia de PanelOperador
        // 3. Llamar a iniciar()

        String nombreOperador;
        if (args.length > 0) {
            nombreOperador = args[0];
        } else {
            Scanner inputScanner = new Scanner(System.in);
            System.out.print("Introduce el nombre del operador: ");
            nombreOperador = inputScanner.nextLine();
        }

        if (nombreOperador == null || nombreOperador.trim().isEmpty()) {
            System.err.println("El nombre del operador no puede estar vacío.");
            System.exit(1);
        }

        PanelOperador panel = new PanelOperador(nombreOperador);
        panel.iniciar();
    }
}