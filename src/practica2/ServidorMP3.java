package practica2;

import java.io.File;
import java.io.FileInputStream;
import java.net.*;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;

public class ServidorMP3 {

    public static void main(String[] args) {
        try {
            //PREPARACIÓN
            DatagramSocket socket = new DatagramSocket(Config.PUERTO_SERVIDOR);
            InetAddress ipCliente = InetAddress.getByName(Config.HOST);
            System.out.println("SERVIDOR LISTO EN PUERTO: " + Config.PUERTO_SERVIDOR);

            // Cargamos archivo en memoria
            File archivo = new File(Config.RUTA_ORIGEN);
            if (!archivo.exists()) {
                System.err.println("ERROR: No se encuentra el archivo en: " + Config.RUTA_ORIGEN);
                return;
            }
            FileInputStream fis = new FileInputStream(archivo);
            byte[] bytesArchivo = fis.readAllBytes();
            fis.close();

            // 3. DIVIDIR EL ARCHIVO EN PAQUETES (CHUNKS)
            List<byte[]> paquetes = new ArrayList<>();
            int totalPaquetes = (int) Math.ceil((double) bytesArchivo.length / Config.TAM_PAYLOAD);

            for (int i = 0; i < totalPaquetes; i++) {
                int inicio = i * Config.TAM_PAYLOAD;
                int fin = Math.min(inicio + Config.TAM_PAYLOAD, bytesArchivo.length);
                byte[] chunk = new byte[fin - inicio];
                System.arraycopy(bytesArchivo, inicio, chunk, 0, chunk.length);
                paquetes.add(chunk);
            }

            System.out.println("Archivo cargado. Total paquetes: " + totalPaquetes);

            // Retrocider N
            int base = 0;           
            int siguienteSeq = 0;
            socket.setSoTimeout(Config.TIMEOUT); // Tiempo máximo de espera

            while (base < totalPaquetes) {

                // ENVIO DE PAQUETES PERMITIDOS
                while (siguienteSeq < base + Config.VENTANA && siguienteSeq < totalPaquetes) {
                    
                    //simulacion de error
//----------------------------------------------------------------------------------------------------
/*                   if (Math.random() < 0.1) { 
                        System.out.println("[SIMULACION] Perdiendo paquete a proposito: " + siguienteSeq);
                        // se salta al siguiente ciclo sin enviar nada ya que no se recibira
                        siguienteSeq++; 
                        continue; 
                    }
*/
//-----------------------------------------------------------------------------------------------
  

                    // Preparar datos
                    byte[] data = paquetes.get(siguienteSeq);
                    ByteBuffer buff = ByteBuffer.allocate(Config.TAM_HEADER + data.length);
                    buff.putInt(siguienteSeq); // ID del paquete
                    buff.put(data);                // Datos: Audio

                    byte[] envio = buff.array();
                    DatagramPacket pkt = new DatagramPacket(envio, envio.length, ipCliente, Config.PUERTO_CLIENTE);
                    socket.send(pkt);
                    
                    // System.out.println("-> Enviado: " + siguienteSeq);
                    
                    siguienteSeq++;
                }

                // A espera de confirmacion
                try {
                    byte[] ackBytes = new byte[4];
                    DatagramPacket ackPkt = new DatagramPacket(ackBytes, ackBytes.length);
                    socket.receive(ackPkt); // Espera respuesta en estado bloqueado

                    int ack = ByteBuffer.wrap(ackPkt.getData()).getInt();
                    // System.out.println("<<< Recibido ACK: " + ack);

                    // deslizamos si el acuso de recibo es mayor a la ventana
                    if (ack >= base) {
                        base = ack + 1;
                        // Si recibimos un recibo bien la ventadna dse mueve
                    }

                } catch (SocketTimeoutException e) {
                    // MANEJO DE ERROR (RETROCEDER N)
                    // Si se acaba el tiempo y no recibimos confirmacion, se perdio en la ventana
                    System.err.println("TIMEOUT! No llego confirmacion para base " + base);
                    System.err.println("RETROCEDER N: Reenviando desde " + base);
                    
                    // Rregresamos al inicio
                    siguienteSeq = base; 
                }
            }

            // FINALIZAR
            // Enviamos un paquete especial con ID -1 para avisar al cliente que termine
            ByteBuffer fin = ByteBuffer.allocate(4);
            fin.putInt(-1);
            socket.send(new DatagramPacket(fin.array(), 4, ipCliente, Config.PUERTO_CLIENTE));
            System.out.println(" Transmision Finalizada con exito.");
            
            socket.close();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}