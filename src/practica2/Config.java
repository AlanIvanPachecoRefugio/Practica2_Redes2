package practica2;

public class Config {
    // Red
    public static final int PUERTO_SERVIDOR = 9876;
    public static final int PUERTO_CLIENTE = 9877;
    public static final String HOST = "localhost";
    
    // Archivos
    public static final String RUTA_ORIGEN = "C:/Redes/cancion5_coches.mp3"; // cancion
    public static final String RUTA_DESTINO = "C:/Redes/copia_recibida.mp3"; // ruta donde se guardara
    
    // Protocolo N
    public static final int TAM_PAYLOAD = 1024; // estandar a 1KB
    public static final int TAM_HEADER = 4;     // tamaño de id
    public static final int TAM_PAQUETE = TAM_HEADER + TAM_PAYLOAD;
    public static final int VENTANA = 5;        // se envian 5 paquetes antes de esperar
    public static final int TIMEOUT = 400;      // 400ms de espera
}