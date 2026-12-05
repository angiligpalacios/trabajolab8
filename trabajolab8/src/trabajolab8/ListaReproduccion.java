/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package trabajolab8;

/**
 *
 * @author ANGILI PALACIOS
 */
import java.util.ArrayList;
public class ListaReproduccion {
  private final ArrayList<Cancion> lista = new ArrayList<>();
    private Cancion elegida;

    public void agregar(Cancion c) {
        lista.add(c);
    }

    public void seleccionar(Cancion c) {
        if (c != null && lista.contains(c)) {
            elegida = c;
        }
    }

    public void eliminar(Cancion c) {
        lista.remove(c);
        if (c == elegida) {
            elegida = null;
        }
    }

    public ArrayList<Cancion> getLista() {
        return lista;
    }

    public Cancion getElegida() {
        return elegida;
    }
}
