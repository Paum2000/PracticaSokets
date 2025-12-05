package org.example;

import java.io.IOException;
import java.net.*;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

public class UDPReceiverThread extends Thread {
    private static int puerto_ms = 65535;
    private static int puerto;
    private static ConcurrentHashMap<String, String> datos = null;
    private static String servidor = "";
    public UDPReceiverThread(int port,ConcurrentHashMap<String, String> ultimosDatos, String adres) {
        puerto = port;
        datos = ultimosDatos;
        servidor = adres;
    }
    @Override
    public void run() {
        // TODO:
        // 1. Crear DatagramSocket en puerto UDP_PORT
        DatagramSocket socket = null;
        try {
            socket = new DatagramSocket(puerto);
            // 2. Crear MulticastSocket para enviar alertas
            MulticastSocket ms = new MulticastSocket(puerto_ms);
            // 3. Obtener InetAddress del grupo multicast
            InetAddress group = InetAddress.getByName(servidor);
            // 4. Bucle infinito:
            while (true){
                // a. Recibir DatagramPacket
                byte[] respuesta = new byte[1024];
                DatagramPacket datagrama = new DatagramPacket(respuesta, respuesta.length);
                // b. Convertir a String y parsear (split "|")
                socket.receive(datagrama);
                String mensaje = new String(respuesta).trim();
                List<String> valores = List.of(mensaje.split("\\|"));
                // c. Guardar en ultimosDatos
                datos.put(valores.get(0), valores.get(2));
                // d. Verificar si hay alerta
                if(esAlerta(valores.get(0), Double.parseDouble(valores.get(2)))){
                    // e. Si hay alerta, enviar por multicast
                    enviarAlerta(ms, group, valores.get(0),valores.get(1), Double.parseDouble(valores.get(2)));
                }
                // f. Mostrar dato recibido en consola
                System.out.println("RECIVIDO "+mensaje);
            }

        }catch (SocketException ex) {
            System.err.println("Error en la creación del DatagramSocket: " + ex.getMessage());
        }catch (IOException ex) {
            System.err.println("Error al recibir datagram: " +ex.getMessage());
            // 4. Cerrar socket en finally
        }finally {
            if (socket != null) {
                socket.close();
            }
        }

    }

    private boolean esAlerta(String tipo, double valor) {
        // TEMPERATURA: 15.0 - 35.0
        if(tipo.equals("TEMPERATURA") && (15>valor || valor>35)){
            return true;
            // PRESION: 980.0 - 1050.0
        } else if (tipo.equals("PRESION") && (980>valor || valor>1050)) {
            return true;
            // HUMEDAD: 30.0 - 90.0
        } else if (tipo.equals("HUMEDAD") && (980>valor || valor>1050)) {
            return true;
        }
        return false;
    }

    private void enviarAlerta(MulticastSocket mSocket, InetAddress group, String tipo, String id, double valor) throws IOException {
        // TODO: Enviar mensaje de alerta por multicast
        // Formato: ALERTA|TIPO|ID|VALOR|TIMESTAMP
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm:ss");
        String timestamp = LocalTime.now().format(formatter);
        String message = "ALERTA | " + tipo + " | " + id + " | " + valor+" | "+timestamp;

        byte[] buffer = message.getBytes();
        DatagramPacket packet = new DatagramPacket(buffer, buffer.length, group, puerto);

        mSocket.send(packet);
    }
}

