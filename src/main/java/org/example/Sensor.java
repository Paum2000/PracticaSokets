package org.example;

import java.io.IOException;
import java.net.*;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Random;

public class Sensor {
    private String tipo;
    private String id;
    private String servidor;
    private int puerto;
    private Random random;

    public Sensor(String tipo, String id, String servidor, int puerto) {
        this.tipo = tipo;
        this.id = id;
        this.servidor = servidor;
        this.puerto = puerto;
        this.random = new Random();
    }

    private double generarValor() {
        // TODO: Generar valor aleatorio según el tipo de sensor
        double valor=0.0;
        // TEMPERATURA: 15.0 - 35.0
        if(this.tipo.equals("TEMPERATURA")){
            valor = random.nextDouble(15,35);
            // PRESION: 980.0 - 1050.0
        } else if (this.tipo.equals("PRESION")) {
            valor = random.nextDouble(980,1050);
            // HUMEDAD: 30.0 - 90.0
        } else if (this.tipo.equals("HUMEDAD")) {
            valor = random.nextDouble(30,90);
        }
        return valor;
    }

    private String construirMensaje(double valor) {
        // TODO: Construir mensaje con formato TIPO|ID|VALOR|TIMESTAMP
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm:ss");
        String timestamp = LocalTime.now().format(formatter);
        return this.tipo+" | "+ this.id+" | "+valor+" | "+ timestamp;
    }

    public void iniciar() {
        // TODO:
        // 1. Crear DatagramSocket
        DatagramSocket socket = null;
        try{
            socket = new DatagramSocket();
            // 2. Obtener InetAddress del servidor
            InetAddress serverAddr = InetAddress.getByName(this.servidor);
            System.out.println("=== SENSOR DE "+this.tipo+" [ID: "+this.id+"] ===\n" +
                    "Servidor destino: "+this.servidor+":"+this.puerto+"\n");
            // 3. Bucle infinito:
            while(true){
                // a. Generar valor
                double valor = generarValor();
                // b. Construir mensaje
                String mensaje = construirMensaje(valor);
                // c. Convertir a bytes
                // d. Crear DatagramPacket con destino (servidor, puerto)
                DatagramPacket datagrama = new DatagramPacket(mensaje.getBytes(), mensaje.getBytes().length,serverAddr, this.puerto);
                // e. Enviar con socket.send()
                socket.send(datagrama);
                // f. Mostrar mensaje enviado
                System.out.println("Enviado: "+mensaje);
                // g. Thread.sleep(1000)
                Thread.sleep(1000);

            }


        }catch (SocketException ex) {
            System.err.println("Error en la creación del DatagramSocket: " + ex.getMessage());
        }catch (IOException ex) {
            System.err.println("Error al recibir datagram: " +ex.getMessage());
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
            // 4. Cerrar socket en finally
        }finally {
            if (socket != null) {
                socket.close();
            }
        }


    }

    public static void main(String[] args) {
        // TODO:
        // 1. Validar que args.length == 4
        if (args.length == 4) {
            // 2. Extraer parámetros: tipo, id, servidor, puerto
            // 3. Crear instancia de Sensor
            Sensor sensor = new Sensor(args[0].toUpperCase(), args[1], args[2], Integer.parseInt(args[3]));
            // 4. Llamar a iniciar()
            sensor.iniciar();
        }else {
            System.err.println("Los valores ingresados no son 4: tipo, id, servidor, puerto");
        }

    }
}
