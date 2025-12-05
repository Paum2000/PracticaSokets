package org.example;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketException;
import java.util.concurrent.ConcurrentHashMap;

public class TCPServerThread extends Thread {
    private int puerto;
    private ConcurrentHashMap<String, String> datos;

    public TCPServerThread(int puerto, ConcurrentHashMap<String, String> datos) {
        this.puerto = puerto;
        this.datos = datos;
    }

    @Override
    public void run() {
        // TODO:
        // 1. Crear ServerSocket en puerto TCP_PORT
        ServerSocket serverSocket = null;
        try {
            serverSocket = new ServerSocket(this.puerto);
            // 2. Bucle infinito:
            while (true) {
                // a. Aceptar conexión con accept()
                Socket socket = serverSocket.accept();
                // b. Crear ClientHandler para manejar la conexión
                ClientHandler clienteHandler = new ClientHandler(socket , datos);
                // c. Lanzar ClientHandler en nuevo hilo
                clienteHandler.start();
            }

        }catch (SocketException ex) {
            System.err.println("Error en la creación del DatagramSocket: " + ex.getMessage());
        }catch (IOException ex) {
            System.err.println("Error al recibir datagram: " +ex.getMessage());
            // 4. Cerrar socket en finally
        }finally {
            try {
                assert serverSocket != null;
                serverSocket.close();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
    }
}
