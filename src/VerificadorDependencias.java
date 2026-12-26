
import javax.swing.*;
import java.awt.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.datatransfer.StringSelection;
import java.util.List;
import java.util.concurrent.TimeUnit;
import javax.swing.table.DefaultTableCellRenderer;

public class VerificadorDependencias extends JDialog {
    private static class Dependencia {
        final String nome;
        final String uso;
        final String instalacao;
        final boolean opcional;
        final String[][] testes;
        
        Dependencia(String nome, String uso, String instalacao, boolean opcional,
                String[]... testes){
            this.nome= nome;
            this.uso= uso;
            this.instalacao= instalacao;
            this.opcional= opcional;
            this.testes= testes;
        }
    }
    
    private static String[] cmd(String... partes){
        return partes;
    }
    
    private static final Dependencia[] DEPENDENCIAS = {
        new Dependencia("FFmpeg", "Vídeo e Gif", "winget install Gyan.FFmpeg", 
                false, cmd("ffmpeg", "-version")),
        new Dependencia("FFprobe", "Informações e faixas do vídeo", "winget install Gyan.FFmpeg",
                 false, cmd("ffprobe", "-version")),
        new Dependencia("Ghostscript", "Ferramentas de PDF", "https://ghostscript.com/releases/gsdnl.html",
                false, cmd("gswin64c", "-version"), cmd("gs", "-version")),
        new Dependencia("ImageMagick", "Imagens e GIF", "winget install ImageMagick.ImageMagick", false,
                cmd("magick", "-version")),
        new Dependencia("7-Zip", "CBZ/CBR para PDF", "winget install 7zip.7zip", false, cmd("7z", "i"),
                cmd("C:\\Program FIles\\7-Zip\\7z.exe", "i")),
        new Dependencia("Python", "CBZ e TXT para PDF", "Winget install Python.Python.3.13", false, 
                cmd("python", "--version")),
        new Dependencia("img2pdf", "CBZ/CBR para PDF", "python -m pip install img2pdf", false,
                cmd("python", "-c", "import img2pdf")),
        new Dependencia("fpdf2", "TXT para PDF", "python -m pip install fpdf2", false,
                cmd("python", "-c", "import fpdf")),
        new Dependencia("Pillow", "WEBP e outros formatos em CBZ", "python -m pip install pillow", true,
                cmd("python", "-c", "import PIL")),
        new Dependencia("gifsicle", "GIF menor", "https://eternallybored.org/misc/gifsicle/", true,
                cmd("gifsicle", "--version"))
    };
    
    private final DefaultTableModel modelo= new DefaultTableModel(
    new String[]{"Status", "Programa", "Usado em"}, 0) {
        @Override
        public boolean isCellEditable(int linha, int coluna){
            return false;
        }
    };
    
    private final JTable tabela= new JTable(modelo);
    private final JTextField campoInstalacao= new JTextField();
    private final JButton btnCopiar= new JButton("Copiar");
    private final JButton btnVerificar= new JButton("Verificar novamente");
    
    public VerificadorDependencias(Frame dono) {
        super(dono, "Dependências", true);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        for (Dependencia d : DEPENDENCIAS){
            modelo.addRow(new Object[]{"", d.nome, d.uso});
        }
        tabela.setRowHeight(26);
        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabela.getTableHeader().setReorderingAllowed(false);
        tabela.getColumnModel().getColumn(0).setPreferredWidth(90);
        tabela.getColumnModel().getColumn(1).setPreferredWidth(120);
        tabela.getColumnModel().getColumn(2).setPreferredWidth(330);
        tabela.getSelectionModel().addListSelectionListener(e -> mostrarInstalacao());
        
        tabela.getColumnModel().getColumn(0).setCellRenderer(new DefaultTableCellRenderer(){
           @Override
           public Component getTableCellRendererComponent(JTable t, Object valor, boolean selecionada,
                   boolean foco, int linha, int coluna){
            super.getTableCellRendererComponent(t, valor, selecionada, foco, linha, coluna);
            Color cor= t.getForeground();
            if ("OK".equals(valor)){
                cor= new Color(46, 160, 67);
            } else if ("Faltando".equals(valor)){
                cor= new Color(218, 54, 51);
            } else if ("Opcional".equals(valor)){
                cor= new Color(191, 135, 0);
            }
            setForeground(selecionada ? t.getSelectionForeground() : cor);
            setFont(getFont().deriveFont(Font.BOLD));
            return this;
        }
    });
        
        campoInstalacao.setEditable(false);
        btnCopiar.setEnabled(false);
        btnCopiar.addActionListener(e -> Toolkit.getDefaultToolkit().getSystemClipboard()
        .setContents(new StringSelection(campoInstalacao.getText()), null));
        btnVerificar.addActionListener(e -> verificar());
        
        JPanel linhaInstalacao= new JPanel(new BorderLayout(6, 0));
        linhaInstalacao.add(new JLabel("Como instalar:"), BorderLayout.WEST);
        linhaInstalacao.add(campoInstalacao, BorderLayout.CENTER);
        linhaInstalacao.add(btnCopiar, BorderLayout.EAST);
        
        JPanel rodape= new JPanel(new BorderLayout(0, 8));
        rodape.add(linhaInstalacao, BorderLayout.NORTH);
        rodape.add(new JLabel("Depois de instalar algo, feche e abra novamente o ThreeHub"),
                BorderLayout.WEST);
        rodape.add(btnVerificar, BorderLayout.EAST);
        
        JPanel conteudo= new JPanel(new BorderLayout(0, 8));
        conteudo.setBorder(new EmptyBorder(10, 10, 10, 10));
        conteudo.add(new JScrollPane(tabela), BorderLayout.CENTER);
        conteudo.add(rodape, BorderLayout.SOUTH);
        setContentPane(conteudo);
        
        setSize(620, 440);
        setLocationRelativeTo(dono);
        verificar();
    }
    
    private void mostrarInstalacao(){
        int linha= tabela.getSelectedRow();
        campoInstalacao.setText(linha < 0 ? "" : DEPENDENCIAS[linha].instalacao);
        campoInstalacao.setCaretPosition(0);
        btnCopiar.setEnabled(linha >= 0);
    }
    
    private void verificar(){
        btnVerificar.setEnabled(false);
        for (int i=0; i< DEPENDENCIAS.length; i++){
            modelo.setValueAt("...", i, 0);
        }
        new SwingWorker<Void, Object[]>(){
            @Override
            protected Void doInBackground(){
                for (int i=0; i < DEPENDENCIAS.length; i++){
                    Dependencia d= DEPENDENCIAS[i];
                    String status= instalada(d) ? "OK" : d.opcional ? "Opcional" : "Faltando";
                    publish(new Object[]{i, status});
                }
                return null;
            }
            @Override
            protected void process(List<Object[]> resultados){
                for (Object[] r : resultados){
                    modelo.setValueAt(r[1], (Integer) r[0], 0);
                }
            }
            @Override
            protected void done(){
                btnVerificar.setEnabled(true);
            }
        }.execute();
    }
    
    private static boolean instalada(Dependencia d){
        for (String[] teste : d.testes) {
            if (funciona(teste)){
                return true;
            }
        }
        return false;
    }

    private static boolean funciona(String[] comando){
        try{
            ProcessBuilder pb = new ProcessBuilder(comando);
            pb.redirectErrorStream(true);
            pb.redirectOutput(ProcessBuilder.Redirect.DISCARD);
            Process p= pb.start();
            if (!p.waitFor(10, TimeUnit.SECONDS)){
                p.destroyForcibly();
                return false;
            }
            return p.exitValue() == 0;
        } catch (InterruptedException e){
            Thread.currentThread().interrupt();
            return false;
        } catch (Exception e){
            return false;
        }
    }
}
