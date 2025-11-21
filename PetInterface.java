import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.io.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.time.Period;

public class PetInterface extends JFrame {

   private ArrayList<Tutor> tutores;
   private static final String ARQUIVO = "tutores.dat";

   private JButton btnCadastrar, btnImprimir, btnBuscar, btnExcluir, btnEncerrar;
   private JTextArea logArea;
   private static Font fontePadrao = new Font("Consolas", Font.PLAIN, 13);

   private int proximoCodigoTutor = 1;
   // Verifica se a string tem algum digito (0-9).
   private boolean temNumero(String s) {
    for (int i = 0; i < s.length(); i++) {
        if (Character.isDigit(s.charAt(i))) {
            return true;
        }
    }
    return false;
}


   public PetInterface() {
      super("Cadastro de Tutores e Pets");
   
        // Layout geral igual ao EO: frame com um painel principal
      setLayout(new FlowLayout());
      setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
   
      JPanel painel = new JPanel();
      painel.setPreferredSize(new Dimension(700, 500));
      add(painel);
      pack();
   
        // Caixa vertical principal (topo com botões + imagem, embaixo o log)
      Box caixaVertical = Box.createVerticalBox();
      Box caixaTopo = Box.createHorizontalBox();
   
        // === Caixa de botões à esquerda ===
      Box caixaBotoes = Box.createVerticalBox();
   
      btnCadastrar = new JButton("Cadastrar Tutor + Pets");
      btnImprimir = new JButton("Imprimir cadastro");
      btnBuscar = new JButton("Buscar por código");
      btnExcluir = new JButton("Excluir por código");
      btnEncerrar = new JButton("Encerrar");
   
      caixaBotoes.add(btnCadastrar);
      caixaBotoes.add(Box.createVerticalStrut(5));
      caixaBotoes.add(btnImprimir);
      caixaBotoes.add(Box.createVerticalStrut(5));
      caixaBotoes.add(btnBuscar);
      caixaBotoes.add(Box.createVerticalStrut(5));
      caixaBotoes.add(btnExcluir);
      caixaBotoes.add(Box.createVerticalStrut(5));
      caixaBotoes.add(btnEncerrar);
   
        // === Faixa decorativa (imagem) à direita ===
      JLabel faixaDecorativa = new JLabel();
      try {
            // Coloque pessoas.jpg na mesma pasta do programa
         BufferedImage imgDecor = ImageIO.read(new File("pessoas.jpg"));
         faixaDecorativa.setIcon(new ImageIcon(imgDecor));
      } catch (IOException e) {
         faixaDecorativa.setText("Imagem pessoas.jpg não encontrada");
      }
   
      caixaTopo.add(caixaBotoes);
      caixaTopo.add(Box.createHorizontalStrut(10));
      caixaTopo.add(faixaDecorativa);
   
        // === Área de log embaixo ===
      logArea = new JTextArea(10, 60);
      logArea.setEditable(false);
      logArea.setFont(fontePadrao);
      JScrollPane scroll = new JScrollPane(logArea);
   
      caixaVertical.add(caixaTopo);
      caixaVertical.add(Box.createVerticalStrut(10));
      caixaVertical.add(scroll);
   
      painel.add(caixaVertical);
   
        // Banco na memória + dados do arquivo
      tutores = new ArrayList<>();
      recuperaDados();
   
        // Ações dos botões
      btnCadastrar.addActionListener(e -> cadastrarTutor());
      btnImprimir.addActionListener(e -> imprimirCadastro());
      btnBuscar.addActionListener(e -> buscarTutor());
      btnExcluir.addActionListener(e -> excluirTutor());
      btnEncerrar.addActionListener(e -> encerrar());
   
      setLocationRelativeTo(null);
      setVisible(true);
   }

    // =================== MÉTODOS PÚBLICOS ===================

   public void cadastrarTutor() {
      JFrame frame = new JFrame("Cadastro de Tutor + Pets");
      frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
      frame.setLayout(new FlowLayout());
    
    // Gera o codigo uma vez e usa o mesmo valor ate salvar
      final int codigoGerado = geraCodigo();
   
      JTextField codTutor = new JTextField(5);
      codTutor.setText(String.valueOf(codigoGerado));
      codTutor.setEditable(false);
   
      JTextField nomeTutor = new JTextField(20);
      JTextField nomePet = new JTextField(20);
      JTextField dataPet = new JTextField(10);
   
    // Painel principal em colunas (vertical)
      Box painel = Box.createVerticalBox();
   
    // ===== Linha 1: Codigo + Nome do tutor =====
      Box linha1 = Box.createHorizontalBox();
      linha1.add(new JLabel("Codigo do Tutor: "));
      linha1.add(codTutor);
      linha1.add(Box.createHorizontalStrut(15));
      linha1.add(new JLabel("Nome do Tutor: "));
      linha1.add(nomeTutor);
   
    // ===== Linha 2: Nome do pet =====
      Box linha2 = Box.createHorizontalBox();
      linha2.add(new JLabel("Nome do Pet: "));
      linha2.add(nomePet);
   
    // ===== Linha 3: Data de nascimento =====
      Box linha3 = Box.createHorizontalBox();
      linha3.add(new JLabel("Data de Nascimento (aaaa-mm-dd): "));
      linha3.add(dataPet);
   
    // ===== Linha 4: Botao salvar centralizado =====
      JButton btnSalvar = new JButton("Salvar Tutor + Pet");
      Box linha4 = Box.createHorizontalBox();
      linha4.add(Box.createHorizontalGlue());
      linha4.add(btnSalvar);
      linha4.add(Box.createHorizontalGlue());
   
    // Monta o painel com espacamentos
      painel.add(linha1);
      painel.add(Box.createVerticalStrut(10));
      painel.add(linha2);
      painel.add(Box.createVerticalStrut(10));
      painel.add(linha3);
      painel.add(Box.createVerticalStrut(15));
      painel.add(linha4);
   
      frame.add(painel);
      frame.pack();
      frame.setResizable(false);
      frame.setLocationRelativeTo(this); // centraliza em relacao à janela principal
   
    // ===== Lógica de salvamento (igual antes) =====
      btnSalvar.addActionListener(e -> {
    String nomeT = nomeTutor.getText().trim();
    String nomeP = nomePet.getText().trim();
    String data  = dataPet.getText().trim();

    if (nomeT.isEmpty() || nomeP.isEmpty() || data.isEmpty()) {
        JOptionPane.showMessageDialog(frame,
            "Todos os campos devem ser preenchidos!");
        return;
    }

    // <<< NOVA VALIDACAO AQUI >>>
    if (temNumero(nomeT)) {
        JOptionPane.showMessageDialog(frame,
            "Nome do Tutor nao pode conter numeros.");
        return;
    }

    if (temNumero(nomeP)) {
        JOptionPane.showMessageDialog(frame,
            "Nome do Pet nao pode conter numeros.");
        return;
    }

    LocalDate dataNascPet;
    try {
        dataNascPet = LocalDate.parse(data);
    } catch (Exception ex) {
        JOptionPane.showMessageDialog(frame, "Data invalida!");
        return;
    }
         
         // === Validacao de idade do pet ===
            LocalDate hoje = LocalDate.now();
            int idade = Period.between(dataNascPet, hoje).getYears();
         
         // data no futuro (ex.: 2026) -> nao deixa cadastrar
            if (dataNascPet.isAfter(hoje)) {
               JOptionPane.showMessageDialog(frame,
                  "Data de nascimento nao pode ser no futuro!");
               return;
            }
         
         // idade muito alta para um pet (ajuste o limite se quiser)
            int IDADE_MAX = 50;
            if (idade > IDADE_MAX) {
               JOptionPane.showMessageDialog(frame,
                  "Idade muito alta para um pet (acima de " + IDADE_MAX +
                  " anos). Verifique a data.");
               return;
            }
         
         // Se passar nas validacoes, cria o pet normalmente
            Pet pet = new Pet(
               nomeP,
               dataNascPet,
               "Desconhecida",
               "Desconhecida",
               "Desconhecido"
               );
         
            Tutor tutor = new Tutor(codigoGerado, nomeT, "");
            tutor.addPet(pet);
            tutores.add(tutor);
            gravaDados();
         
            proximoCodigoTutor++;
         
            log("Cadastrado Tutor " + nomeT +
               " (cod. " + codigoGerado + ") com Pet: " + nomeP);
         
            JOptionPane.showMessageDialog(frame,
               "Cadastro realizado com sucesso!");
            frame.dispose();
         });
   
      frame.setVisible(true);
   }


   public void imprimirCadastro() {
      if (tutores.isEmpty()) {
         log("<Cadastro vazio>");
         return;
      }
   
      StringBuilder sb = new StringBuilder();
      sb.append("Código | Tutor | Pets (Nome - Idade)\n");
      sb.append("-----------------------------------------------------\n");
   
      for (Tutor t : tutores) {
         sb.append(t.getCodigo()).append(" | ").append(t.getNome()).append(" | ");
         for (Pet p : t.getPets()) {
            sb.append(p.getNome())
                  .append(" (").append(p.getIdade()).append(" anos), ");
         }
         sb.append("\n");
      }
   
      log(sb.toString());
   }

   public void buscarTutor() {
      String input = JOptionPane.showInputDialog(this, "Digite o código do Tutor:");
   
      if (input == null) {
            // Usuário cancelou
         return;
      }
   
      int codigo;
      try {
         codigo = Integer.parseInt(input.trim());
      } catch (Exception e) {
         JOptionPane.showMessageDialog(this, "Código inválido!");
         return;
      }
   
      Tutor encontrado = null;
      for (Tutor t : tutores) {
         if (t.getCodigo() == codigo) {
            encontrado = t;
            break;
         }
      }
   
      if (encontrado != null) {
         StringBuilder sb = new StringBuilder();
         sb.append("Tutor: ").append(encontrado.getNome())
              .append(" (cód. ").append(encontrado.getCodigo()).append(")\n");
      
         for (Pet p : encontrado.getPets()) {
            sb.append("Pet: ").append(p.getNome())
                  .append(" - Idade: ").append(p.getIdade()).append(" anos\n");
         }
      
         JOptionPane.showMessageDialog(this, sb.toString());
         log("Busca realizada para Tutor código " + codigo);
      } else {
         JOptionPane.showMessageDialog(this, "Tutor não encontrado!");
         log("Busca: Tutor código " + codigo + " inexistente.");
      }
   }

   public void excluirTutor() {
      String input = JOptionPane.showInputDialog(this, "Digite o código do Tutor a ser excluído:");
   
      if (input == null) {
         return;
      }
   
      int codigo;
      try {
         codigo = Integer.parseInt(input.trim());
      } catch (Exception e) {
         JOptionPane.showMessageDialog(this, "Código inválido!");
         return;
      }
   
      Tutor alvo = null;
      for (Tutor t : tutores) {
         if (t.getCodigo() == codigo) {
            alvo = t;
            break;
         }
      }
   
      if (alvo != null) {
         tutores.remove(alvo);
         gravaDados();
         JOptionPane.showMessageDialog(this, "Tutor excluído com sucesso!");
         log("Excluído Tutor código " + codigo + " (" + alvo.getNome() + ")");
      } else {
         JOptionPane.showMessageDialog(this, "Tutor não encontrado!");
         log("Exclusão: Tutor código " + codigo + " inexistente.");
      }
   }

    // =================== AUXILIARES ===================

   private void encerrar() {
      gravaDados();
      dispose();
      System.exit(0);
   }

   private void log(String msg) {
      logArea.append(msg + "\n");
   }

   @SuppressWarnings("unchecked")
    private void recuperaDados() {
      File f = new File(ARQUIVO);
      if (!f.exists()) 
         return;
   
      try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(f))) {
         tutores = (ArrayList<Tutor>) ois.readObject();
         if (!tutores.isEmpty()) {
            proximoCodigoTutor = tutores.get(tutores.size() - 1).getCodigo() + 1;
         }
         log("Dados carregados de " + ARQUIVO);
      } catch (Exception e) {
         log("Erro ao carregar dados: " + e.getMessage());
      }
   }

   public void gravaDados() {
      try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(ARQUIVO))) {
         oos.writeObject(tutores);
      } catch (IOException e) {
         log("Erro ao gravar dados: " + e.getMessage());
      }
   }

   private int geraCodigo() {
   
      return proximoCodigoTutor;
   }
}
