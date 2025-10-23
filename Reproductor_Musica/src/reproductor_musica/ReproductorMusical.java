package reproductor_musica;

// Importa librerías necesarias para GUI y manejo de audio
import java.awt.*;
import javax.swing.*;
import java.net.URL;
import javax.sound.sampled.*;

// Clase principal que extiende JFrame para crear la ventana del reproductor
public class ReproductorMusical extends javax.swing.JFrame {

    // Logger para registrar errores o información del programa
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(ReproductorMusical.class.getName());

    // Variables principales del reproductor
    private String[] nombresCanciones;   // Nombres de las canciones
    private String[] rutasCanciones;     // Rutas a los archivos .wav
    private String[] rutasImagenes;      // Rutas a las imágenes de las carátulas
    private int indiceCancionActual = 0; // Índice de la canción que se está reproduciendo
    private Clip clip;                   // Clip de audio para reproducir música
    private boolean enReproduccion = false; // Bandera que indica si la canción está en reproducción
    private boolean ladoA = true;        // Alterna entre Lado A y Lado B
    private long posicionPausada = 0;    // Guarda la posición de la canción al pausar

    // Constructor de la clase
    public ReproductorMusical() {
        initComponents();     // Inicializa los componentes gráficos
        cargarCanciones();    // Carga las canciones y carátulas según el lado
        actualizarCaratula(); // Muestra la carátula de la canción actual
    }

    // Método para cargar las canciones según el lado (A o B)
    private void cargarCanciones() {
        if (ladoA) { // Si estamos en Lado A
            nombresCanciones = new String[]{
                    "Dust - Alan Walker", "Enemy - Imagine Dragons",
                    "Headlights - Alok ft Alan Walker", "Old Habits - Alan Walker",
                    "The Drum - Alan Walker"
            };
            rutasCanciones = new String[]{
                    "/Canciones/Lado_A/Dust-Alan_Walker.wav",
                    "/Canciones/Lado_A/Enemy-Imagine_Dragons.wav",
                    "/Canciones/Lado_A/Headlights-Alok_ft_Alan_Walker.wav",
                    "/Canciones/Lado_A/Old_Habits-Alan_Walker.wav",
                    "/Canciones/Lado_A/The_Drum-Alan_Walker.wav"
            };
            rutasImagenes = new String[]{
                    "/Imagenes/Lado_A/Dust-Alan_Walker.jpg",
                    "/Imagenes/Lado_A/Enemy-Imagine_Dragons.jpg",
                    "/Imagenes/Lado_A/Headlights-Alok_ft_Alan_Walker.jpg",
                    "/Imagenes/Lado_A/Old_Habits-Alan_Walker.jpg",
                    "/Imagenes/Lado_A/The_Drum-Alan_Walker.jpg"
            };
        } else { // Si estamos en Lado B
            nombresCanciones = new String[]{
                    "Disease - Lady Gaga", "Let Down - Radiohead",
                    "Más Sencillo - Alan Sutton", "Piel - nsqk",
                    "We Never Dated - Sombr"
            };
            rutasCanciones = new String[]{
                    "/Canciones/Lado_B/Disease-Lady_Gaga.wav",
                    "/Canciones/Lado_B/Let_down-Radiohead.wav",
                    "/Canciones/Lado_B/Mas_Sencillo-Alan_Sutton.wav",
                    "/Canciones/Lado_B/Piel-nsqk.wav",
                    "/Canciones/Lado_B/We_Never_Dated-Sombr.wav"
            };
            rutasImagenes = new String[]{
                    "/Imagenes/Lado_B/Disease-Lady_Gaga.jpg",
                    "/Imagenes/Lado_B/Let_down-Radiohead.jpg",
                    "/Imagenes/Lado_B/Mas_Sencillo-Alan_Sutton.jpg",
                    "/Imagenes/Lado_B/Piel-nsqk.jpg",
                    "/Imagenes/Lado_B/We_Never_Dated-Sombr.jpg"
            };
        }

        // Limpia el ComboBox y agrega los nombres de las canciones
        jComboBox1.removeAllItems();
        for (String nombre : nombresCanciones) jComboBox1.addItem(nombre);

        indiceCancionActual = 0; // Reinicia la canción actual
        posicionPausada = 0;     // Reinicia la posición pausada
        actualizarCaratula();    // Actualiza la carátula de la primera canción
    }

    // Método para actualizar la carátula de la canción actual
    private void actualizarCaratula() {
        if (indiceCancionActual < 0 || indiceCancionActual >= rutasImagenes.length) return;

        // Carga la imagen desde los recursos
        ImageIcon icono = new ImageIcon(getClass().getResource(rutasImagenes[indiceCancionActual]));

        // Obtiene dimensiones del label o usa 200x200 por defecto
        int labelWidth = jLabel1.getWidth() > 0 ? jLabel1.getWidth() : 200;
        int labelHeight = jLabel1.getHeight() > 0 ? jLabel1.getHeight() : 200;

        Image img = icono.getImage();
        double aspectRatio = (double) img.getWidth(null) / img.getHeight(null); // Calcula proporción

        // Calcula dimensiones escaladas manteniendo proporción
        int newWidth = labelWidth;
        int newHeight = (int) (labelWidth / aspectRatio);
        if (newHeight > labelHeight) {
            newHeight = labelHeight;
            newWidth = (int) (labelHeight * aspectRatio);
        }

        // Escala la imagen y la coloca en el label
        jLabel1.setIcon(new ImageIcon(img.getScaledInstance(newWidth, newHeight, Image.SCALE_SMOOTH)));

        // Actualiza el nombre de la canción en jLabel2
        jLabel2.setText(nombresCanciones[indiceCancionActual]);
    }

    // Método para reproducir la canción actual
    private void reproducirCancion() {
        try {
            if (clip != null) { // Si hay un clip abierto, lo detiene y cierra
                clip.stop();
                clip.close();
            }

            // Obtiene URL del recurso de audio
            URL url = getClass().getResource(rutasCanciones[indiceCancionActual]);
            if (url == null) { // Si no encuentra el archivo, muestra mensaje
                JOptionPane.showMessageDialog(this, "No se encontró el archivo: " + rutasCanciones[indiceCancionActual]);
                return;
            }

            // Crea AudioInputStream y Clip para reproducir la canción
            AudioInputStream audioStream = AudioSystem.getAudioInputStream(url);
            clip = AudioSystem.getClip();
            clip.open(audioStream);

            // Si se pausó antes, continúa desde la posición pausada
            if (posicionPausada > 0) {
                clip.setMicrosecondPosition(posicionPausada);
            }

            clip.start();          // Inicia reproducción
            enReproduccion = true; // Marca que está reproduciendo
            posicionPausada = 0;   // Reinicia posición pausada

        } catch (Exception e) { // Manejo de errores
            JOptionPane.showMessageDialog(this, "Error al reproducir: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // Método para pausar o reanudar la canción
    private void pausarCancion() {
        if (clip != null && clip.isRunning()) { // Si está reproduciendo
            posicionPausada = clip.getMicrosecondPosition(); // Guarda posición
            clip.stop();                                  // Detiene clip
            enReproduccion = false;
        } else if (clip != null) { // Si estaba pausado
            clip.setMicrosecondPosition(posicionPausada); // Coloca posición guardada
            clip.start();                                 // Reanuda reproducción
            enReproduccion = true;
        }
    }
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jToggleButton1 = new javax.swing.JToggleButton();
        jComboBox1 = new javax.swing.JComboBox<>();
        jButton1 = new javax.swing.JButton();
        jButton2 = new javax.swing.JButton();
        jButton3 = new javax.swing.JButton();
        jButton4 = new javax.swing.JButton();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jPanel1.setPreferredSize(new java.awt.Dimension(200, 200));

        jToggleButton1.setText("Lado A");
        jToggleButton1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jToggleButton1ActionPerformed(evt);
            }
        });

        jComboBox1.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        jComboBox1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jComboBox1ActionPerformed(evt);
            }
        });

        jButton1.setText("Play");
        jButton1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton1ActionPerformed(evt);
            }
        });

        jButton2.setText("Pause");
        jButton2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton2ActionPerformed(evt);
            }
        });

        jButton3.setText("Next");
        jButton3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton3ActionPerformed(evt);
            }
        });

        jButton4.setText("Prev");
        jButton4.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton4ActionPerformed(evt);
            }
        });

        jLabel1.setText(".");

        jLabel2.setText("jLabel2");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(33, 33, 33)
                .addComponent(jButton4)
                .addGap(18, 18, 18)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                            .addComponent(jLabel2)
                            .addGap(122, 122, 122))
                        .addGroup(jPanel1Layout.createSequentialGroup()
                            .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                .addGroup(jPanel1Layout.createSequentialGroup()
                                    .addComponent(jToggleButton1)
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(jComboBox1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGroup(jPanel1Layout.createSequentialGroup()
                                    .addComponent(jButton1)
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 106, Short.MAX_VALUE)
                                    .addComponent(jButton2)))
                            .addGap(18, 18, 18)))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 250, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)))
                .addComponent(jButton3)
                .addContainerGap(31, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                                .addContainerGap()
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                    .addGroup(jPanel1Layout.createSequentialGroup()
                                        .addComponent(jButton4)
                                        .addGap(30, 30, 30))
                                    .addGroup(jPanel1Layout.createSequentialGroup()
                                        .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 198, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addGap(36, 36, 36)))
                                .addComponent(jLabel2)
                                .addGap(110, 110, 110))
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGap(274, 274, 274)
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                    .addComponent(jButton1)
                                    .addComponent(jButton2))
                                .addGap(69, 69, 69)))
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jToggleButton1)
                            .addComponent(jComboBox1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(185, 185, 185)
                        .addComponent(jButton3)))
                .addContainerGap(111, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, 494, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, 500, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jButton4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton4ActionPerformed
        indiceCancionActual--; // Canción anterior
        if (indiceCancionActual < 0) indiceCancionActual = rutasCanciones.length - 1;
        actualizarCaratula();
        reproducirCancion();
    }//GEN-LAST:event_jButton4ActionPerformed

    private void jComboBox1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jComboBox1ActionPerformed
        int selectedIndex = jComboBox1.getSelectedIndex();
        if (selectedIndex == -1) return;
        indiceCancionActual = selectedIndex;
        actualizarCaratula();
        reproducirCancion();
    }//GEN-LAST:event_jComboBox1ActionPerformed

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
    reproducirCancion(); // Llama al método que reproduce la canción actual
    }//GEN-LAST:event_jButton1ActionPerformed

    private void jButton2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton2ActionPerformed
    pausarCancion(); // Alterna entre pausar y reanudar la canción
    }//GEN-LAST:event_jButton2ActionPerformed

    private void jButton3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton3ActionPerformed
        indiceCancionActual++; // Siguiente canción
        if (indiceCancionActual >= rutasCanciones.length) indiceCancionActual = 0;
        actualizarCaratula();
        reproducirCancion();
    }//GEN-LAST:event_jButton3ActionPerformed

    private void jToggleButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jToggleButton1ActionPerformed
        ladoA = !ladoA;
        jToggleButton1.setText(ladoA ? "Lado A" : "Lado B");
        cargarCanciones();
        reproducirCancion();
    }//GEN-LAST:event_jToggleButton1ActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }

        java.awt.EventQueue.invokeLater(() -> new ReproductorMusical().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton2;
    private javax.swing.JButton jButton3;
    private javax.swing.JButton jButton4;
    private javax.swing.JComboBox<String> jComboBox1;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JToggleButton jToggleButton1;
    // End of variables declaration//GEN-END:variables
}
