import java.awt.BorderLayout;
import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTabbedPane;
import javax.swing.JTextArea;
import javax.swing.JToolBar;
import javax.swing.JTree;
import javax.swing.WindowConstants;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeModel;

import com.fasterxml.jackson.databind.ObjectMapper;

import entidades.Artista;
import entidades.Artistas;
import entidades.Cancion;

public class FrmReproductor extends JFrame {

    private JTree arbol;
    DefaultMutableTreeNode nodoRaiz;
    JLabel lblFoto;
    JPanel pnlFoto, pnlLetra;
    JTextArea txtLetra;

    public FrmReproductor() {
        setSize(600, 400);
        setTitle("Mi música");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);

        JToolBar tbArtista = new JToolBar();

        JButton btnPlay = new JButton("Play");
        btnPlay.addActionListener(e -> btnReproducir());
        tbArtista.add(btnPlay);

        JButton btnPausa = new JButton("Pausa");
        btnPausa.addActionListener(e -> ReproductorAudio.detener());
        tbArtista.add(btnPausa);

        nodoRaiz = new DefaultMutableTreeNode("Artistas");

        arbol = new JTree(new DefaultTreeModel(nodoRaiz));
        JScrollPane spArbol = new JScrollPane(arbol);

        arbol.addTreeSelectionListener(e -> {
            mostrarFoto();
            mostrarLetra();
        });

        pnlFoto = new JPanel();
        pnlLetra = new JPanel(new BorderLayout());

        lblFoto = new JLabel();
        JScrollPane spFoto = new JScrollPane(lblFoto);
        pnlFoto.add(spFoto);

        txtLetra = new JTextArea();
        txtLetra.setEditable(false);
        txtLetra.setLineWrap(true);
        txtLetra.setWrapStyleWord(true);

        JScrollPane spLetra = new JScrollPane(txtLetra);
        pnlLetra.add(spLetra, BorderLayout.CENTER);

        JTabbedPane tpDatos = new JTabbedPane();
        tpDatos.addTab("Foto", pnlFoto);
        tpDatos.addTab("Letra", pnlLetra);

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, spArbol, tpDatos);
        splitPane.setDividerLocation(250);

        getContentPane().add(tbArtista, BorderLayout.NORTH);
        getContentPane().add(splitPane, BorderLayout.CENTER);

        cargarDatos();
    }

private void cargarDatos() {
    try {

        ObjectMapper mapper = new ObjectMapper();

        FileInputStream fis = new FileInputStream("src/recursos/Musiteca.json");
        InputStreamReader isr = new InputStreamReader(fis, StandardCharsets.UTF_8);

        Artistas artistas = mapper.readValue(isr, Artistas.class);

        if (artistas.getArtistas() == null) {
            JOptionPane.showMessageDialog(this, "El JSON no tiene artistas");
            return;
        }

        nodoRaiz.removeAllChildren();

        for (Artista artista : artistas.getArtistas()) {

            DefaultMutableTreeNode nodoArtista =
                    new DefaultMutableTreeNode(artista);

            if (artista.getCanciones() != null) {
                for (Cancion c : artista.getCanciones()) {
                    nodoArtista.add(new DefaultMutableTreeNode(c));
                }
            }

            nodoRaiz.add(nodoArtista);
        }

        DefaultTreeModel modelo = (DefaultTreeModel) arbol.getModel();
        modelo.setRoot(nodoRaiz);
        modelo.reload();

        for (int i = 0; i < arbol.getRowCount(); i++) {
            arbol.expandRow(i);
        }

    } catch (Exception e) {
        e.printStackTrace();
        JOptionPane.showMessageDialog(this, "Error cargando datos");
    }
}

    private void mostrarFoto() {
        DefaultMutableTreeNode nodo =
                (DefaultMutableTreeNode) arbol.getLastSelectedPathComponent();

        if (nodo == null) return;

        if (nodo.getUserObject() instanceof Artista) {
            Artista a = (Artista) nodo.getUserObject();

            lblFoto.setIcon(new ImageIcon(
                    getClass().getResource("/img/" + a.getFoto())
            ));
        }
    }

    private void btnReproducir() {
        DefaultMutableTreeNode nodo =
                (DefaultMutableTreeNode) arbol.getLastSelectedPathComponent();

        if (nodo == null) return;

        if (nodo.getUserObject() instanceof Cancion) {
            Cancion c = (Cancion) nodo.getUserObject();

            try {
                ReproductorAudio.reproducir(
                        getClass().getResource("/audio/" + c.getArchivo())
                );
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "No se pudo reproducir");
            }
        }
    }

    private void mostrarLetra() {
        DefaultMutableTreeNode nodo =
                (DefaultMutableTreeNode) arbol.getLastSelectedPathComponent();

        if (nodo == null) return;

        if (nodo.getUserObject() instanceof Cancion) {
            Cancion c = (Cancion) nodo.getUserObject();

            try {
                BufferedReader br = new BufferedReader(
                        new InputStreamReader(
                                getClass().getResourceAsStream("/letras/" + c.getLetra()),
                                StandardCharsets.UTF_8
                        )
                );

                txtLetra.read(br, null);

            } catch (Exception e) {
                txtLetra.setText("No hay letra disponible");
            }
        }
    }
}