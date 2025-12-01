package org.example;

import java.util.concurrent.ConcurrentHashMap;

public class ServidorCentral {
    private static final int UDP_PORT = 5000;
    private static final int TCP_PORT = 6000;
    private static final String MULTICAST_ADDRESS = "239.0.0.1";
    private static final int MULTICAST_PORT = 4446;

    // Almacena último valor de cada sensor: clave = "TIPO|ID", valor =último dato
    private static ConcurrentHashMap<String, String> ultimosDatos = new ConcurrentHashMap<>();

    public static void main(String[] args) {
        // TODO:
        // 1. Crear y lanzar UDPReceiverThread
        // 2. Crear y lanzar TCPServerThread
    }
}