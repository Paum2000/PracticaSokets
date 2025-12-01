package org.example;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketException;

public class TCPServerThread extends Thread {
    private static int puerto;

    public TCPServerThread(int puerto) {
        this.puerto = puerto;
    }

    @Override
    public void run() {
        // TODO:
        // 1. Crear ServerSocket en puerto TCP_PORT
        ServerSocket serverSocket = null;
        try {
            serverSocket = new ServerSocket(puerto);
            // 2. Bucle infinito:
            while (true) {
                // a. Aceptar conexión con accept()
                Socket socket = serverSocket.accept();

            }

            // b. Crear ClientHandler para manejar la conexión
            // c. Lanzar ClientHandler en nuevo hilo

        }catch (SocketException ex) {
            System.err.println("Error en la creación del DatagramSocket: " + ex.getMessage());
        }catch (IOException ex) {
            System.err.println("Error al recibir datagram: " +ex.getMessage());
            // 4. Cerrar socket en finally
        }finally {
            try {
                serverSocket.close();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
    }
}
