package practica2;

import java.io.BufferedInputStream;
import java.io.FileInputStream;
import javazoom.jl.player.Player;

public class ReproductorMP3 {
    private Player player;

    public void reproducir(String ruta) {      
        try {
            FileInputStream fis = new FileInputStream(ruta);
            BufferedInputStream bis = new BufferedInputStream(fis);
            player = new Player(bis);
            
            System.out.println("REPRODUCIENDO (En espera de que termine la cancion)");
            player.play(); 
            
            System.out.println("Fin de la canción.");
            
        } catch (Exception e) {
            System.err.println("Error al reproducir: " + e.getMessage());
        }
    }
}