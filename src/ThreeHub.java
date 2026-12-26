import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeCellRenderer;
import javax.swing.tree.DefaultTreeModel;
import javax.swing.tree.TreePath;
import javax.swing.tree.TreeSelectionModel;
import java.awt.*;
import java.awt.datatransfer.DataFlavor;
import java.awt.dnd.DnDConstants;
import java.awt.dnd.DropTarget;
import java.awt.dnd.DropTargetAdapter;
import java.awt.dnd.DropTargetDragEvent;
import java.awt.dnd.DropTargetDropEvent;
import java.awt.dnd.DropTargetEvent;
import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.text.Collator;
import java.util.Arrays;
import java.util.Locale;
import com.formdev.flatlaf.FlatDarkLaf;
import com.formdev.flatlaf.FlatLaf;
import com.formdev.flatlaf.FlatLightLaf;
import java.util.prefs.Preferences;
import com.formdev.flatlaf.extras.FlatSVGIcon;

public class ThreeHub extends JFrame {
    
    private static File pastaScripts(){
        try{
            File local = new File(ThreeHub.class.getProtectionDomain()
            .getCodeSource().getLocation().toURI());
            File base = local.isFile() ? local.getParentFile() : local;
            for (File d = base; d != null; d= d.getParentFile()){
                File s = new File(d, "scripts");
                if (s.isDirectory()) return s;
            }
        } catch (Exception ignorado) {}
        return new File("scripts");
    }
    
    private static class GrupoPdf {
        final List<String> arquivos;
        String saida;

        GrupoPdf(List<String> arquivos, String saida) {
            this.arquivos = arquivos;
            this.saida = saida;
        }

        @Override
        public String toString() {
            File saidaFile = new File(saida);
            return arquivos.size() + " arquivo(s) -> " + saidaFile.getName();
        }
    }

    private static class ItemFerramenta {
        final String id;
        final String rotulo;
        final Icon iconeArvore;
        final Icon iconeTitulo;

        ItemFerramenta(String id, String rotulo, String icone) {
            this.id = id;
            this.rotulo = rotulo;
            this.iconeArvore = carregarIcone(icone, TAM_ICONE_ARVORE);
            this.iconeTitulo = carregarIcone(icone, TAM_ICONE_TITULO);
        }

        @Override
        public String toString() {
            return rotulo;
        }
    }

    private static class CategoriaFerramenta {
        final String nome;
        final Icon icone;

        CategoriaFerramenta(String nome, String icone) {
            this.nome = nome;
            this.icone = carregarIcone(icone, TAM_ICONE_ARVORE);
        }

        @Override
        public String toString() {
            return nome;
        }
    }

    private static class RenderizadorFerramentas extends DefaultTreeCellRenderer {
        RenderizadorFerramentas() {
            setLeafIcon(null);
            setOpenIcon(null);
            setClosedIcon(null);
        }

        @Override
        public Component getTreeCellRendererComponent(JTree tree, Object value, boolean sel,
                boolean expanded, boolean leaf, int row, boolean hasFocus) {
            super.getTreeCellRendererComponent(tree, value, sel, expanded, leaf, row, hasFocus);
            Font base = getFont();
            setFont(leaf ? base.deriveFont(Font.PLAIN) : base.deriveFont(Font.BOLD));
            setBorder(new EmptyBorder(3, 4, 3, 4));

            Icon icone = null;
            if (value instanceof DefaultMutableTreeNode) {
                Object objeto = ((DefaultMutableTreeNode) value).getUserObject();
                if (objeto instanceof ItemFerramenta) {
                    icone = ((ItemFerramenta) objeto).iconeArvore;
                } else if (objeto instanceof CategoriaFerramenta) {
                    icone = ((CategoriaFerramenta) objeto).icone;
                }
            }
            setIcon(icone);
            setIconTextGap(8);
            return this;
        }
    }
    
    private static final Preferences PREFS = Preferences.userNodeForPackage(ThreeHub.class);
    private static final String PREF_TEMA_ESCURO = "temaEscuro";

    private JTree arvore;
    private String ferramentaAtual;          
    private TreePath caminhoFerramentaAtual;

    private JLabel labelTitulo;
    private JPanel painelTopo;
    private JPanel linhaSaida;
    private JPanel linhaQualidade;
    private JPanel linhaExtra;
    private JPanel linhaExtra2;
    private JPanel linhaExtra3;
    private JPanel linhaExtra4;
    private JPanel linhaAjuda;
    private JButton btnAviso1;
    private JButton btnAviso2;
    private JButton btnAviso3;
    private JButton btnDuvida;
    private JButton btnDuvida2;
    private JToggleButton btnTema;

    private JLabel labelEntrada;
    private JTextField campoEntrada;
    private JButton btnEscolherEntrada;

    private CardLayout cardLayoutEntrada;
    private JPanel painelEntradaContainer;
    private static final String CARD_CAMPO = "CAMPO";
    private static final String CARD_LISTA = "LISTA";
    private DefaultListModel<String> modeloListaPastas;
    private JList<String> listaPastas;
    private JButton btnAdicionarPastas;
    private JButton btnRemoverPasta;
    private JButton btnLimparPastas;

    private static final String CARD_GRUPOS_PDF = "GRUPOS_PDF";
    private DefaultListModel<GrupoPdf> modeloGruposPdf;
    private JList<GrupoPdf> listaGruposPdf;
    private JButton btnAdicionarGrupoPdf;
    private JButton btnRemoverGrupoPdf;
    private JButton btnLimparGruposPdf;

    private static final String CARD_LISTA_PDFS = "LISTA_PDFS";
    private DefaultListModel<String> modeloListaPdfs;
    private JList<String> listaPdfs;
    private JLabel labelListaPdfs;
    private JButton btnAdicionarPdfs;
    private JButton btnRemoverPdf;
    private JButton btnLimparPdfs;

    private JLabel labelSaida;
    private JTextField campoSaida;
    private JButton btnEscolherSaida;

    private JLabel labelQualidade;
    private JComboBox<String> comboQualidade;
    
    private JPanel linhaFiltro;
    private JLabel labelFiltro;
    private JComboBox<String> comboFiltro;

    private JLabel labelExtra;
    private JTextField campoExtra;

    private JLabel labelExtra2;
    private JTextField campoExtra2;

    private JLabel labelExtra3;
    private JTextField campoExtra3;
    private JLabel labelExtra4;
    private JTextField campoExtra4;

    private JButton btnExecutar;
    private JButton btnCancelar;
    private volatile Process processoAtual;
    private volatile boolean cancelado;
    private JTextArea areaLog;
    private JProgressBar progressBar;

    private static final String FFMPEG = "FFmpeg - Comprimir vídeo";
    private static final String GHOSTSCRIPT = "Ghostscript - Comprimir PDF";
    private static final String IMAGEMAGICK = "ImageMagick - Juntar Imagens em PDF";
    private static final String EXTRAIR_FRAMES = "FFmpeg - Extrair Frames de Vídeo/GIF";
    private static final String INFO_VIDEO = "FFprobe - Informações do Vídeo";
    private static final String LEGENDAS_AUDIOS = "FFmpeg - Extrair Legendas e Áudios";
    private static final String REDIMENSIONAR = "FFmpeg - Redimensionar Vídeo";
    private static final String CRIAR_GIF = "FFmpeg - Criar GIF a partir de Imagens";
    private static final String COMPRIMIR_IMAGENS = "ImageMagick - Comprimir Imagens";
    private static final String JUNTAR_PDFS = "Ghostscript - Juntar PDFs";
    private static final String CRIAR_GIF_VIDEO = "FFmpeg - Criar GIF a partir de Vídeo";
    private static final String PDF_PARA_IMAGENS = "Ghostscript - PDF para Imagens";
    private static final String CBZ_PARA_PDF = "7-Zip + img2pdf - CBZ/CBR para PDF";
    private static final String TXT_PARA_PDF = "Python + fpdf2 - TXT para PDF";
    private static final String REDIMENSIONAR_IMAGENS = "ImageMagick - Redimensionar Imagens";
    
    private static final java.util.Map<String, String> AVISOS = java.util.Map.of(
    REDIMENSIONAR, "O Processo de melhorias para 1080p e 2160p, exigem bastante da CPU, além de consumirem mais tempo.",
    IMAGEMAGICK, "Para pdfs com mais de 200 imagens, o programa pode demorar um pouco para responder.");
    private static final String DICA_DRAG_DROP = 
            "Você também pode arrastar arquivos/pastas do Explorer direto para os campos de Entrada e Saída.";
    private static final String AVISO2 = 
            "Nomes de arquivos que contêm caracteres diferentes de letras e números, não são bem executados no programa.";
    private static final java.util.Map<String, String> AVISOS1 = java.util.Map.of(
    FFMPEG, "Caso o vídeo contenha mais de um áudio/legenda, a função manterá somente a primeira. "
            + "Nesses casos, recomenda-se extrair essas legendas e áudios na outra função.",
    REDIMENSIONAR, "Caso o vídeo contenha mais de um áudio/legenda, a função manterá somente a primeira. "
            + "Nesses casos, recomenda-se extrair essas legendas e áudios na outra função.");
    private static final String TRADUCAO_INFO_VIDEO =
            "=== Vídeo - Formato ===\n"
            + "format_name - formato do arquivo\n"
            + "duration - duração total, em segundos\n"
            + "size - tamanho do arquivo\n"
            + "codec_name - codec\n"
            + "width/height - largura/altura, em pixels\n"
            + "pix_fmt - formato de pixel\n"
            + "avg_frame_rate - taxa média de quadros\n"
            + "bit_rate - taxa de bits, em bits por segundo\n\n"
            + "=== ÁUDIO ===\n"
            + "codec_name - codec de áudio\n"
            + "sample_rate - taxa de amostragem, em Hz\n"
            + "channels - número de canais\n"
            + "bit_rate - taxa de bits do áudio, em bits por segundo";
    
    private JButton criarBotaoAjuda(String nomeIcone, String textoFallback, String aviso){
        JButton b = new JButton();
        Icon icone = carregarIcone(nomeIcone, TAM_ICONE_BOTAO);
        if (icone != null) b.setIcon(icone); else b.setText(textoFallback);
        b.setToolTipText(aviso);
        b.setFocusable(false);
        b.setMargin(new Insets(2, 6, 2, 6));
        return b;
    }
    
    private static final String[] EXTENSOES_QUADRINHOS = {"cbz", "cbr", "cb7", "zip", "rar", "7z"};

    private static final String[] QUALIDADE_FFMPEG = {
        "1 - Baixa Compressão (arquivo maior)" , "2 - Compressão Média" , "3 - Boa Compressão (padrão)" , "4 - Alta Compressão (arquivo menor)"
    };
    private static final String[] QUALIDADE_FFMPEG_VALORES = {
        "18" , "23" , "28" , "32"
    };
    private static final String[] QUALIDADE_IMAGEMAGICK = {
        "1 - Alta", "2 - Média", "3 - Baixa"
    };
    private static final String[] QUALIDADE_GHOSTSCRIPT = {
        "1 - Alta (/prepress)", "2 - Média-Alta (/printer)", "3 - Média (/ebook)",
        "4 - Média-Baixa (/screen)", "5 - Baixa (72dpi)"
    };
    private static final String[] MODO_FRAMES = {
        "1 - Todos os frames", "2 - 1 frame por segundo", "3 - Taxa personalizada"
    };
    private static final String[] MODO_INFO_VIDEO = {
        "1 - Mostrar informações na tela", "2 - Gerar arquivo JSON"
    };
    private static final String[] RESOLUCAO_REDIMENSIONAR = {
        "1 - 1080p (Full HD)", "2 - 720p (HD)", "3 - 480p (SD)", "4 - 360p",
        "5 - 240p", "6 - 144p", "7 - 2160p (4K - upscale)"
    };
    private static final String[] QUALIDADE_COMPRIMIR_IMAGENS = {
        "1 - Alta Qualidade (leve compressão)", "2 - Boa Qualidade (padrão)",
        "3 - Qualidade Média", "4 - Compressão Forte (arquivo menor)"
    };
    private static final String[] FORMATO_PDF_IMAGENS = {
        "1 - PNG (sem perdas)", "2 - JPG (arquivo menor, leve perda)"
    };
    private static final String[] QUALIDADE_COMPRIMIR_IMAGENS_VALORES = {
        "90", "75", "60", "40"
    };
    private static final String[] FONTE_TXT={
        "1 - Proporcional (Arial)", "2 - Monoespaçada (Consolas)"
    };
    private static final String[] FILTRO_IMAGENS = {
        "1 - Lanczos", "2 - Catrom", "3 - Box", "4 - Point"
    };
    private static final String[] QUALIDADE_REDIMENSIONAR_IMAGENS = {
        "1 - 95", "2 - 90 (padrão)", "3 - 75", "4 - 60"
    };

    private static final int TAM_ICONE_ARVORE = 18;
    private static final int TAM_ICONE_TITULO = 26;
    private static final int TAM_ICONE_BOTAO = 16;

    private static Icon carregarIcone(String nome, int tamanho) {
        if (nome == null) return null;
        try {
            FlatSVGIcon icone = new FlatSVGIcon("icons/" + nome + ".svg", tamanho, tamanho);
            icone.setColorFilter(new FlatSVGIcon.ColorFilter(c -> {
                int max= Math.max(c.getRed(), Math.max(c.getGreen(), c.getBlue()));
                int min= Math.min(c.getRed(), Math.min(c.getGreen(), c.getBlue()));
                boolean neutra = (max - min) < 30; //preto, cinza ou branco
                return neutra ? UIManager.getColor("Label.Foreground") : c;
            }));
            return icone;
        } catch (Throwable ex) {
            return null;
        }
    }

    public ThreeHub() {
        setTitle("ThreeHub");
        setIconImage(new javax.swing.ImageIcon(getClass().getResource("icons/app.png")).getImage());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 700);
        setMinimumSize(new Dimension(820, 560));
        setLocationRelativeTo(null);

        initComponents();
    }

    private JTree criarArvoreFerramentas() {
        DefaultMutableTreeNode raiz = new DefaultMutableTreeNode("Ferramentas");

        raiz.add(categoria("Vídeo", "video",
                new ItemFerramenta(FFMPEG, "Comprimir vídeo", "minimize-2"),
                new ItemFerramenta(REDIMENSIONAR, "Redimensionar vídeo", "scalingB"),
                new ItemFerramenta(EXTRAIR_FRAMES, "Extrair frames", "film"),
                new ItemFerramenta(LEGENDAS_AUDIOS, "Extrair legendas e áudios", "captions"),
                new ItemFerramenta(INFO_VIDEO, "Informações do vídeo", "info"),
                new ItemFerramenta(CRIAR_GIF_VIDEO, "Criar GIF a partir de vídeo", "clapperboard")));

        raiz.add(categoria("PDF", "file-text",
                new ItemFerramenta(GHOSTSCRIPT, "Comprimir PDF", "file-down"),
                new ItemFerramenta(JUNTAR_PDFS, "Juntar PDFs", "combine"),
                new ItemFerramenta(PDF_PARA_IMAGENS, "PDF para imagens", "file-image"),
                new ItemFerramenta(IMAGEMAGICK, "Juntar imagens em PDF", "file-stack"),
                new ItemFerramenta(CBZ_PARA_PDF, "CBZ/CBR para PDF", "book-open"),
                new ItemFerramenta(TXT_PARA_PDF, "TXT para PDF", "file-text")));

        raiz.add(categoria("Imagem", "image",
                new ItemFerramenta(COMPRIMIR_IMAGENS, "Comprimir imagens", "image-down"),
                new ItemFerramenta(CRIAR_GIF, "Criar GIF a partir de imagens", "image-play"),
                new ItemFerramenta(REDIMENSIONAR_IMAGENS, "Redimensionar imagens", "scalingA")));

        JTree tree = new JTree(new DefaultTreeModel(raiz));
        tree.setRootVisible(false);
        tree.setShowsRootHandles(true);
        tree.setRowHeight(28);
        tree.setToggleClickCount(1);
        tree.setCellRenderer(new RenderizadorFerramentas());
        tree.getSelectionModel().setSelectionMode(TreeSelectionModel.SINGLE_TREE_SELECTION);

        for (int i = 0; i < tree.getRowCount(); i++) {
            tree.expandRow(i);
        }
        return tree;
    }

    private DefaultMutableTreeNode categoria(String nome, String icone, ItemFerramenta... itens){
        DefaultMutableTreeNode no = new DefaultMutableTreeNode(new CategoriaFerramenta(nome, icone));
        Collator col = Collator.getInstance(new Locale("pt", "BR"));
        col.setStrength(Collator.PRIMARY);
        Arrays.sort(itens, (a,b) -> col.compare(a.rotulo, b.rotulo));
        for (ItemFerramenta item : itens){
            no.add(new DefaultMutableTreeNode(item));
        }
        return no;
    }
    
    private void aoSelecionarNaArvore() {
        DefaultMutableTreeNode no = (DefaultMutableTreeNode) arvore.getLastSelectedPathComponent();
        if (no == null) return;

        if (!(no.getUserObject() instanceof ItemFerramenta)) {
            if (caminhoFerramentaAtual != null) {
                arvore.setSelectionPath(caminhoFerramentaAtual);
            }
            return;
        }

        ItemFerramenta item = (ItemFerramenta) no.getUserObject();
        if (item.id.equals(ferramentaAtual)) return;

        ferramentaAtual = item.id;
        caminhoFerramentaAtual = new TreePath(no.getPath());
        labelTitulo.setIcon(item.iconeTitulo);
        atualizarFormularioParaFerramenta();
    }

    
    private void selecionarFerramentaInicial() {
        DefaultMutableTreeNode raiz = (DefaultMutableTreeNode) arvore.getModel().getRoot();
        DefaultMutableTreeNode primeira = raiz.getFirstLeaf();
        arvore.setSelectionPath(new TreePath(primeira.getPath()));
    }

    private void initComponents() {
        painelTopo = new JPanel();
        painelTopo.setLayout(new BoxLayout(painelTopo, BoxLayout.Y_AXIS));
        painelTopo.setBorder(new EmptyBorder(5, 10, 5, 10));

        JPanel linhaEntrada = new JPanel(new FlowLayout(FlowLayout.LEFT));
        labelEntrada = new JLabel("Entrada:");
        campoEntrada = new JTextField(30);
        campoEntrada.setEditable(false);
        btnEscolherEntrada = new JButton("Escolher...");
        linhaEntrada.add(labelEntrada);
        linhaEntrada.add(campoEntrada);
        linhaEntrada.add(btnEscolherEntrada);

        JPanel painelListaPastas = new JPanel();
        painelListaPastas.setLayout(new BoxLayout(painelListaPastas, BoxLayout.Y_AXIS));
        painelListaPastas.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel labelListaPastas = new JLabel("Pastas com imagens:");
        labelListaPastas.setAlignmentX(Component.LEFT_ALIGNMENT);

        modeloListaPastas = new DefaultListModel<>();
        listaPastas = new JList<>(modeloListaPastas);
        listaPastas.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        listaPastas.setVisibleRowCount(5);
        JScrollPane scrollListaPastas = new JScrollPane(listaPastas);
        scrollListaPastas.setAlignmentX(Component.LEFT_ALIGNMENT);
        scrollListaPastas.setPreferredSize(new Dimension(620, 100));
        scrollListaPastas.setMaximumSize(new Dimension(620, 100));

        JPanel linhaBotoesPastas = new JPanel(new FlowLayout(FlowLayout.LEFT));
        linhaBotoesPastas.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnAdicionarPastas = new JButton("Adicionar pastas");
        btnRemoverPasta = new JButton("Remover selecionada");
        btnLimparPastas = new JButton("Limpar");
        linhaBotoesPastas.add(btnAdicionarPastas);
        linhaBotoesPastas.add(btnRemoverPasta);
        linhaBotoesPastas.add(btnLimparPastas);

        painelListaPastas.add(labelListaPastas);
        painelListaPastas.add(scrollListaPastas);
        painelListaPastas.add(linhaBotoesPastas);

        JPanel painelGruposPdf = new JPanel();
        painelGruposPdf.setLayout(new BoxLayout(painelGruposPdf, BoxLayout.Y_AXIS));
        painelGruposPdf.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel labelGruposPdf = new JLabel("Grupos de PDFs (cada grupo vira um PDF final):");
        labelGruposPdf.setAlignmentX(Component.LEFT_ALIGNMENT);

        modeloGruposPdf = new DefaultListModel<>();
        listaGruposPdf = new JList<>(modeloGruposPdf);
        listaGruposPdf.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        listaGruposPdf.setVisibleRowCount(5);
        JScrollPane scrollGruposPdf = new JScrollPane(listaGruposPdf);
        scrollGruposPdf.setAlignmentX(Component.LEFT_ALIGNMENT);
        scrollGruposPdf.setPreferredSize(new Dimension(620, 100));
        scrollGruposPdf.setMaximumSize(new Dimension(620, 100));

        JPanel linhaBotoesGruposPdf = new JPanel(new FlowLayout(FlowLayout.LEFT));
        linhaBotoesGruposPdf.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnAdicionarGrupoPdf = new JButton("Adicionar grupo...");
        btnRemoverGrupoPdf = new JButton("Remover selecionado");
        btnLimparGruposPdf = new JButton("Limpar");
        linhaBotoesGruposPdf.add(btnAdicionarGrupoPdf);
        linhaBotoesGruposPdf.add(btnRemoverGrupoPdf);
        linhaBotoesGruposPdf.add(btnLimparGruposPdf);

        painelGruposPdf.add(labelGruposPdf);
        painelGruposPdf.add(scrollGruposPdf);
        painelGruposPdf.add(linhaBotoesGruposPdf);

        JPanel painelListaPdfs = new JPanel();
        painelListaPdfs.setLayout(new BoxLayout(painelListaPdfs, BoxLayout.Y_AXIS));
        painelListaPdfs.setAlignmentX(Component.LEFT_ALIGNMENT);

        labelListaPdfs = new JLabel("PDFs para comprimir (cada um gera um PDF compactado):");
        labelListaPdfs.setAlignmentX(Component.LEFT_ALIGNMENT);

        modeloListaPdfs = new DefaultListModel<>();
        listaPdfs = new JList<>(modeloListaPdfs);
        listaPdfs.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        listaPdfs.setVisibleRowCount(5);
        JScrollPane scrollListaPdfs = new JScrollPane(listaPdfs);
        scrollListaPdfs.setAlignmentX(Component.LEFT_ALIGNMENT);
        scrollListaPdfs.setPreferredSize(new Dimension(620, 100));
        scrollListaPdfs.setMaximumSize(new Dimension(620, 100));

        JPanel linhaBotoesPdfs = new JPanel(new FlowLayout(FlowLayout.LEFT));
        linhaBotoesPdfs.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnAdicionarPdfs = new JButton("Adicionar arquivos...");
        btnRemoverPdf = new JButton("Remover selecionados");
        btnLimparPdfs = new JButton("Limpar");
        linhaBotoesPdfs.add(btnAdicionarPdfs);
        linhaBotoesPdfs.add(btnRemoverPdf);
        linhaBotoesPdfs.add(btnLimparPdfs);

        painelListaPdfs.add(labelListaPdfs);
        painelListaPdfs.add(scrollListaPdfs);
        painelListaPdfs.add(linhaBotoesPdfs);

        cardLayoutEntrada = new CardLayout();
        painelEntradaContainer = new JPanel(cardLayoutEntrada);
        painelEntradaContainer.add(linhaEntrada, CARD_CAMPO);
        painelEntradaContainer.add(painelListaPastas, CARD_LISTA);
        painelEntradaContainer.add(painelGruposPdf, CARD_GRUPOS_PDF);
        painelEntradaContainer.add(painelListaPdfs, CARD_LISTA_PDFS);

        linhaSaida = new JPanel(new FlowLayout(FlowLayout.LEFT));
        labelSaida = new JLabel("Saída:");
        campoSaida = new JTextField(30);
        campoSaida.setEditable(false);
        btnEscolherSaida = new JButton("Escolher...");
        linhaSaida.add(labelSaida);
        linhaSaida.add(campoSaida);
        linhaSaida.add(btnEscolherSaida);

        linhaQualidade = new JPanel(new FlowLayout(FlowLayout.LEFT));
        labelQualidade = new JLabel("Qualidade:");
        comboQualidade = new JComboBox<>();
        linhaQualidade.add(labelQualidade);
        linhaQualidade.add(comboQualidade);
        
        linhaFiltro= new JPanel(new FlowLayout(FlowLayout.LEFT));
        labelFiltro= new JLabel("Filtro:");
        comboFiltro= new JComboBox<>(FILTRO_IMAGENS);
        linhaFiltro.add(labelFiltro);
        linhaFiltro.add(comboFiltro);

        linhaExtra = new JPanel(new FlowLayout(FlowLayout.LEFT));
        labelExtra = new JLabel("FPS personalizado:");
        campoExtra = new JTextField(10);
        linhaExtra.add(labelExtra);
        linhaExtra.add(campoExtra);

        linhaExtra2 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        labelExtra2 = new JLabel("Largura (opcional):");
        campoExtra2 = new JTextField(10);
        linhaExtra2.add(labelExtra2);
        linhaExtra2.add(campoExtra2);

        linhaExtra3 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        labelExtra3 = new JLabel("FPS:");
        campoExtra3 = new JTextField(10);
        linhaExtra3.add(labelExtra3);
        linhaExtra3.add(campoExtra3);

        linhaExtra4 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        labelExtra4 = new JLabel("Largura em pixels (opcional):");
        campoExtra4 = new JTextField(10);
        linhaExtra4.add(labelExtra4);
        linhaExtra4.add(campoExtra4);
   
        linhaAjuda = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        linhaAjuda.setBorder(new EmptyBorder(0, 5, 5, 0));
            
        btnAviso1 = criarBotaoAjuda("triangle-alert", "!", "Desempenho/Limites");
        btnDuvida = criarBotaoAjuda("circle-help", "?", "Arrastar e soltar");
        btnAviso2 = criarBotaoAjuda("triangle-alert", "!", "Nomes de arquivos");
        btnDuvida2 = criarBotaoAjuda("circle-help", "?", "Tradução das Informações");
        btnAviso3 = criarBotaoAjuda("triangle-alert", "!", "Áudios e Legendas");
        linhaAjuda.add(btnAviso1);
        linhaAjuda.add(btnAviso2);
        linhaAjuda.add(btnAviso3);
        linhaAjuda.add(btnDuvida);
        linhaAjuda.add(btnDuvida2);
        
        painelTopo.add(painelEntradaContainer);
        painelTopo.add(linhaSaida);
        painelTopo.add(linhaAjuda);
        painelTopo.add(linhaQualidade);
        painelTopo.add(linhaFiltro);
        painelTopo.add(linhaExtra);
        painelTopo.add(linhaExtra2);
        painelTopo.add(linhaExtra3);
        painelTopo.add(linhaExtra4);
        
        labelTitulo = new JLabel(" ");
        labelTitulo.setFont(labelTitulo.getFont().deriveFont(Font.BOLD, 18f));
        labelTitulo.setBorder(new EmptyBorder(12, 15, 8, 10));
        labelTitulo.setIconTextGap(10);
        JPanel cabecalhoForm = new JPanel(new BorderLayout());
        cabecalhoForm.add(labelTitulo, BorderLayout.CENTER);
        cabecalhoForm.add(new JSeparator(), BorderLayout.SOUTH);
        
        btnTema = new JToggleButton();
        btnTema.setSelected(PREFS.getBoolean(PREF_TEMA_ESCURO, false));
        btnTema.setFocusable(false);
        btnTema.setToolTipText("Alternar tema claro/escuro");
        atualizarIconeTema();
        btnTema.addActionListener(e -> alternarTema());
        
        JPanel ladoDireitoCabecalho = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 8));
        ladoDireitoCabecalho.setOpaque(false);
        JButton btnDependencias= new JButton("Dependências");
        btnDependencias.setFocusable(false);
        btnDependencias.addActionListener(e -> new VerificadorDependencias(this).setVisible(true));
        ladoDireitoCabecalho.add(btnDependencias);
        ladoDireitoCabecalho.add(btnTema);
        cabecalhoForm.add(ladoDireitoCabecalho, BorderLayout.EAST);

        JPanel conteudoForm = new JPanel(new BorderLayout());
        conteudoForm.add(painelTopo, BorderLayout.NORTH);
        JScrollPane scrollForm = new JScrollPane(conteudoForm);
        scrollForm.setBorder(BorderFactory.createEmptyBorder());
        scrollForm.getVerticalScrollBar().setUnitIncrement(16);

        JPanel rodapeForm = new JPanel(new FlowLayout(FlowLayout.LEFT));
        rodapeForm.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, UIManager.getColor("Component.borderColor")),
                new EmptyBorder(4, 10, 4, 10)));
        btnExecutar = new JButton("Executar");
        btnExecutar.setIcon(carregarIcone("play", TAM_ICONE_BOTAO));
        btnExecutar.setIconTextGap(6);
        rodapeForm.add(btnExecutar);
        
        btnCancelar= new JButton("Cancelar");
        Icon iconeCancelar= carregarIcone("cancel", TAM_ICONE_BOTAO);
        btnCancelar.setIcon(iconeCancelar);
        btnCancelar.setDisabledIcon(iconeCancelar);
        btnCancelar.setIconTextGap(6);
        btnCancelar.setEnabled(false);
        btnCancelar.addActionListener(e -> cancelarExecucao());
        rodapeForm.add(btnCancelar);

        JPanel painelFormulario = new JPanel(new BorderLayout());
        painelFormulario.add(cabecalhoForm, BorderLayout.NORTH);
        painelFormulario.add(scrollForm, BorderLayout.CENTER);
        painelFormulario.add(rodapeForm, BorderLayout.SOUTH);

        areaLog = new JTextArea();
        areaLog.setEditable(false);
        areaLog.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        JScrollPane scrollLog = new JScrollPane(areaLog);
        scrollLog.setBorder(BorderFactory.createTitledBorder("Log de execução"));

        progressBar = new JProgressBar();
        progressBar.setStringPainted(true);
        progressBar.setString(" -- ");
        progressBar.setBorder(new EmptyBorder(5, 10, 10, 10));

        JPanel painelLog = new JPanel(new BorderLayout());
        painelLog.add(scrollLog, BorderLayout.CENTER);
        painelLog.add(progressBar, BorderLayout.SOUTH);

        arvore = criarArvoreFerramentas();
        JScrollPane scrollSidebar = new JScrollPane(arvore);
        scrollSidebar.setBorder(BorderFactory.createTitledBorder("Ferramentas"));
        scrollSidebar.setMinimumSize(new Dimension(170, 100));
        scrollSidebar.setPreferredSize(new Dimension(230, 100));

        JSplitPane splitDireita = new JSplitPane(JSplitPane.VERTICAL_SPLIT, painelFormulario, painelLog);
        splitDireita.setResizeWeight(0.6);
        splitDireita.setDividerLocation(400);
        splitDireita.setContinuousLayout(true);
        splitDireita.setOneTouchExpandable(true);

        JSplitPane splitPrincipal = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, scrollSidebar, splitDireita);
        splitPrincipal.setResizeWeight(0);
        splitPrincipal.setDividerLocation(230);
        splitPrincipal.setContinuousLayout(true);

        setLayout(new BorderLayout());
        add(splitPrincipal, BorderLayout.CENTER);

        arvore.addTreeSelectionListener(e -> aoSelecionarNaArvore());
        comboQualidade.addActionListener(e -> atualizarCampoExtra());
        btnEscolherEntrada.addActionListener(e -> escolherEntrada());
        btnEscolherSaida.addActionListener(e -> escolherSaida());
        btnExecutar.addActionListener(e -> btnExecutarActionPerformed());
        btnAdicionarPastas.addActionListener(e -> adicionarPastas());
        btnRemoverPasta.addActionListener(e -> removerPastaSelecionada());
        btnLimparPastas.addActionListener(e -> modeloListaPastas.clear());
        btnAdicionarGrupoPdf.addActionListener(e -> adicionarGrupoPdf());
        btnRemoverGrupoPdf.addActionListener(e -> removerGrupoPdfSelecionado());
        btnLimparGruposPdf.addActionListener(e -> modeloGruposPdf.clear());
        btnAdicionarPdfs.addActionListener(e -> adicionarPdfs());
        btnRemoverPdf.addActionListener(e -> removerPdfsSelecionados());
        btnLimparPdfs.addActionListener(e -> modeloListaPdfs.clear());
        btnAviso1.addActionListener(e -> JOptionPane.showMessageDialog(this,
                AVISOS.get(ferramentaAtual), "Aviso", JOptionPane.WARNING_MESSAGE));
        btnDuvida.addActionListener(e -> {
            String texto = DICA_DRAG_DROP;
            JOptionPane.showMessageDialog(this, texto, "Ajuda", JOptionPane.INFORMATION_MESSAGE);
        });
        btnAviso2.addActionListener(e -> {
            String texto = AVISO2;
            JOptionPane.showMessageDialog(this, texto, "Aviso", JOptionPane.WARNING_MESSAGE);
        });
        btnAviso3.addActionListener(e -> JOptionPane.showMessageDialog(this,
                AVISOS1.get(ferramentaAtual), "Aviso", JOptionPane.WARNING_MESSAGE));
        btnDuvida2.addActionListener(e -> {
            JTextArea texto = new JTextArea(TRADUCAO_INFO_VIDEO);
            texto.setEditable(false);
            texto.setOpaque(false);
            JOptionPane.showMessageDialog(this, texto, "Tradução das Informações", JOptionPane.INFORMATION_MESSAGE);
        });

        habilitarDragAndDrop(campoEntrada, this::receberEntradaArrastada);
        habilitarDragAndDrop(linhaEntrada, this::receberEntradaArrastada);
        habilitarDragAndDrop(scrollListaPastas, this::receberEntradaArrastada);
        habilitarDragAndDrop(painelListaPastas, this::receberEntradaArrastada);
        habilitarDragAndDrop(scrollGruposPdf, this::receberEntradaArrastada);
        habilitarDragAndDrop(painelGruposPdf, this::receberEntradaArrastada);
        habilitarDragAndDrop(scrollListaPdfs, this::receberEntradaArrastada);
        habilitarDragAndDrop(painelListaPdfs, this::receberEntradaArrastada);
        habilitarDragAndDrop(campoSaida, this::receberSaidaArrastada);
        habilitarDragAndDrop(linhaSaida, this::receberSaidaArrastada);

        selecionarFerramentaInicial();
    }

    private void habilitarDragAndDrop(JComponent alvo, Consumer<List<File>> aoSoltar) {
        Border bordaOriginal = alvo.getBorder();
        Border bordaDestaque = BorderFactory.createLineBorder(new Color(0, 120, 215), 2);

        new DropTarget(alvo, DnDConstants.ACTION_COPY, new DropTargetAdapter() {
            @Override
            public void dragEnter(DropTargetDragEvent dtde) {
                if (dtde.isDataFlavorSupported(DataFlavor.javaFileListFlavor)) {
                    dtde.acceptDrag(DnDConstants.ACTION_COPY);
                    alvo.setBorder(bordaDestaque);
                } else {
                    dtde.rejectDrag();
                }
            }

            @Override
            public void dragExit(DropTargetEvent dte) {
                alvo.setBorder(bordaOriginal);
            }

            @Override
            @SuppressWarnings("unchecked")
            public void drop(DropTargetDropEvent dtde) {
                alvo.setBorder(bordaOriginal);
                try {
                    if (!dtde.isDataFlavorSupported(DataFlavor.javaFileListFlavor)) {
                        dtde.rejectDrop();
                        return;
                    }
                    dtde.acceptDrop(DnDConstants.ACTION_COPY);
                    List<File> arquivos = (List<File>) dtde.getTransferable()
                            .getTransferData(DataFlavor.javaFileListFlavor);
                    dtde.dropComplete(true);
                    aoSoltar.accept(arquivos);
                } catch (Exception ex) {
                    dtde.dropComplete(false);
                    areaLog.append("[ERRO] Falha ao processar item(ns) arrastado(s): " + ex.getMessage() + "\n");
                }
            }
        }, true);
    }

    private void receberEntradaArrastada(List<File> itens) {
        if (itens.isEmpty()) return;
        String escolha = ferramentaAtual;

        if (IMAGEMAGICK.equals(escolha)) {
            int adicionadas = 0;
            for (File item : itens) {
                if (item.isDirectory()) {
                    String caminho = item.getAbsolutePath();
                    if (!modeloListaPastas.contains(caminho)) {
                        modeloListaPastas.addElement(caminho);
                        adicionadas++;
                    }
                }
            }
            if (adicionadas == 0) {
                JOptionPane.showMessageDialog(this,
                        "Solte uma ou mais PASTAS com imagens (não arquivos individuais) nesta área.",
                        "Entrada inválida", JOptionPane.WARNING_MESSAGE);
            }
            return;
        }

        if (CBZ_PARA_PDF.equals(escolha)) {
            int adicionados = 0;
            for (File item : itens) {
                if (ehArquivoQuadrinho(item)) {
                    String caminho = item.getAbsolutePath();
                    if (!modeloListaPdfs.contains(caminho)) {
                        modeloListaPdfs.addElement(caminho);
                        adicionados++;
                    }
                }
            }
            if (adicionados == 0) {
                JOptionPane.showMessageDialog(this,
                        "Solte um ou mais arquivos CBZ/CBR/CB7/ZIP/RAR/7Z (ainda não adicionados) nesta área.",
                        "Entrada inválida", JOptionPane.WARNING_MESSAGE);
            }
            return;
        }

        if (GHOSTSCRIPT.equals(escolha) || PDF_PARA_IMAGENS.equals(escolha)) {
            int adicionados = 0;
            for (File item : itens) {
                if (!item.isDirectory() && item.getName().toLowerCase().endsWith(".pdf")) {
                    String caminho = item.getAbsolutePath();
                    if (!modeloListaPdfs.contains(caminho)) {
                        modeloListaPdfs.addElement(caminho);
                        adicionados++;
                    }
                }
            }
            if (adicionados == 0) {
                JOptionPane.showMessageDialog(this,
                        "Solte um ou mais arquivos PDF (ainda não adicionados) nesta área.",
                        "Entrada inválida", JOptionPane.WARNING_MESSAGE);
            }
            return;
        }

        if (JUNTAR_PDFS.equals(escolha)) {
            List<String> pdfs = new ArrayList<>();
            for (File item : itens) {
                if (!item.isDirectory() && item.getName().toLowerCase().endsWith(".pdf")) {
                    pdfs.add(item.getAbsolutePath());
                }
            }
            if (pdfs.size() < 2) {
                JOptionPane.showMessageDialog(this,
                        "Solte pelo menos 2 arquivos PDF para formar um grupo.",
                        "Entrada inválida", JOptionPane.WARNING_MESSAGE);
                return;
            }
            criarGrupoPdfComDialogoDeSaida(pdfs);
            return;
        }
        
        if (TXT_PARA_PDF.equals(escolha)) {
            int adicionados = 0;
            for (File item : itens) {
                if (!item.isDirectory() && item.getName().toLowerCase().endsWith(".txt")) {
                    String caminho = item.getAbsolutePath();
                    if (!modeloListaPdfs.contains(caminho)) {
                        modeloListaPdfs.addElement(caminho);
                        adicionados++;
                    }
                }
            }
            if (adicionados == 0){
                JOptionPane.showMessageDialog(this,
                        "Solte um ou mais arquivos .txt (ainda não adicionados) nesta área.",
                        "Entrada inválida", JOptionPane.WARNING_MESSAGE);
            }
            return;
        }

        boolean esperaPasta = CRIAR_GIF.equals(escolha) || COMPRIMIR_IMAGENS.equals(escolha)
                || REDIMENSIONAR_IMAGENS.equals(escolha);
        File primeiro = itens.get(0);

        if (esperaPasta && !primeiro.isDirectory()) {
            JOptionPane.showMessageDialog(this,
                    "Esta ferramenta espera uma PASTA de imagens, não um arquivo.",
                    "Entrada inválida", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!esperaPasta && primeiro.isDirectory()) {
            JOptionPane.showMessageDialog(this,
                    "Esta ferramenta espera um ARQUIVO, não uma pasta.",
                    "Entrada inválida", JOptionPane.WARNING_MESSAGE);
            return;
        }

        campoEntrada.setText(primeiro.getAbsolutePath());
        if (itens.size() > 1) {
            areaLog.append("[AVISO] " + itens.size()
                    + " itens foram soltos, mas esta ferramenta aceita apenas um; usado: "
                    + primeiro.getName() + "\n");
        }
    }

    private void receberSaidaArrastada(List<File> itens) {
        if (itens.isEmpty()) return;
        File primeiro = itens.get(0);
        String escolha = ferramentaAtual;

        boolean esperaPasta = IMAGEMAGICK.equals(escolha) || EXTRAIR_FRAMES.equals(escolha)
                || GHOSTSCRIPT.equals(escolha) || LEGENDAS_AUDIOS.equals(escolha)
                || COMPRIMIR_IMAGENS.equals(escolha) || PDF_PARA_IMAGENS.equals(escolha)
                || CBZ_PARA_PDF.equals(escolha) || TXT_PARA_PDF.equals(escolha)
                || REDIMENSIONAR_IMAGENS.equals(escolha);

        if (esperaPasta && !primeiro.isDirectory()) {
            JOptionPane.showMessageDialog(this,
                    "Esta ferramenta espera uma PASTA de saída. Solte a pasta de destino, não um arquivo.",
                    "Saída inválida", JOptionPane.WARNING_MESSAGE);
            return;
        }

        campoSaida.setText(primeiro.getAbsolutePath());
    }

    private void atualizarFormularioParaFerramenta() {
        String escolha = ferramentaAtual;
        if (escolha == null) return;

        labelTitulo.setText(escolha);
        campoEntrada.setText("");
        campoSaida.setText("");
        campoExtra.setText("");
        campoExtra2.setText("");
        campoExtra3.setText("");
        campoExtra4.setText("");
        labelQualidade.setText("Qualidade:");
        labelExtra.setText("FPS personalizado:");
        labelExtra2.setVisible(false);
        campoExtra2.setVisible(false);
        labelExtra3.setVisible(false);
        campoExtra3.setVisible(false);
        labelExtra4.setVisible(false);
        campoExtra4.setVisible(false);
        labelFiltro.setVisible(false);
        comboFiltro.setVisible(false);
        modeloListaPastas.clear();
        modeloGruposPdf.clear();
        modeloListaPdfs.clear();
        cardLayoutEntrada.show(painelEntradaContainer, CARD_CAMPO);

        switch (escolha) {
            case FFMPEG -> {
                labelEntrada.setText("Vídeo de entrada:");
                labelSaida.setText("Vídeo de saída:");
                labelSaida.setVisible(true);
                campoSaida.setVisible(true);
                btnEscolherSaida.setVisible(true);
                labelQualidade.setVisible(true);
                comboQualidade.setVisible(true);
                comboQualidade.setModel(new DefaultComboBoxModel<>(QUALIDADE_FFMPEG));
                comboQualidade.setSelectedIndex(2); // 28 - Média (padrão)
            }

            case GHOSTSCRIPT -> {
                cardLayoutEntrada.show(painelEntradaContainer, CARD_LISTA_PDFS);
                labelListaPdfs.setText("PDFs para comprimir (cada um gera um PDF compactado):");
                labelSaida.setText("Pasta de saída (opcional):");
                labelSaida.setVisible(true);
                campoSaida.setVisible(true);
                btnEscolherSaida.setVisible(true);
                labelQualidade.setVisible(true);
                comboQualidade.setVisible(true);
                comboQualidade.setModel(new DefaultComboBoxModel<>(QUALIDADE_GHOSTSCRIPT));
                comboQualidade.setSelectedIndex(2); // Média (/ebook) como padrão
            }

            case IMAGEMAGICK -> {
                cardLayoutEntrada.show(painelEntradaContainer, CARD_LISTA);
                labelSaida.setText("Pasta de saída:");
                labelSaida.setVisible(true);
                campoSaida.setVisible(true);
                btnEscolherSaida.setVisible(true);
                labelQualidade.setVisible(true);
                comboQualidade.setVisible(true);
                comboQualidade.setModel(new DefaultComboBoxModel<>(QUALIDADE_IMAGEMAGICK));
                comboQualidade.setSelectedIndex(1); // Média como padrão
                labelExtra.setVisible(false);
                campoExtra.setVisible(false);
            }

            case EXTRAIR_FRAMES -> {
                labelEntrada.setText("Vídeo/GIF de entrada:");
                labelSaida.setText("Pasta de saída (opcional):");
                labelSaida.setVisible(true);
                campoSaida.setVisible(true);
                btnEscolherSaida.setVisible(true);
                labelQualidade.setText("Modo:");
                labelQualidade.setVisible(true);
                comboQualidade.setVisible(true);
                comboQualidade.setModel(new DefaultComboBoxModel<>(MODO_FRAMES));
                comboQualidade.setSelectedIndex(0); // Todos os frames como padrão
            }

            case INFO_VIDEO -> {
                labelEntrada.setText("Vídeo de entrada:");
                labelSaida.setVisible(false);
                campoSaida.setVisible(false);
                btnEscolherSaida.setVisible(false);
                labelQualidade.setText("Ação:");
                labelQualidade.setVisible(true);
                comboQualidade.setVisible(true);
                comboQualidade.setModel(new DefaultComboBoxModel<>(MODO_INFO_VIDEO));
                comboQualidade.setSelectedIndex(0); // Mostrar na tela como padrão
                labelExtra.setVisible(false);
                campoExtra.setVisible(false);
            }

            case LEGENDAS_AUDIOS -> {
                labelEntrada.setText("Vídeo de entrada:");
                labelSaida.setText("Pasta de saída (opcional):");
                labelSaida.setVisible(true);
                campoSaida.setVisible(true);
                btnEscolherSaida.setVisible(true);
                labelQualidade.setVisible(false);
                comboQualidade.setVisible(false);
                labelExtra.setVisible(false);
                campoExtra.setVisible(false);
            }

            case REDIMENSIONAR -> {
                labelEntrada.setText("Vídeo de entrada:");
                labelSaida.setText("Vídeo de saída (opcional):");
                labelSaida.setVisible(true);
                campoSaida.setVisible(true);
                btnEscolherSaida.setVisible(true);
                labelQualidade.setText("Resolução:");
                labelQualidade.setVisible(true);
                comboQualidade.setVisible(true);
                comboQualidade.setModel(new DefaultComboBoxModel<>(RESOLUCAO_REDIMENSIONAR));
                comboQualidade.setSelectedIndex(1); // 720p como padrão
                labelExtra.setVisible(false);
                campoExtra.setVisible(false);
            }

            case CRIAR_GIF -> {
                labelEntrada.setText("Pasta com imagens:");
                labelSaida.setText("GIF de saída (opcional):");
                labelSaida.setVisible(true);
                campoSaida.setVisible(true);
                btnEscolherSaida.setVisible(true);
                labelQualidade.setVisible(false);
                comboQualidade.setVisible(false);
                labelExtra.setText("FPS:");
                labelExtra.setVisible(true);
                campoExtra.setVisible(true);
                campoExtra.setText("10");
                labelExtra2.setText("Largura em pixels (opcional):");
                labelExtra2.setVisible(true);
                campoExtra2.setVisible(true);
            }

            case COMPRIMIR_IMAGENS -> {
                labelEntrada.setText("Pasta com imagens:");
                labelSaida.setText("Pasta de saída (opcional):");
                labelSaida.setVisible(true);
                campoSaida.setVisible(true);
                btnEscolherSaida.setVisible(true);
                labelQualidade.setText("Qualidade:");
                labelQualidade.setVisible(true);
                comboQualidade.setVisible(true);
                comboQualidade.setModel(new DefaultComboBoxModel<>(QUALIDADE_COMPRIMIR_IMAGENS));
                comboQualidade.setSelectedIndex(1); // Boa Qualidade (75) como padrão
                labelExtra.setVisible(false);
                campoExtra.setVisible(false);
            }

            case JUNTAR_PDFS -> {
                cardLayoutEntrada.show(painelEntradaContainer, CARD_GRUPOS_PDF);
                labelSaida.setVisible(false);
                campoSaida.setVisible(false);
                btnEscolherSaida.setVisible(false);
                labelQualidade.setVisible(false);
                comboQualidade.setVisible(false);
                labelExtra.setVisible(false);
                campoExtra.setVisible(false);
            }

            case CRIAR_GIF_VIDEO -> {
                labelEntrada.setText("Vídeo de entrada:");
                labelSaida.setText("GIF de saída (opcional):");
                labelSaida.setVisible(true);
                campoSaida.setVisible(true);
                btnEscolherSaida.setVisible(true);
                labelQualidade.setVisible(false);
                comboQualidade.setVisible(false);
                labelExtra.setText("Início (opcional, hh:mm:ss):");
                labelExtra.setVisible(true);
                campoExtra.setVisible(true);
                labelExtra2.setText("Duração em segundos (opcional):");
                labelExtra2.setVisible(true);
                campoExtra2.setVisible(true);
                labelExtra3.setText("FPS:");
                labelExtra3.setVisible(true);
                campoExtra3.setVisible(true);
                campoExtra3.setText("25");
                labelExtra4.setText("Largura em pixels (opcional):");
                labelExtra4.setVisible(true);
                campoExtra4.setVisible(true);
                campoExtra4.setText("360");
            }

            case CBZ_PARA_PDF -> {
                cardLayoutEntrada.show(painelEntradaContainer, CARD_LISTA_PDFS);
                labelListaPdfs.setText("Quadrinhos para converter (CBZ/CBR/CB7/ZIP/RAR/7Z, cada um vira um PDF):");
                labelSaida.setText("Pasta de saída (opcional):");
                labelSaida.setVisible(true);
                campoSaida.setVisible(true);
                btnEscolherSaida.setVisible(true);
                labelQualidade.setVisible(false);
                comboQualidade.setVisible(false);
                labelExtra.setVisible(false);
                campoExtra.setVisible(false);
            }

            case PDF_PARA_IMAGENS -> {
                cardLayoutEntrada.show(painelEntradaContainer, CARD_LISTA_PDFS);
                labelListaPdfs.setText("PDFs para converter (cada página vira uma imagem):");
                labelSaida.setText("Pasta de saída (opcional):");
                labelSaida.setVisible(true);
                campoSaida.setVisible(true);
                btnEscolherSaida.setVisible(true);
                labelQualidade.setText("Formato:");
                labelQualidade.setVisible(true);
                comboQualidade.setVisible(true);
                comboQualidade.setModel(new DefaultComboBoxModel<>(FORMATO_PDF_IMAGENS));
                comboQualidade.setSelectedIndex(0); // PNG como padrão
                labelExtra.setText("DPI:");
                labelExtra.setVisible(true);
                campoExtra.setVisible(true);
                campoExtra.setText("150");
            }
            case TXT_PARA_PDF ->{
                cardLayoutEntrada.show(painelEntradaContainer, CARD_LISTA_PDFS);
                labelListaPdfs.setText("Arquivos de texto (.txt) para converter (cada um vira um PDF):");
                labelSaida.setText("Pasta de saída (opcional):");
                labelSaida.setVisible(true);
                campoSaida.setVisible(true);
                btnEscolherSaida.setVisible(true);
                labelQualidade.setText("Fonte:");
                labelQualidade.setVisible(true);
                comboQualidade.setVisible(true);
                comboQualidade.setModel(new DefaultComboBoxModel<>(FONTE_TXT));
                comboQualidade.setSelectedIndex(0);
                labelExtra.setText("Tamanho da fonte:");
                labelExtra.setVisible(true);
                campoExtra.setVisible(true);
                campoExtra.setText("11");
            }
            case REDIMENSIONAR_IMAGENS ->{
                labelEntrada.setText("Pasta com imagens:");
                labelSaida.setText("Pasta de saída (opcional):");
                labelSaida.setVisible(true);
                campoSaida.setVisible(true);
                btnEscolherSaida.setVisible(true);
                labelQualidade.setVisible(true);
                comboQualidade.setVisible(true);
                comboQualidade.setModel(new DefaultComboBoxModel<>(QUALIDADE_REDIMENSIONAR_IMAGENS));
                comboQualidade.setSelectedIndex(1);
                labelFiltro.setVisible(true);
                comboFiltro.setVisible(true);
                comboFiltro.setSelectedIndex(0);
                labelExtra.setText("Largura em pixels:");
                labelExtra.setVisible(true);
                campoExtra.setVisible(true);
                campoExtra.setText("1280");
            }
        }
        atualizarCampoExtra();
    }

    private void atualizarCampoExtra() {
        String escolha = ferramentaAtual;
        if (escolha == null) return;

        if (!(CRIAR_GIF.equals(escolha) || CRIAR_GIF_VIDEO.equals(escolha)
                || PDF_PARA_IMAGENS.equals(escolha) || TXT_PARA_PDF.equals(escolha)
                || REDIMENSIONAR_IMAGENS.equals(escolha))) {
            String modo = (String) comboQualidade.getSelectedItem();
            boolean mostrar = EXTRAIR_FRAMES.equals(escolha) && modo != null && modo.startsWith("3");
            labelExtra.setVisible(mostrar);
            campoExtra.setVisible(mostrar);
        }
        atualizarVisibilidadeLinhas();
    }

    private void atualizarVisibilidadeLinhas() {
        JPanel[] linhas = {linhaSaida, linhaQualidade, linhaExtra, linhaExtra2, linhaExtra3, linhaExtra4, linhaAjuda, linhaFiltro};
        btnAviso1.setVisible(AVISOS.containsKey(ferramentaAtual));
        btnDuvida.setVisible(true);
        btnAviso2.setVisible(true);
        btnAviso3.setVisible(AVISOS1.containsKey(ferramentaAtual));
        btnDuvida2.setVisible(INFO_VIDEO.equals(ferramentaAtual));
        for (JPanel linha : linhas) {
            boolean algumVisivel = false;
            for (Component c : linha.getComponents()) {
                if (c.isVisible()) {
                    algumVisivel = true;
                    break;
                }
            }
            linha.setVisible(algumVisivel);
        }
        painelTopo.revalidate();
        painelTopo.repaint();
    }

    private void alternarTema(){
        boolean escuro = btnTema.isSelected();
        PREFS.putBoolean(PREF_TEMA_ESCURO, escuro);
        aplicarTema(escuro);
        FlatLaf.updateUI();
        atualizarIconeTema();
    }
    private void atualizarIconeTema(){
        Icon icone = carregarIcone(btnTema.isSelected() ? "sun" : "moon", TAM_ICONE_BOTAO);
        if (icone != null) btnTema.setIcon(icone);
        else btnTema.setText(btnTema.isSelected() ? "Claro" : "Escuro");
    }
        
    private void escolherEntrada() {
        String escolha = ferramentaAtual;
        JFileChooser chooser = new JFileChooser();
        chooser.setFileSelectionMode(
                (CRIAR_GIF.equals(escolha) || COMPRIMIR_IMAGENS.equals(escolha)
                        || REDIMENSIONAR_IMAGENS.equals(escolha))
                        ? JFileChooser.DIRECTORIES_ONLY : JFileChooser.FILES_ONLY);

        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            campoEntrada.setText(chooser.getSelectedFile().getAbsolutePath());
        }
    }

    private void adicionarPastas() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        chooser.setDialogTitle("Selecione uma pasta de imagens");

        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            String caminho = chooser.getSelectedFile().getAbsolutePath();
            if (!modeloListaPastas.contains(caminho)) {
                modeloListaPastas.addElement(caminho);
            }
        }
    }

    private void removerPastaSelecionada() {
        int[] indices = listaPastas.getSelectedIndices();
        for (int i = indices.length - 1; i >= 0; i--) {
            modeloListaPastas.remove(indices[i]);
        }
    }

    private void adicionarGrupoPdf() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
        chooser.setMultiSelectionEnabled(true);
        chooser.setDialogTitle("Selecione os PDFs deste grupo (2 ou mais)");
        chooser.setFileFilter(new FileNameExtensionFilter("Arquivos PDF (*.pdf)", "pdf"));

        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File[] selecionados = chooser.getSelectedFiles();
        if (selecionados.length < 2) {
            JOptionPane.showMessageDialog(this, "Selecione pelo menos 2 arquivos PDF.",
                    "Seleção inválida", JOptionPane.WARNING_MESSAGE);
            return;
        }
        List<String> pdfs = new ArrayList<>();
        for (File f : selecionados) {
            pdfs.add(f.getAbsolutePath());
        }
        criarGrupoPdfComDialogoDeSaida(pdfs);
    }

    private void criarGrupoPdfComDialogoDeSaida(List<String> pdfs) {
        JFileChooser chooserSaida = new JFileChooser();
        chooserSaida.setDialogTitle("PDF final deste grupo (" + pdfs.size() + " arquivo(s))");
        chooserSaida.setFileFilter(new FileNameExtensionFilter("Arquivos PDF (*.pdf)", "pdf"));
        chooserSaida.setSelectedFile(new File("pdf_unido.pdf"));

        if (chooserSaida.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        String saida = chooserSaida.getSelectedFile().getAbsolutePath();
        if (!saida.toLowerCase().endsWith(".pdf")) {
            saida = saida + ".pdf";
        }
        modeloGruposPdf.addElement(new GrupoPdf(pdfs, saida));
    }

    private void removerGrupoPdfSelecionado() {
        int indice = listaGruposPdf.getSelectedIndex();
        if (indice >= 0) {
            modeloGruposPdf.remove(indice);
        }
    }

    private void adicionarPdfs() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
        chooser.setMultiSelectionEnabled(true);
        if (CBZ_PARA_PDF.equals(ferramentaAtual)) {
            chooser.setDialogTitle("Selecione os arquivos CBZ/CBR/CB7 a converter");
            chooser.setFileFilter(new FileNameExtensionFilter(
                    "Quadrinhos (*.cbz, *.cbr, *.cb7, *.zip, *.rar, *.7z)", EXTENSOES_QUADRINHOS));
        }
        else if (TXT_PARA_PDF.equals(ferramentaAtual)){
            chooser.setDialogTitle("Selecione os arquivos TXT a converter");
            chooser.setFileFilter(new FileNameExtensionFilter(
                    "Texto (*.txt)", "txt"));
        }
        else {
            chooser.setDialogTitle("Selecione os PDFs a comprimir");
            chooser.setFileFilter(new FileNameExtensionFilter("Arquivos PDF (*.pdf)", "pdf"));
        }

        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        for (File f : chooser.getSelectedFiles()) {
            String caminho = f.getAbsolutePath();
            if (!modeloListaPdfs.contains(caminho)) {
                modeloListaPdfs.addElement(caminho);
            }
        }
    }

    private boolean ehArquivoQuadrinho(File f) {
        if (f.isDirectory()) return false;
        String nome = f.getName().toLowerCase();
        for (String ext : EXTENSOES_QUADRINHOS) {
            if (nome.endsWith("." + ext)) return true;
        }
        return false;
    }

    private void removerPdfsSelecionados() {
        int[] indices = listaPdfs.getSelectedIndices();
        for (int i = indices.length - 1; i >= 0; i--) {
            modeloListaPdfs.remove(indices[i]);
        }
    }

    private void escolherSaida() {
        String escolha = ferramentaAtual;
        JFileChooser chooser = new JFileChooser();

        if (IMAGEMAGICK.equals(escolha) || EXTRAIR_FRAMES.equals(escolha)
                || GHOSTSCRIPT.equals(escolha) || LEGENDAS_AUDIOS.equals(escolha)
                || COMPRIMIR_IMAGENS.equals(escolha) || PDF_PARA_IMAGENS.equals(escolha)
                || CBZ_PARA_PDF.equals(escolha) || TXT_PARA_PDF.equals(escolha)
                || REDIMENSIONAR_IMAGENS.equals(escolha)) {
            chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
            if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                campoSaida.setText(chooser.getSelectedFile().getAbsolutePath());
            }
        } else {
            if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                campoSaida.setText(chooser.getSelectedFile().getAbsolutePath());
            }
        }
    }

    private void btnExecutarActionPerformed() {
        
        String escolha = ferramentaAtual;
        if (escolha == null) {
            JOptionPane.showMessageDialog(this, "Selecione uma ferramenta na barra lateral.",
                    "Nenhuma ferramenta", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String entrada;

        if (IMAGEMAGICK.equals(escolha)) {
            List<String> pastas = new ArrayList<>();
            for (int i = 0; i < modeloListaPastas.size(); i++) {
                pastas.add(modeloListaPastas.get(i));
            }
            if (pastas.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Adicione pelo menos uma pasta de imagens.",
                        "Campo obrigatório", JOptionPane.WARNING_MESSAGE);
                return;
            }
            entrada = String.join(";", pastas);
        } else if (GHOSTSCRIPT.equals(escolha) || PDF_PARA_IMAGENS.equals(escolha)
                || CBZ_PARA_PDF.equals(escolha) || TXT_PARA_PDF.equals(escolha)) {
            if (modeloListaPdfs.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        CBZ_PARA_PDF.equals(escolha) ? "Adicione pelo menos um arquivo CBZ/CBR/CB7."
                        : TXT_PARA_PDF.equals(escolha) ? "Adicione pelo menos um arquivo .txt."
                                                     : "Adicione pelo menos um PDF.",
                        "Campo obrigatório", JOptionPane.WARNING_MESSAGE);
                return;
            }
            entrada = null; // não usado por estas ferramentas; os PDFs vêm de modeloListaPdfs
        } else if (JUNTAR_PDFS.equals(escolha)) {
            if (modeloGruposPdf.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Adicione pelo menos um grupo de PDFs para juntar.",
                        "Campo obrigatório", JOptionPane.WARNING_MESSAGE);
                return;
            }
            entrada = null; // não usado por esta ferramenta; os grupos vêm de modeloGruposPdf
        } else {
            entrada = campoEntrada.getText();
            if (entrada.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Escolha o arquivo/pasta de entrada.",
                        "Campo obrigatório", JOptionPane.WARNING_MESSAGE);
                return;
            }
        }

        String scriptPath;
        List<String> args = new ArrayList<>();
        List<List<String>> lote = new ArrayList<>();

        switch (escolha) {
            case FFMPEG: {
                String saida = campoSaida.getText();
                if (saida.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Escolha o arquivo de vídeo de saída.",
                            "Campo obrigatório", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                scriptPath = "comprimir_ffmpeg.bat";
                args.add(entrada);
                args.add(garantirExtensao(saida, ".mp4", ".mp4", ".mkv", ".mov", ".avi"));
                args.add(QUALIDADE_FFMPEG_VALORES[comboQualidade.getSelectedIndex()]);
                break;
            }
            case GHOSTSCRIPT: {
                String saida = campoSaida.getText(); // opcional - o script deve usar a pasta do PDF de entrada se vazio
                scriptPath = "comprimir_pdf_gui.bat";
                String opcaoQual = extrairOpcaoNumerica((String) comboQualidade.getSelectedItem());
                // O .bat comprime UM PDF por chamada; aqui rodamos uma chamada por PDF da lista.
                for (int i = 0; i < modeloListaPdfs.size(); i++) {
                    List<String> argsPdf = new ArrayList<>();
                    argsPdf.add(modeloListaPdfs.get(i));
                    argsPdf.add(opcaoQual);
                    argsPdf.add(saida);
                    lote.add(argsPdf);
                }
                break;
            }
            case IMAGEMAGICK: {
                String saida= campoSaida.getText();
                scriptPath = "forma_pdf_gui.bat";
                String[] pastas = entrada.split(";");
                for (String pasta : pastas) {
                    pasta = pasta.trim();
                    if (!pasta.isEmpty()) {
                        args.add(pasta);
                    }
                }
                args.add("--saida--");
                args.add(saida.isEmpty() ? "" : saida);
                args.add(extrairOpcaoNumerica((String) comboQualidade.getSelectedItem()));
                break;
            }
            case EXTRAIR_FRAMES: {
                String saida = campoSaida.getText();
                String modo = extrairOpcaoNumerica((String) comboQualidade.getSelectedItem());
                scriptPath = "extrair_frames_gui.bat";
                args.add(entrada);
                args.add(saida);
                args.add(modo);
                if ("3".equals(modo)) {
                    String fps = campoExtra.getText();
                    if (fps.isEmpty()) {
                        JOptionPane.showMessageDialog(this,
                                "Informe o valor de FPS personalizado.",
                                "Campo obrigatório", JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                    args.add(fps);
                }
                break;
            }
            case INFO_VIDEO: {
                String opcao = extrairOpcaoNumerica((String) comboQualidade.getSelectedItem());
                scriptPath = "informacoes_gui.bat";
                args.add(entrada);
                args.add(opcao);
                break;
            }
            case LEGENDAS_AUDIOS: {
                String saida = campoSaida.getText(); 
                scriptPath = "extrair_legendas_audios_gui.bat";
                args.add(entrada);
                args.add(saida);
                break;
            }
            case REDIMENSIONAR: {
                String saida = campoSaida.getText(); 
                String opcao = extrairOpcaoNumerica((String) comboQualidade.getSelectedItem());
                scriptPath = "redimensionar_video_gui.bat";
                args.add(entrada);
                args.add(garantirExtensao(saida, ".mp4", ".mp4", ".mkv", ".mov", ".avi"));
                args.add(opcao);
                break;
            }
            case CRIAR_GIF: {
                String saida = campoSaida.getText();
                String fps = campoExtra.getText();
                if (fps.isEmpty()) {
                    fps = "10";
                }
                if (!fps.matches("[1-9]\\d*")){
                    JOptionPane.showMessageDialog(this, "O FPS deve ser um número inteiro maior que 0.",
                            "Campo inválido", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                String largura = campoExtra2.getText();
                scriptPath = "criar_gif_gui.bat";
                args.add(entrada);
                args.add(garantirExtensao(saida, ".gif", ".gif"));
                args.add(fps);
                args.add(largura);
                break;
            }
            case COMPRIMIR_IMAGENS: {
                String saida = campoSaida.getText();
                scriptPath = "comprimir_imagens.bat";
                args.add(entrada);
                args.add(QUALIDADE_COMPRIMIR_IMAGENS_VALORES[comboQualidade.getSelectedIndex()]);
                args.add(saida);
                break;
            }
            case JUNTAR_PDFS: {
                scriptPath = "juntar_pdfs_gui.bat";
                for (int i = 0; i < modeloGruposPdf.size(); i++) {
                    GrupoPdf grupo = modeloGruposPdf.get(i);
                    for (String pdf : grupo.arquivos) {
                        args.add(pdf);
                    }
                    args.add("--saida--");
                    args.add(grupo.saida);
                    if (i < modeloGruposPdf.size() - 1) {
                        args.add("--grupo--");
                    }
                }
                break;
            }
            case CRIAR_GIF_VIDEO: {
                String saida = campoSaida.getText();
                String inicio = campoExtra.getText();
                String duracao = campoExtra2.getText();
                String fps = campoExtra3.getText();
                if (fps.isEmpty()) {
                    fps = "10";
                }
                if (!fps.matches("[1-9]\\d*")){
                    JOptionPane.showMessageDialog(this, "O FPS deve ser um número inteiro maior que 0.",
                            "Campo inválido", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                String largura = campoExtra4.getText();
                scriptPath = "criar_gif_video_gui.bat";
                args.add(entrada);
                args.add(garantirExtensao(saida, ".gif", ".gif"));
                args.add(inicio);
                args.add(duracao);
                args.add(fps);
                args.add(largura);
                break;
            }
            case CBZ_PARA_PDF: {
                String saida = campoSaida.getText();
                scriptPath = "cbz_para_pdf_gui.bat";
                for (int i = 0; i < modeloListaPdfs.size(); i++) {
                    List<String> argsCbz = new ArrayList<>();
                    argsCbz.add(modeloListaPdfs.get(i));
                    argsCbz.add(saida);
                    lote.add(argsCbz);
                }
                break;
            }
            case PDF_PARA_IMAGENS: {
                String saida = campoSaida.getText();
                String formato = extrairOpcaoNumerica((String) comboQualidade.getSelectedItem());
                String dpi = campoExtra.getText().trim();
                if (dpi.isEmpty()) {
                    dpi = "150";
                }
                if (!dpi.matches("\\d+")) {
                    JOptionPane.showMessageDialog(this, "O DPI deve ser um número inteiro (ex: 150).",
                            "Campo inválido", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                scriptPath = "pdf_para_imagens_gui.bat";
                for (int i = 0; i < modeloListaPdfs.size(); i++) {
                    List<String> argsPdf = new ArrayList<>();
                    argsPdf.add(modeloListaPdfs.get(i));
                    argsPdf.add(saida);
                    argsPdf.add(formato);
                    argsPdf.add(dpi);
                    lote.add(argsPdf);
                }
                break;
            }
            case TXT_PARA_PDF: {
                String saida= campoSaida.getText();
                String fonte= extrairOpcaoNumerica((String) comboQualidade.getSelectedItem());
                String tam= campoExtra.getText().trim();
                if (tam.isEmpty()) tam= "11";
                if (!tam.matches("\\d+")){
                    JOptionPane.showMessageDialog(this, "O tamanho da fonte deve ser um número inteiro.", 
                            "Campo inválido", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                scriptPath= "txt_para_pdf_gui.bat";
                for (int i = 0; i < modeloListaPdfs.size(); i++){
                    List<String> a= new ArrayList<>();
                    a.add(modeloListaPdfs.get(i));
                    a.add(saida);
                    a.add(tam);
                    a.add(fonte);
                    lote.add(a);
                }
                break;
            }
            case REDIMENSIONAR_IMAGENS: {
                String largura= campoExtra.getText().trim();
                if (!largura.matches("[1-9]\\d*")){
                    JOptionPane.showMessageDialog(this, "Informe a largura em pixels (ex: 1280).",
                    "Campo inválido", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                scriptPath= "redimensionar_imagens_gui.bat";
                args.add(entrada);
                args.add(largura);
                args.add(extrairOpcaoNumerica((String) comboFiltro.getSelectedItem()));
                args.add(extrairOpcaoNumerica((String) comboQualidade.getSelectedItem()));
                args.add(campoSaida.getText());
                break;
            }
            default:
                JOptionPane.showMessageDialog(this, "Ferramenta não reconhecida.",
                        "Erro", JOptionPane.ERROR_MESSAGE);
                return;
        }

        File script = new File(pastaScripts(), scriptPath);
        if (!script.exists()) {
            areaLog.append("[ERRO] Script não encontrado: " + script.getAbsolutePath() + "\n");
            return;
        }

        btnExecutar.setEnabled(false);
        progressBar.setValue(0);
        progressBar.setIndeterminate(true);
        progressBar.setString("Executando...");
        areaLog.append("== Iniciando: " + escolha + " ==\n");

        if (lote.isEmpty()) {
            lote.add(args);
        }
        
        executarScriptAsync(scriptPath, lote);
    }
    
    private void cancelarExecucao(){
            cancelado = true;
            btnCancelar.setEnabled(false);
            progressBar.setString("Cancelando...");
            Process p= processoAtual;
            if (p != null) encerrarProcesso(p);
        }
        
    private void encerrarProcesso(Process p){
        List<ProcessHandle> filhos= p.descendants().collect(java.util.stream.Collectors.toList());
        p.destroyForcibly();
        filhos.forEach(ProcessHandle::destroyForcibly);
    }
   

    private String extrairOpcaoNumerica(String textoCombo) {
        if (textoCombo == null) return "";
        return textoCombo.split(" ", 2)[0].trim();
    }
    
    private static String garantirExtensao(String caminho, String padrao, String... aceitas){
        if (caminho.isEmpty()) return caminho;
        for (String ext : aceitas){
            if (caminho.toLowerCase().endsWith(ext)) return caminho;
        }
        return caminho + padrao;
    }

    private void executarScriptAsync(String scriptPath, List<List<String>> execucoes) {
        cancelado= false;
        btnCancelar.setEnabled(true);
        SwingWorker<Integer, String> worker = new SwingWorker<>() {
            @Override
            protected Integer doInBackground() throws Exception {
                int total = execucoes.size();
                int falhas = 0;

                for (int i = 0; i < total && !cancelado; i++) {
                    List<String> args = execucoes.get(i);
                    if (total > 1) {
                        publish("--- [" + (i + 1) + "/" + total + "] "
                                + new File(args.get(0)).getName() + " ---");
                    }

                    List<String> comando = new ArrayList<>();
                    comando.add("cmd.exe");
                    comando.add("/c");
                    comando.add(scriptPath);
                    comando.addAll(args);

                    ProcessBuilder pb = new ProcessBuilder(comando);
                    pb.directory(pastaScripts());
                    pb.redirectErrorStream(true);
                    Process process = pb.start();
                    processoAtual= process;
                    if (cancelado) encerrarProcesso(process);

                    try (BufferedReader reader = new BufferedReader(
                            new InputStreamReader(process.getInputStream(), "UTF-8"))) {
                        String linha;
                        while ((linha = reader.readLine()) != null) {
                            publish(linha);
                        }
                    }

                    if (process.waitFor() != 0) {
                        falhas++;
                    }
                }
                
                if (cancelado) return 1;

                if (total > 1) {
                    publish("Lote concluído: " + (total - falhas) + " OK | " + falhas + " com falha");
                }
                return falhas == 0 ? 0 : 1;
            }

            @Override
            protected void process(List<String> chunks) {
                for (String linha : chunks) {
                    areaLog.append(linha + "\n");
                    if (linha.startsWith("--- [")) {
                        progressBar.setString("Executando " + linha.substring(4, linha.indexOf(']') + 1) + "...");
                    }
                }
                areaLog.setCaretPosition(areaLog.getDocument().getLength());
            }

            @Override
            protected void done() {
                progressBar.setIndeterminate(false);
                btnExecutar.setEnabled(true);
                btnCancelar.setEnabled(false);
                processoAtual= null;
                if (cancelado){
                    progressBar.setValue(0);
                    progressBar.setString("Cancelado");
                    areaLog.append("== Cancelado pelo usuário ==\n\n");
                    return;
                }
                try {
                    int codigo = get();
                    areaLog.append("== Finalizado (código de saída: " + codigo + ") ==\n\n");
                    if (codigo != 0) {
                        progressBar.setString("Erro (código " + codigo + ")");
                    } else {
                        progressBar.setValue(100);
                        progressBar.setString("Concluído");
                    }
                } catch (Exception ex) {
                    areaLog.append("[ERRO] " + ex.getMessage() + "\n");
                }
            }
        };

        worker.execute();
    }

    
    private static void aplicarTema(boolean escuro){
        try{
            //ajustes gerais para os dois temas
            UIManager.put("Button.arc", 10);
            UIManager.put("Component.arc", 10);
            UIManager.put("TextComponent.arc", 8);
            UIManager.put("ProgressBar.arc", 10);
            UIManager.put("ScrollBar.thumbArc", 999);
            UIManager.put("ScrollBar.showButtons", false);
            UIManager.put("ScrollBar.thumbInsets", new Insets(2, 2, 2, 2));
            UIManager.put("Component.focusWidth", 1);
            UIManager.put("Tree.rowHeight", 28);
            UIManager.put("Tree.showCellFocusIndicator", false);
            
            if (escuro){
                //remove as cores claras customizadas
                UIManager.put("Tree.selectionBackground", null);
                UIManager.put("Tree.selectionForeground", null);
                UIManager.put("Tree.selectionInactiveBackground", null);
                UIManager.put("Tree.selectionInactiveForeground", null);
                FlatDarkLaf.setup();
            } else {
                UIManager.put("Tree.selectionBackground", new Color(0xDCE9F8));
                UIManager.put("Tree.selectionForeground", new Color(0x1F2937));
                UIManager.put("Tree.selectionInactiveBackground", new Color(0xE5E7EB));
                UIManager.put("Tree.selectionInactiveForeground", new Color(0x1F2937));
                FlatLightLaf.setup();
            }
        } catch (Exception ex){
            System.err.println("[AVISO] FlatLaf não encontrado; usando o visual padrão do Swing");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            aplicarTema(PREFS.getBoolean(PREF_TEMA_ESCURO, false));
            ThreeHub gui = new ThreeHub();
            gui.setVisible(true);
        });
    }
}
