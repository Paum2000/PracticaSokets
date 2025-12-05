package org.example;

import java.io.IOException;
import java.net.*;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

public class UDPReceiverThread extends Thread {
    // Usamos esta variable para el puerto de destino del multicast, no como puerto de escucha del ms socket.
    private static int multicastDestPort;
    private static int udpListenPort;
    private static ConcurrentHashMap<String, String> datos = null;
    private static String multicastAddress = "";

    // Constructor actualizado para recibir todos los parámetros
    public UDPReceiverThread(int udpPort, ConcurrentHashMap<String, String> ultimosDatos, String address, int destMulticastPort) {
        udpListenPort = udpPort;
        datos = ultimosDatos;
        multicastAddress = address;
        multicastDestPort = destMulticastPort;
    }

    @Override
    public void run() {
        DatagramSocket socket = null;
        MulticastSocket ms = null;
        try {
            socket = new DatagramSocket(udpListenPort);
            // El MulticastSocket solo se usa para ENVIAR, no necesita puerto de escucha aquí.
            ms = new MulticastSocket();

            InetAddress group = InetAddress.getByName(multicastAddress);
            System.out.println("[UDP] Escuchando en puerto " + udpListenPort);
            System.out.println("[MULTICAST] Grupo " + multicastAddress + ":" + multicastDestPort + " listo para enviar");

            while (true){
                byte[] respuesta = new byte[1024];
                DatagramPacket datagrama = new DatagramPacket(respuesta, respuesta.length);

                socket.receive(datagrama);
                String mensaje = new String(respuesta, 0, datagrama.getLength()).trim();
                // Usamos split con Pipe para que coincida con el formato esperado TIPO|ID|VALOR
                String[] valores = mensaje.split("\\|");

                if (valores.length == 3) {
                    String tipo = valores[0];
                    String id = valores[1];
                    String valorStr = valores[2];

                    // Clave consistente: TIPO|ID
                    String key = tipo + "|" + id;

                    datos.put(key, valorStr);

                    try {
                        double valor = Double.parseDouble(valorStr);
                        if(esAlerta(tipo, valor)){
                            // Usamos el puerto de destino correcto
                            enviarAlerta(ms, group, tipo, id, valor);
                        }
                    } catch (NumberFormatException e) {
                        System.err.println("Error de formato numérico: " + valorStr);
                    }

                    System.out.println("RECIBIDO " + mensaje + " de " + datagrama.getAddress().getHostAddress());
                } else {
                    System.out.println("Formato de mensaje UDP incorrecto: " + mensaje);
                }
            }

        } catch (IOException ex) {
            System.err.println("Error de E/S en UDP/Multicast: " + ex.getMessage());
        } finally {
            if (socket != null) socket.close();
            if (ms != null) ms.close();
        }
    }


    private boolean esAlerta(String tipo, double valor) {
        // TEMPERATURA: 15.0 - 35.0
        if(tipo.equals("TEMPERATURA") && (valor>30)){
            return true;
            // PRESION: 980.0 - 1050.0
        } else if (tipo.equals("PRESION") && (990>valor || valor> 1040)) {
            return true;
            // HUMEDAD: 30.0 - 90.0
        } else if (tipo.equals("HUMEDAD") && (valor>80)) {
            return true;
        }
        return false;
    }

    private void enviarAlerta(MulticastSocket mSocket, InetAddress group, String tipo, String id, double valor) throws IOException {
        // TODO: Enviar mensaje de alerta por multicast
        // Formato esperado por el PanelOperador: TIPO|ID|VALOR|TIMESTAMP
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm:ss");
        String timestamp = LocalTime.now().format(formatter);
        // Ajustamos el formato de salida para que no tenga espacios extra y use '|'
        String message = tipo + "|" + id + "|" + valor + "|" + timestamp;

        byte[] buffer = message.getBytes();
        // Puerto de destino es multicastDestPort, no udpListenPort
        DatagramPacket packet = new DatagramPacket(buffer, buffer.length, group, multicastDestPort);

        mSocket.send(packet);
    }
}

