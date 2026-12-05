/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package trabajolab8;

/**
 *
 * @author ANGILI PALACIOS
 */
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
public class ArchivoBinario {
 private static final Path archivo = Paths.get("playlist.dat");

    public static void guardar(List<Cancion> lista) {
        try {
            ObjectOutputStream salida = new ObjectOutputStream(Files.newOutputStream(archivo));
            salida.writeObject(new ArrayList<Cancion>(lista));
            salida.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static ArrayList<Cancion> cargar() {
        ArrayList<Cancion> lista = new ArrayList<Cancion>();
        if (Files.notExists(archivo)) {
            return lista;
        }
        try {
            ObjectInputStream entrada = new ObjectInputStream(Files.newInputStream(archivo));
            Object obj = entrada.readObject();
            entrada.close();
            if (obj instanceof List) {
                List datos = (List) obj;
                for (int i = 0; i < datos.size(); i++) {
                    if (datos.get(i) instanceof Cancion) {
                        lista.add((Cancion) datos.get(i));
                    }
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
        }
        return lista;
    }   
}
