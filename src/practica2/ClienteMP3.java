package practica2;

import java.io.FileOutputStream;
import java.net.*;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;

public class ClienteMP3 {
    public static void main(String[] args) {
        try {
            DatagramSocket socket = new DatagramSocket(Config.PUERTO_CLIENTE);
            System.out.println("Cliente esperando en puerto " + Config.PUERTO_CLIENTE);
            
            List<byte[]> archivoFinal = new ArrayList<>();
            int esperado = 0;
            byte[] buffer = new byte[Config.TAM_PAQUETE];
            boolean terminar = false;
            
            while (!terminar) {
                DatagramPacket pkt = new DatagramPacket(buffer, buffer.length);
                socket.receive(pkt);
                
                ByteBuffer bb = ByteBuffer.wrap(pkt.getData());
                int id = bb.getInt();
                
                if (id == -1) {
                    terminar = true;
                    System.out.println("Fin de transmision recibido.");
                } else if (id == esperado) {
                    // Es el paquete correcto
                    int tamAudio = pkt.getLength() - Config.TAM_HEADER;
                    byte[] audio = new byte[tamAudio];
                    System.arraycopy(pkt.getData(), Config.TAM_HEADER, audio, 0, tamAudio);
                    archivoFinal.add(audio);
                    
                    // Enviar connfirmacion
                    enviarACK(socket, id, pkt.getAddress(), pkt.getPort());
                    esperado++;
                    
                    if (esperado % 100 == 0) System.out.println("Descargando... Paquetes: " + esperado);
                } else {
                    // Paquete incorrecto se descarta y se confirma el anterior 
                    if (esperado > 0) enviarACK(socket, esperado - 1, pkt.getAddress(), pkt.getPort());
                }
            }
            
            // Guardar archivo
            System.out.println("Guardando archivo en: " + Config.RUTA_DESTINO);
            FileOutputStream fos = new FileOutputStream(Config.RUTA_DESTINO);
            for (byte[] b : archivoFinal) fos.write(b);
            fos.close();
            
            // Reproducir
            ReproductorMP3 player = new ReproductorMP3();
            player.reproducir(Config.RUTA_DESTINO);
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    private static void enviarACK(DatagramSocket s, int id, InetAddress ip, int port) throws Exception {
        ByteBuffer bb = ByteBuffer.allocate(4);
        bb.putInt(id);
        DatagramPacket ack = new DatagramPacket(bb.array(), 4, ip, port);
        s.send(ack);
    }
}