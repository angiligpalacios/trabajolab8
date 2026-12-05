/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package trabajolab8;

/**
 *
 * @author ANGILI PALACIOS
 */
import java.io.Serializable;
public class Cancion implements Serializable{
  private static final long serialVersionUID = 1L;

    private String nombre;
    private String artista;
    private double duracion;
    private String imagen;
    private String genero;
    private String archivo;

    public Cancion(String nombre, String artista, double duracion,
                   String imagen, String genero, String archivo) {
        this.nombre = nombre;
        this.artista = artista;
        this.duracion = duracion;
        this.imagen = imagen;
        this.genero = genero;
        this.archivo = archivo;
    }

    public String getNombre() {
        return nombre;
    }

    public String getArtista() {
        return artista;
    }

    public double getDuracion() {
        return duracion;
    }

    public void setDuracion(double duracion) {
        this.duracion = duracion;
    }

    public String getImagen() {
        return imagen;
    }

    public String getGenero() {
        return genero;
    }

    public String getArchivo() {
        return archivo;
    }

    public String getTiempo() {
        if (duracion <= 0) {
            return "--:--";
        }
        int total = (int) Math.round(duracion);
        int min = total / 60;
        int seg = total % 60;
        return min + ":" + String.format("%02d", seg);
    }

    @Override
    public String toString() {
        return nombre + " — " + artista;
    }  
}
