package org.example;

import java.net.Socket;
import java.util.concurrent.ConcurrentHashMap;

public class ClientHandler extends Thread {
    private Socket socket;
    private ConcurrentHashMap<String, String> ultimosDatos = new ConcurrentHashMap<>();

    public ClientHandler(Socket socket, ConcurrentHashMap<String, String> ultimosDatos) {
        this.socket = socket;
        this.ultimosDatos = ultimosDatos;
    }

    @Override
    public void run() {
        // TODO:
        // 1. Crear BufferedReader y PrintWriter
        // 2. Enviar mensaje de bienvenida
        // 3. Bucle de comandos:
        // a. Leer comando del cliente
        // b. Si es "ESTADO": enviar resumen de todos los sensores
        // c. Si es "SENSOR tipo id": enviar dato específico
        // d. Si es "SALIR": cerrar conexión
        // 4. Cerrar streams y socket
    }

    private String generarResumen() {
        // TODO: Crear resumen de todos los sensores
        StringBuilder sb = new StringBuilder();
        sb.append("=== ESTADO DEL SISTEMA ===\n");
        sb.append("Total sensores: " + ultimosDatos.size() + "\n\n");
        // Recorrer ultimosDatos y agregar cada sensor
        return sb.toString();
    }
}

