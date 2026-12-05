/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package reproductormusica;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import javax.imageio.ImageIO;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.swing.DefaultListModel;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ListSelectionModel;
import javax.swing.Timer;
import javax.swing.filechooser.FileNameExtensionFilter;

/**
 *
 * @author Mario
 */
public class VentanaReproductor extends JFrame {

    private Reproductor reproductor = new Reproductor();
    private DefaultListModel<Cancion> modelo = new DefaultListModel<>();
    private JList<Cancion> lista;
    private JLabel imagen;
    private JLabel estado;
    private JLabel tiempo;
    private JComboBox<String> genero;
    private JButton play;
    private JButton pause;
    private JButton stop;
    private JButton add;
    private JButton select;
    private JButton remove;

    private Cancion actual;
    private boolean pausado = false;

    public VentanaReproductor() {
        initComponents();
        setLocationRelativeTo(null);
        Timer timer = new Timer(300, new ActionListener() {
            public void actionPerformed(ActionEvent evt) {
                actualizar();
            }
        });
        timer.start();
    }

    private void initComponents() {
        setTitle("Reproductor de Musica");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(700, 640);
        setLayout(new BorderLayout(10, 10));

        imagen = new JLabel("Sin cancion", JLabel.CENTER);
        imagen.setPreferredSize(new Dimension(300, 300));

        lista = new JList<>(modelo);
        lista.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scroll = new JScrollPane(lista);
        scroll.setPreferredSize(new Dimension(300, 240));

        estado = new JLabel("Sin cancion seleccionada", JLabel.CENTER);
        tiempo = new JLabel("00:00 / 00:00", JLabel.CENTER);

        genero = new JComboBox<>();
        genero.addItem("Pop");
        genero.addItem("Rock");
        genero.addItem("Electronica");
        genero.addItem("Clasica");
        genero.addItem("Reggaeton");
        genero.addItem("Salsa");
        genero.addItem("Hip Hop");
        genero.addItem("Otro");

        play = new JButton("Play");
        pause = new JButton("Pause");
        stop = new JButton("Stop");
        add = new JButton("Add");
        select = new JButton("Select");
        remove = new JButton("Remove");

        play.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent evt) {
                playActionPerformed(evt);
            }
        });
        pause.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent evt) {
                pauseActionPerformed(evt);
            }
        });
        stop.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent evt) {
                stopActionPerformed(evt);
            }
        });
        add.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent evt) {
                addActionPerformed(evt);
            }
        });
        select.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent evt) {
                selectActionPerformed(evt);
            }
        });
        remove.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent evt) {
                removeActionPerformed(evt);
            }
        });

        JPanel botones = new JPanel(new GridLayout(2, 3, 5, 5));
        botones.add(play);
        botones.add(pause);
        botones.add(stop);
        botones.add(add);
        botones.add(select);
        botones.add(remove);

        JPanel info = new JPanel(new GridLayout(2, 1));
        info.add(estado);
        info.add(tiempo);

        JPanel sur = new JPanel(new BorderLayout(5, 5));
        sur.add(info, BorderLayout.NORTH);
        sur.add(genero, BorderLayout.CENTER);
        sur.add(botones, BorderLayout.SOUTH);

        add(imagen, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
        add(sur, BorderLayout.SOUTH);
    }

    private void playActionPerformed(ActionEvent evt) {
        if (pausado) {
            reproductor.reanudar();
            pausado = false;
        } else {
            Cancion cancion = lista.getSelectedValue();
            if (cancion == null) {
                cancion = actual;
            }
            if (cancion == null) {
                JOptionPane.showMessageDialog(this, "Seleccione una cancion de la lista.");
                return;
            }
            reproductor.reproducir(cancion);
            actual = cancion;
            mostrarImagen(cancion);
        }
        actualizar();
    }

    private void pauseActionPerformed(ActionEvent evt) {
        reproductor.pausar();
        pausado = true;
        actualizar();
    }

    private void stopActionPerformed(ActionEvent evt) {
        reproductor.detener();
        pausado = false;
        actualizar();
    }

    private void addActionPerformed(ActionEvent evt) {
        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle("Seleccionar cancion");
        fc.setFileFilter(new FileNameExtensionFilter("Archivos de audio", "mp3", "wav", "aac", "ogg", "flac"));
        if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File f = fc.getSelectedFile();
            Cancion cancion = new Cancion();
            String nombre = f.getName();
            int punto = nombre.lastIndexOf('.');
            if (punto > 0) {
                nombre = nombre.substring(0, punto);
            }
            cancion.setNombre(nombre);
            cancion.setArtista("Artista desconocido");
            cancion.setGenero(genero.getSelectedItem().toString());
            cancion.setArchivo(f.getAbsolutePath());
            cancion.setDuracion(duracion(f));
            cancion.setImagen(pedirImagen());
            modelo.addElement(cancion);
            lista.setSelectedIndex(modelo.size() - 1);
            actualizar();
        }
    }

    private void selectActionPerformed(ActionEvent evt) {
        Cancion cancion = lista.getSelectedValue();
        if (cancion != null) {
            reproductor.reproducir(cancion);
            actual = cancion;
            pausado = false;
            mostrarImagen(cancion);
            actualizar();
        }
    }

    private void removeActionPerformed(ActionEvent evt) {
        int indice = lista.getSelectedIndex();
        if (indice < 0) {
            return;
        }
        Cancion cancion = modelo.remove(indice);
        if (cancion == actual) {
            reproductor.detener();
            actual = null;
            pausado = false;
            imagen.setIcon(null);
            imagen.setText("Sin cancion");
        }
        actualizar();
    }

    private String pedirImagen() {
        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle("Seleccionar imagen");
        fc.setFileFilter(new FileNameExtensionFilter("Imagenes", "jpg", "jpeg", "png", "gif"));
        if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            return fc.getSelectedFile().getAbsolutePath();
        }
        return null;
    }

    private void mostrarImagen(Cancion cancion) {
        if (cancion.getImagen() == null) {
            imagen.setIcon(null);
            imagen.setText("Sin imagen");
            return;
        }
        try {
            Image img = ImageIO.read(new File(cancion.getImagen()));
            img = img.getScaledInstance(300, 300, Image.SCALE_SMOOTH);
            imagen.setIcon(new ImageIcon(img));
            imagen.setText("");
        } catch (Exception e) {
            imagen.setIcon(null);
            imagen.setText("Sin imagen");
        }
    }

    private void actualizar() {
        if (reproductor.estaReproduciendo()) {
            estado.setText("Reproduciendo: " + nombreActual());
        } else if (pausado) {
            estado.setText("Pausa: " + nombreActual());
        } else if (actual != null) {
            estado.setText("Detenida: " + actual.getNombre());
        } else {
            estado.setText("Sin cancion seleccionada");
        }
        tiempo.setText(formato(reproductor.getPosicion()) + " / " + formato(reproductor.getDuracion()));
    }

    private String nombreActual() {
        if (actual == null) {
            return "";
        }
        return actual.getNombre();
    }

    private String formato(double segundos) {
        int s = (int) segundos;
        int m = s / 60;
        s = s % 60;
        return String.format("%02d:%02d", m, s);
    }

    private double duracion(File archivo) {
        try {
            AudioInputStream audio = AudioSystem.getAudioInputStream(archivo);
            return audio.getFrameLength() / audio.getFormat().getFrameRate();
        } catch (Exception e) {
            return 0;
        }
    }
}
