import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

public class SwingChatClient extends JFrame implements MessageContainer {

    private final Color BG_DARK = new Color(24, 24, 27);
    private final Color BG_PANEL = new Color(39, 39, 42);
    private final Color TEXT_LIGHT = new Color(228, 228, 231);
    private final Color TEXT_MUTED = new Color(161, 161, 170);
    private final Color ACCENT_COLOR = new Color(14, 165, 233);
    private final Font MAIN_FONT = new Font("Segoe UI", Font.PLAIN, 13);
    private final Font BOLD_FONT = new Font("Segoe UI", Font.BOLD, 12);

    private JTextField txtLocalPort, txtRemoteIP, txtRemotePort, txtUsername, txtMessageInput;
    private JRadioButton rbUDP, rbTCP;
    private JTextArea txtChatArea;
    private JButton btnConnect, btnSend;
    private Sender sender;

    public SwingChatClient() {
        setupWindow();
        initUI();
    }

    private void setupWindow() {
        setTitle("P2P Secure Node (UDP/TCP)");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(850, 550);
        setLayout(new BorderLayout());
        getContentPane().setBackground(BG_DARK);
    }

    private void initUI() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(BG_PANEL);
        sidebar.setBorder(new CompoundBorder(
                new LineBorder(new Color(63, 63, 70), 1, false),
                new EmptyBorder(20, 20, 20, 20)
        ));
        sidebar.setPreferredSize(new Dimension(240, 0));

        JLabel lblTitle = createLabel("NODE CONFIG", ACCENT_COLOR, new Font("Segoe UI", Font.BOLD, 16));
        lblTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        sidebar.add(lblTitle);
        sidebar.add(Box.createRigidArea(new Dimension(0, 25)));

        // Flag de Protocolo
        sidebar.add(createLabel("PROTOCOLO DE REDE", TEXT_MUTED, BOLD_FONT));
        JPanel protoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        protoPanel.setBackground(BG_PANEL);
        protoPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        rbUDP = new JRadioButton("UDP (Datagrama)");
        rbTCP = new JRadioButton("TCP (Orientado)");
        rbUDP.setSelected(true); // Padrão

        styleRadioButton(rbUDP);
        styleRadioButton(rbTCP);

        ButtonGroup protoGroup = new ButtonGroup();
        protoGroup.add(rbUDP);
        protoGroup.add(rbTCP);
        protoPanel.add(rbUDP);
        protoPanel.add(rbTCP);
        sidebar.add(protoPanel);
        sidebar.add(Box.createRigidArea(new Dimension(0, 15)));

        txtUsername = createTextField("Usuário");
        sidebar.add(createLabel("NOME DE USUÁRIO", TEXT_MUTED, BOLD_FONT));
        sidebar.add(txtUsername);
        sidebar.add(Box.createRigidArea(new Dimension(0, 15)));

        txtLocalPort = createTextField("3000");
        sidebar.add(createLabel("PORTA LOCAL (BIND)", TEXT_MUTED, BOLD_FONT));
        sidebar.add(txtLocalPort);
        sidebar.add(Box.createRigidArea(new Dimension(0, 15)));

        txtRemoteIP = createTextField("192.168.43.x"); // Ajustado para contexto Hotspot
        sidebar.add(createLabel("IP ALVO (DESTINO)", TEXT_MUTED, BOLD_FONT));
        sidebar.add(txtRemoteIP);
        sidebar.add(Box.createRigidArea(new Dimension(0, 15)));

        txtRemotePort = createTextField("3001");
        sidebar.add(createLabel("PORTA ALVO", TEXT_MUTED, BOLD_FONT));
        sidebar.add(txtRemotePort);
        sidebar.add(Box.createRigidArea(new Dimension(0, 25)));

        btnConnect = createButton("INICIAR SERVIÇO");
        btnConnect.addActionListener(e -> initConnection());
        sidebar.add(btnConnect);

        add(sidebar, BorderLayout.WEST);

        // Painel Central 
        JPanel centerPanel = new JPanel(new BorderLayout(0, 10));
        centerPanel.setBackground(BG_DARK);
        centerPanel.setBorder(new EmptyBorder(15, 15, 15, 15));

        txtChatArea = new JTextArea();
        txtChatArea.setEditable(false);
        txtChatArea.setBackground(BG_DARK);
        txtChatArea.setForeground(TEXT_LIGHT);
        txtChatArea.setFont(new Font("Consolas", Font.PLAIN, 14));
        txtChatArea.setLineWrap(true);
        txtChatArea.setWrapStyleWord(true);

        JScrollPane scrollPane = new JScrollPane(txtChatArea);
        scrollPane.setBorder(new LineBorder(BG_PANEL, 2));
        scrollPane.getVerticalScrollBar().setBackground(BG_DARK);
        centerPanel.add(scrollPane, BorderLayout.CENTER);

        JPanel inputPanel = new JPanel(new BorderLayout(10, 0));
        inputPanel.setBackground(BG_DARK);

        txtMessageInput = createTextField("");
        txtMessageInput.setEnabled(false);
        txtMessageInput.setPreferredSize(new Dimension(0, 40));
        txtMessageInput.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        btnSend = createButton("ENVIAR");
        btnSend.setEnabled(false);
        btnSend.setPreferredSize(new Dimension(100, 40));

        inputPanel.add(txtMessageInput, BorderLayout.CENTER);
        inputPanel.add(btnSend, BorderLayout.EAST);
        centerPanel.add(inputPanel, BorderLayout.SOUTH);

        add(centerPanel, BorderLayout.CENTER);

        btnSend.addActionListener(e -> sendMessage());
        txtMessageInput.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    sendMessage();
                }
            }
        });
    }

    private void styleRadioButton(JRadioButton rb) {
        rb.setBackground(BG_PANEL);
        rb.setForeground(TEXT_LIGHT);
        rb.setFont(MAIN_FONT);
        rb.setFocusPainted(false);
    }

    private JLabel createLabel(String text, Color color, Font font) {
        JLabel label = new JLabel(text);
        label.setForeground(color);
        label.setFont(font);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    private JTextField createTextField(String defaultText) {
        JTextField field = new JTextField(defaultText);
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 35));
        field.setBackground(BG_DARK);
        field.setForeground(TEXT_LIGHT);
        field.setCaretColor(ACCENT_COLOR);
        field.setFont(MAIN_FONT);
        field.setBorder(new CompoundBorder(
                new LineBorder(new Color(82, 82, 91), 1),
                new EmptyBorder(5, 8, 5, 8)
        ));
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        return field;
    }

    private JButton createButton(String text) {
        JButton btn = new JButton(text);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btn.setBackground(ACCENT_COLOR);
        btn.setForeground(Color.WHITE);
        btn.setFont(BOLD_FONT);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        return btn;
    }

    private void initConnection() {
        try {
            int localPort = Integer.parseInt(txtLocalPort.getText().trim());
            int remotePort = Integer.parseInt(txtRemotePort.getText().trim());
            String remoteIP = txtRemoteIP.getText().trim();
            boolean isTCP = rbTCP.isSelected();

            // Delegação para a Factory atualizada
            this.sender = ChatFactory.build(remoteIP, remotePort, localPort, this, isTCP);

            txtLocalPort.setEnabled(false);
            txtRemoteIP.setEnabled(false);
            txtRemotePort.setEnabled(false);
            txtUsername.setEnabled(false);
            rbTCP.setEnabled(false);
            rbUDP.setEnabled(false);
            btnConnect.setEnabled(false);
            btnConnect.setBackground(new Color(63, 63, 70));

            txtMessageInput.setEnabled(true);
            btnSend.setEnabled(true);
            txtMessageInput.requestFocus();

            String protoLabel = isTCP ? "TCP" : "UDP";
            appendLog(String.format("[SYSTEM] Serviço %s iniciado na porta %d", protoLabel, localPort));

        } catch (NumberFormatException | ChatException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "FALHA DE REDE", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void sendMessage() {
        if (sender == null) return;
        String rawMessage = txtMessageInput.getText().trim();
        if (rawMessage.isEmpty()) return;

        try {
            String formattedMessage = String.format("%s%s%s", rawMessage, MessageContainer.FROM, txtUsername.getText());
            sender.send(formattedMessage);
            appendLog(txtUsername.getText() + " (Você): " + rawMessage);
            txtMessageInput.setText("");
        } catch (ChatException ex) {
            appendLog("[ERRO TX]: " + ex.getMessage());
        }
    }

    @Override
    public void newMessage(String message) {
        SwingUtilities.invokeLater(() -> {
            if (message == null || message.trim().isEmpty()) return;
            String[] parts = message.split(MessageContainer.FROM);
            if (parts.length == 2) {
                appendLog(parts[1] + ": " + parts[0]);
            } else {
                appendLog("[RAW PAYLOAD]> " + message);
            }
        });
    }

    private void appendLog(String logMsg) {
        txtChatArea.append(logMsg + "\n");
        txtChatArea.setCaretPosition(txtChatArea.getDocument().getLength());
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {}

        SwingUtilities.invokeLater(() -> {
            new SwingChatClient().setVisible(true);
        });
    }
}