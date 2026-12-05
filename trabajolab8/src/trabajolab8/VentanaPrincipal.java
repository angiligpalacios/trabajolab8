/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package trabajolab8;

/**
 *
 * @author ANGILI PALACIOS
 */
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.util.ArrayList;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.Timer;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.filechooser.FileNameExtensionFilter;

public class VentanaPrincipal extends JFrame {
    private ListaReproduccion lista = new ListaReproduccion();
    private Reproductor reproductor = new Reproductor();
    private DefaultListModel<Cancion> modelo = new DefaultListModel<Cancion>();
    private JList<Cancion> vista = new JList<Cancion>(modelo);

    private JLabel foto = new JLabel("Sin imagen", JLabel.CENTER);
    private JLabel lblNombre = new JLabel("Ninguna canción");
    private JLabel lblArtista = new JLabel("Artista  —");
    private JLabel lblGenero = new JLabel("Género  —");
    private JLabel lblDuracion = new JLabel("Duración  —");
    private JLabel lblTiempo = new JLabel("0:00");
    private JProgressBar barra = new JProgressBar(0, 1000);

    private JButton btnPlay = nuevoBoton("Play", true);
    private JButton btnPause = nuevoBoton("Pause", false);
    private JButton btnStop = nuevoBoton("Stop", false);
    private JButton btnAdd = nuevoBoton("Add", false);
    private JButton btnSelect = nuevoBoton("Select", false);
    private JButton btnRemove = nuevoBoton("Remove", false);

    public VentanaPrincipal() {
        setTitle("Reproductor");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(860, 620));
        setSize(980, 660);
        setLocationRelativeTo(null);

        vista.setCellRenderer(new DefaultListCellRenderer() {
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean sel, boolean focus) {
                JLabel lbl = (JLabel) super.getListCellRendererComponent(list, value, index, sel, focus);
                if (value instanceof Cancion) {
                    Cancion c = (Cancion) value;
                    lbl.setText("<html>" + c.getNombre() + " · " + c.getArtista()
                            + "<br>" + c.getGenero() + " · " + c.getTiempo() + "</html>");
                }
                lbl.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
                if (!sel) {
                    lbl.setBackground(new Color(251, 250, 247));
                    lbl.setForeground(new Color(28, 25, 23));
                } else {
                    lbl.setBackground(new Color(231, 225, 216));
                    lbl.setForeground(new Color(28, 25, 23));
                }
                return lbl;
            }
        });
        vista.setFixedCellHeight(52);

        reproductor.setAlFin(new Runnable() {
            public void run() {
                parar();
            }
        });
        reproductor.setAlFallo(new Runnable() {
            public void run() {
                parar();
                avisar("No se pudo reproducir ese archivo.");
            }
        });

        ArrayListCargar();
        ponerEventos();
        revisarBotones();

        Timer reloj = new Timer(200, new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                mover();
            }
        });
        reloj.start();

        add(crearPantalla());
        setVisible(true);
    }

    private void ArrayListCargar() {
        ArrayList<Cancion> guardadas = ArchivoBinario.cargar();
        for (int i = 0; i < guardadas.size(); i++) {
            Cancion c = guardadas.get(i);
            lista.agregar(c);
            modelo.addElement(c);
        }
    }

    private JPanel crearPantalla() {
        JLabel titulo = new JLabel("Reproductor");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 13));
        titulo.setForeground(new Color(110, 104, 95));

        JPanel cuerpo = new JPanel(new GridLayout(1, 2, 36, 0));
        cuerpo.setOpaque(false);
        cuerpo.add(cajaMusica());
        cuerpo.add(cajaLista());

        JPanel raiz = new JPanel(new BorderLayout(0, 18));
        raiz.setBorder(BorderFactory.createEmptyBorder(28, 32, 28, 32));
        raiz.setBackground(new Color(243, 241, 236));
        raiz.add(titulo, BorderLayout.NORTH);
        raiz.add(cuerpo, BorderLayout.CENTER);
        return raiz;
    }

    private JPanel cajaMusica() {
        foto.setPreferredSize(new Dimension(280, 280));
        foto.setMinimumSize(new Dimension(280, 280));
        foto.setMaximumSize(new Dimension(280, 280));
        foto.setOpaque(true);
        foto.setBackground(new Color(231, 225, 216));
        foto.setForeground(new Color(110, 104, 95));
        foto.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        foto.setAlignmentX(Component.LEFT_ALIGNMENT);

        estiloDato(lblNombre, 26, new Color(28, 25, 23));
        estiloDato(lblArtista, 14, new Color(110, 104, 95));
        estiloDato(lblGenero, 14, new Color(110, 104, 95));
        estiloDato(lblDuracion, 14, new Color(110, 104, 95));
        estiloDato(lblTiempo, 12, new Color(110, 104, 95));

        barra.setValue(0);
        barra.setForeground(new Color(194, 65, 12));
        barra.setBackground(new Color(228, 221, 212));
        barra.setPreferredSize(new Dimension(420, 10));
        barra.setMaximumSize(new Dimension(420, 10));
        barra.setAlignmentX(Component.LEFT_ALIGNMENT);
        barra.setBorderPainted(false);

        JPanel fila1 = fila(btnPlay, btnPause, btnStop);
        JPanel fila2 = fila(btnAdd, btnSelect, btnRemove);

        JPanel caja = new JPanel();
        caja.setLayout(new BoxLayout(caja, BoxLayout.Y_AXIS));
        caja.setOpaque(false);
        caja.add(foto);
        caja.add(Box.createVerticalStrut(14));
        caja.add(lblNombre);
        caja.add(Box.createVerticalStrut(6));
        caja.add(lblArtista);
        caja.add(Box.createVerticalStrut(4));
        caja.add(lblGenero);
        caja.add(Box.createVerticalStrut(4));
        caja.add(lblDuracion);
        caja.add(Box.createVerticalStrut(12));
        caja.add(barra);
        caja.add(Box.createVerticalStrut(4));
        caja.add(lblTiempo);
        caja.add(Box.createVerticalStrut(12));
        caja.add(fila1);
        caja.add(Box.createVerticalStrut(8));
        caja.add(fila2);
        return caja;
    }

    private JPanel cajaLista() {
        JLabel titulo = new JLabel("Lista de reproducción");
        titulo.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        titulo.setForeground(new Color(28, 25, 23));
        titulo.setAlignmentX(Component.LEFT_ALIGNMENT);

        vista.setBackground(new Color(251, 250, 247));
        vista.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        JScrollPane scroll = new JScrollPane(vista);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(228, 221, 212)));
        scroll.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel caja = new JPanel(new BorderLayout(0, 12));
        caja.setOpaque(false);
        caja.add(titulo, BorderLayout.NORTH);
        caja.add(scroll, BorderLayout.CENTER);
        return caja;
    }

    private void ponerEventos() {
        btnAdd.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                agregar();
            }
        });
        btnSelect.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                seleccionar();
            }
        });
        btnRemove.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                eliminar();
            }
        });
        btnPlay.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                if (lista.getElegida() == null) {
                    seleccionar();
                }
                Cancion c = lista.getElegida();
                if (c == null) {
                    return;
                }
                mostrar(c);
                reproductor.play(c);
                int i = modelo.indexOf(c);
                if (i >= 0) {
                    modelo.setElementAt(c, i);
                }
                revisarBotones();
            }
        });
        btnPause.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                reproductor.pause();
                revisarBotones();
            }
        });
        btnStop.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                reproductor.stop();
                barra.setValue(0);
                lblTiempo.setText("0:00");
                revisarBotones();
            }
        });
        vista.addListSelectionListener(new ListSelectionListener() {
            public void valueChanged(ListSelectionEvent e) {
                if (!e.getValueIsAdjusting()) {
                    revisarBotones();
                }
            }
        });
    }

    private void agregar() {
        JFileChooser buscador = new JFileChooser();
        buscador.setDialogTitle("Agregar canción");
        buscador.setFileFilter(new FileNameExtensionFilter("Audio", "mp3", "wav", "aiff", "au"));
        if (buscador.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File archivo = buscador.getSelectedFile();

        JTextField txtNombre = new JTextField(quitarExtension(archivo.getName()));
        JTextField txtArtista = new JTextField();
        JTextField txtGenero = new JTextField();
        JLabel lblFoto = new JLabel("Sin imagen");
        final File[] fotoElegida = new File[1];
        JButton btnFoto = new JButton("Imagen");
        btnFoto.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                JFileChooser buscadorFoto = new JFileChooser();
                buscadorFoto.setDialogTitle("Imagen del álbum");
                buscadorFoto.setFileFilter(new FileNameExtensionFilter("Imagen", "png", "jpg", "jpeg"));
                if (buscadorFoto.showOpenDialog(VentanaPrincipal.this) == JFileChooser.APPROVE_OPTION) {
                    fotoElegida[0] = buscadorFoto.getSelectedFile();
                    lblFoto.setText(fotoElegida[0].getName());
                }
            }
        });

        JPanel form = new JPanel(new GridLayout(0, 1, 4, 4));
        form.add(new JLabel("Nombre"));
        form.add(txtNombre);
        form.add(new JLabel("Artista"));
        form.add(txtArtista);
        form.add(new JLabel("Género"));
        form.add(txtGenero);
        form.add(new JLabel("Imagen"));
        form.add(btnFoto);
        form.add(lblFoto);

        int respuesta = JOptionPane.showConfirmDialog(this, form, "Datos de la canción", JOptionPane.OK_CANCEL_OPTION);
        if (respuesta != JOptionPane.OK_OPTION) {
            return;
        }

        String nom = txtNombre.getText().trim();
        if (nom.length() == 0) {
            nom = quitarExtension(archivo.getName());
        }
        String art = txtArtista.getText().trim();
        if (art.length() == 0) {
            art = "Desconocido";
        }
        String gen = txtGenero.getText().trim();
        if (gen.length() == 0) {
            gen = "Sin género";
        }
        String img = null;
        if (fotoElegida[0] != null) {
            img = fotoElegida[0].getAbsolutePath();
        }

        Cancion c = new Cancion(nom, art, 0, img, gen, archivo.getAbsolutePath());
        lista.agregar(c);
        modelo.addElement(c);
        medir(c);
        ArchivoBinario.guardar(lista.getLista());
        vista.setSelectedValue(c, true);
        revisarBotones();
    }

    private void seleccionar() {
        Cancion c = vista.getSelectedValue();
        if (c == null) {
            return;
        }
        if (reproductor.getCancion() != null && reproductor.getCancion() != c) {
            reproductor.cerrar();
            barra.setValue(0);
            lblTiempo.setText("0:00");
        }
        lista.seleccionar(c);
        mostrar(c);
        revisarBotones();
    }

    private void eliminar() {
        Cancion c = vista.getSelectedValue();
        if (c == null) {
            return;
        }
        boolean sonando = reproductor.getCancion() == c;
        lista.eliminar(c);
        modelo.removeElement(c);
        if (sonando) {
            reproductor.cerrar();
            barra.setValue(0);
            lblTiempo.setText("0:00");
        }
        if (lista.getElegida() == null) {
            limpiar();
        }
        ArchivoBinario.guardar(lista.getLista());
        revisarBotones();
    }

    private void medir(Cancion c) {
        try {
            AudioInputStream entrada = Reproductor.abrir(new File(c.getArchivo()));
            Clip prueba = AudioSystem.getClip();
            prueba.open(entrada);
            c.setDuracion(prueba.getMicrosecondLength() / 1000000.0);
            prueba.close();
            entrada.close();
            int i = modelo.indexOf(c);
            if (i >= 0) {
                modelo.setElementAt(c, i);
            }
            if (c == lista.getElegida()) {
                lblDuracion.setText("Duración  " + c.getTiempo());
            }
            ArchivoBinario.guardar(lista.getLista());
        } catch (Exception e) {
        }
    }

    private void mostrar(Cancion c) {
        lblNombre.setText(c.getNombre());
        lblArtista.setText("Artista  " + c.getArtista());
        lblGenero.setText("Género  " + c.getGenero());
        lblDuracion.setText("Duración  " + c.getTiempo());
        if (c.getImagen() != null) {
            ImageIcon icono = new ImageIcon(c.getImagen());
            Image img = icono.getImage().getScaledInstance(260, 260, Image.SCALE_SMOOTH);
            foto.setIcon(new ImageIcon(img));
            foto.setText("");
        } else {
            foto.setIcon(null);
            foto.setText("Sin imagen");
        }
    }

    private void limpiar() {
        lblNombre.setText("Ninguna canción");
        lblArtista.setText("Artista  —");
        lblGenero.setText("Género  —");
        lblDuracion.setText("Duración  —");
        foto.setIcon(null);
        foto.setText("Sin imagen");
        barra.setValue(0);
        lblTiempo.setText("0:00");
    }

    private void mover() {
        if (reproductor.getEstado() != Reproductor.PLAY && reproductor.getEstado() != Reproductor.PAUSE) {
            return;
        }
        double pos = reproductor.getPosicion();
        Cancion c = reproductor.getCancion();
        double total = 0;
        if (c != null) {
            total = c.getDuracion();
        }
        if (total > 0) {
            int valor = (int) ((pos / total) * 1000);
            if (valor > 1000) {
                valor = 1000;
            }
            if (valor < 0) {
                valor = 0;
            }
            barra.setValue(valor);
        }
        lblTiempo.setText(minutos(pos));
        revisarBotones();
    }

    private void parar() {
        barra.setValue(0);
        lblTiempo.setText("0:00");
        revisarBotones();
    }

    private void revisarBotones() {
        boolean marcada = vista.getSelectedValue() != null;
        boolean hay = lista.getElegida() != null || marcada;
        btnPlay.setEnabled(hay);
        btnPause.setEnabled(reproductor.getEstado() == Reproductor.PLAY);
        btnStop.setEnabled(reproductor.getEstado() != Reproductor.STOP);
        btnSelect.setEnabled(marcada);
        btnRemove.setEnabled(marcada);
        if (hay) {
            btnPlay.setBackground(new Color(194, 65, 12));
            btnPlay.setForeground(Color.WHITE);
        } else {
            btnPlay.setBackground(new Color(210, 205, 198));
            btnPlay.setForeground(new Color(120, 115, 108));
        }
    }

    private void avisar(String msg) {
        JOptionPane.showMessageDialog(this, msg);
    }

    private JPanel fila(JButton a, JButton b, JButton c) {
        JPanel fila = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        fila.setOpaque(false);
        fila.setAlignmentX(Component.LEFT_ALIGNMENT);
        fila.setMaximumSize(new Dimension(460, 48));
        fila.add(a);
        fila.add(b);
        fila.add(c);
        return fila;
    }

    private void estiloDato(JLabel lbl, int tam, Color color) {
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, tam));
        lbl.setForeground(color);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
    }

    private JButton nuevoBoton(String t, boolean rojo) {
        JButton b = new JButton(t);
        b.setPreferredSize(new Dimension(88, 36));
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        if (rojo) {
            b.setBackground(new Color(194, 65, 12));
            b.setForeground(Color.WHITE);
            b.setOpaque(true);
            b.setBorderPainted(false);
        }
        return b;
    }

    private String quitarExtension(String nombre) {
        int punto = nombre.lastIndexOf('.');
        if (punto > 0) {
            return nombre.substring(0, punto);
        }
        return nombre;
    }

    private String minutos(double seg) {
        if (seg < 0) {
            seg = 0;
        }
        int s = (int) seg;
        return (s / 60) + ":" + String.format("%02d", s % 60);
    }
}