import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicScrollBarUI;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.text.SimpleDateFormat;
import java.util.Date;

public class SwingChatClient extends JFrame implements MessageContainer {

    private final Color COLOR_BG = new Color(10, 10, 14);
    private final Color COLOR_PANEL = new Color(18, 18, 24);
    private final Color COLOR_NEON_CYAN = new Color(0, 255, 204);
    private final Color COLOR_NEON_PINK = new Color(255, 0, 127);
    private final Color COLOR_TEXT = new Color(230, 230, 240);
    private final Color COLOR_MUTED = new Color(100, 100, 120);

    private final Font FONT_UI = new Font("Segoe UI", Font.BOLD, 12);
    private final Font FONT_MONO = new Font("Consolas", Font.PLAIN, 13);

    private JTextField txtLocalPort, txtRemoteIP, txtRemotePort, txtUsername, txtMessageInput;
    private JToggleButton tglUDP, tglTCP;
    private JTextArea txtChatArea;
    private CyberButton btnSession, btnSend;
    private Sender sender;
    private boolean isSessionActive = false;

    private int mouseX, mouseY;

    public SwingChatClient() {
        setUndecorated(true);
        setBackground(new Color(0, 0, 0, 0));
        setSize(950, 600);
        setLocationRelativeTo(null);

        JPanel mainContainer = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(COLOR_BG);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 20, 20));
                g2.dispose();
            }
        };
        mainContainer.setOpaque(false);
        setContentPane(mainContainer);

        buildHeader();
        buildUI();
    }

    private void buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setPreferredSize(new Dimension(0, 40));
        header.setBorder(new EmptyBorder(10, 20, 0, 20));

        JLabel title = new JLabel("P2P :: SECURE NODE");
        title.setForeground(COLOR_NEON_CYAN);
        title.setFont(new Font("Consolas", Font.BOLD, 14));
        header.add(title, BorderLayout.WEST);

        JButton btnClose = new JButton("X");
        btnClose.setOpaque(false);
        btnClose.setContentAreaFilled(false);
        btnClose.setBorderPainted(false);
        btnClose.setForeground(COLOR_MUTED);
        btnClose.setFont(new Font("Segoe UI", Font.BOLD, 16));
        btnClose.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnClose.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { btnClose.setForeground(COLOR_NEON_PINK); }
            public void mouseExited(MouseEvent e) { btnClose.setForeground(COLOR_MUTED); }
        });
        btnClose.addActionListener(e -> System.exit(0));
        header.add(btnClose, BorderLayout.EAST);

        header.addMouseListener(new MouseAdapter() {
            public void mousePressed(MouseEvent e) { mouseX = e.getX(); mouseY = e.getY(); }
        });
        header.addMouseMotionListener(new MouseMotionAdapter() {
            public void mouseDragged(MouseEvent e) {
                setLocation(getLocation().x + e.getX() - mouseX, getLocation().y + e.getY() - mouseY);
            }
        });

        add(header, BorderLayout.NORTH);
    }

    private void buildUI() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setOpaque(false);
        sidebar.setBorder(new EmptyBorder(20, 20, 20, 20));
        sidebar.setPreferredSize(new Dimension(280, 0));

        sidebar.add(createLabel("PROTOCOLO"));
        JPanel pnlToggle = new JPanel(new GridLayout(1, 2, 10, 0));
        pnlToggle.setOpaque(false);
        pnlToggle.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

        tglUDP = createCyberToggle("UDP", true);
        tglTCP = createCyberToggle("TCP", false);
        ButtonGroup bg = new ButtonGroup();
        bg.add(tglUDP); bg.add(tglTCP);
        pnlToggle.add(tglUDP); pnlToggle.add(tglTCP);

        sidebar.add(pnlToggle);
        sidebar.add(Box.createRigidArea(new Dimension(0, 25)));

        txtUsername = createCyberInput("Node_" + (int)(Math.random() * 999));
        sidebar.add(createLabel("ID (USER)"));
        sidebar.add(txtUsername);
        sidebar.add(Box.createRigidArea(new Dimension(0, 15)));

        txtLocalPort = createCyberInput("3000");
        sidebar.add(createLabel("LOCAL PORT"));
        sidebar.add(txtLocalPort);
        sidebar.add(Box.createRigidArea(new Dimension(0, 15)));

        txtRemoteIP = createCyberInput("192.168.43.x");
        sidebar.add(createLabel("REMOTE IP"));
        sidebar.add(txtRemoteIP);
        sidebar.add(Box.createRigidArea(new Dimension(0, 15)));

        txtRemotePort = createCyberInput("3001");
        sidebar.add(createLabel("REMOTE PORT"));
        sidebar.add(txtRemotePort);
        sidebar.add(Box.createVerticalGlue());

        btnSession = new CyberButton("CONECTAR", COLOR_NEON_CYAN);
        btnSession.addActionListener(e -> toggleSession());
        sidebar.add(btnSession);

        add(sidebar, BorderLayout.WEST);

        JPanel pnlCenter = new JPanel(new BorderLayout(0, 20));
        pnlCenter.setOpaque(false);
        pnlCenter.setBorder(new EmptyBorder(20, 10, 20, 20));

        txtChatArea = new JTextArea();
        txtChatArea.setEditable(false);
        txtChatArea.setBackground(COLOR_PANEL);
        txtChatArea.setForeground(COLOR_TEXT);
        txtChatArea.setFont(FONT_MONO);
        txtChatArea.setLineWrap(true);
        txtChatArea.setBorder(new EmptyBorder(15, 15, 15, 15));

        JScrollPane scrollPane = new JScrollPane(txtChatArea);
        scrollPane.setBorder(BorderFactory.createLineBorder(COLOR_PANEL, 2));
        scrollPane.getVerticalScrollBar().setUI(new BasicScrollBarUI() {
            protected void configureScrollBarColors() { this.thumbColor = COLOR_MUTED; this.trackColor = COLOR_PANEL; }
            protected JButton createDecreaseButton(int orientation) { return new JButton() { public Dimension getPreferredSize() { return new Dimension(0,0); }}; }
            protected JButton createIncreaseButton(int orientation) { return new JButton() { public Dimension getPreferredSize() { return new Dimension(0,0); }}; }
        });
        pnlCenter.add(scrollPane, BorderLayout.CENTER);

        JPanel pnlBottom = new JPanel(new BorderLayout(15, 0));
        pnlBottom.setOpaque(false);

        txtMessageInput = createCyberInput("");
        txtMessageInput.setEnabled(false);
        txtMessageInput.setPreferredSize(new Dimension(0, 45));

        btnSend = new CyberButton("TX >", COLOR_MUTED);
        btnSend.setEnabled(false);
        btnSend.setPreferredSize(new Dimension(100, 45));

        pnlBottom.add(txtMessageInput, BorderLayout.CENTER);
        pnlBottom.add(btnSend, BorderLayout.EAST);
        pnlCenter.add(pnlBottom, BorderLayout.SOUTH);

        add(pnlCenter, BorderLayout.CENTER);

        btnSend.addActionListener(e -> executeTX());
        txtMessageInput.addKeyListener(new KeyAdapter() {
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER && isSessionActive) executeTX();
            }
        });
    }

    private JLabel createLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setForeground(COLOR_MUTED);
        lbl.setFont(FONT_UI);
        lbl.setBorder(new EmptyBorder(0, 0, 5, 0));
        return lbl;
    }

    private JTextField createCyberInput(String text) {
        JTextField tf = new JTextField(text) {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(COLOR_PANEL);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 10, 10));
                super.paintComponent(g);
                g2.dispose();
            }
        };
        tf.setOpaque(false);
        tf.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        tf.setForeground(COLOR_TEXT);
        tf.setCaretColor(COLOR_NEON_PINK);
        tf.setFont(FONT_MONO);
        tf.setBorder(new EmptyBorder(5, 15, 5, 15));
        return tf;
    }

    private JToggleButton createCyberToggle(String text, boolean selected) {
        JToggleButton btn = new JToggleButton(text, selected) {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(isSelected() ? COLOR_NEON_CYAN : COLOR_PANEL);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 10, 10));
                g2.setColor(isSelected() ? COLOR_BG : COLOR_TEXT);
                g2.setFont(FONT_UI);
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(getText(), (getWidth() - fm.stringWidth(getText())) / 2, (getHeight() + fm.getAscent() - fm.getDescent()) / 2);
                g2.dispose();
            }
        };
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.addActionListener(e -> repaint());
        return btn;
    }

    private class CyberButton extends JButton {
        private Color baseColor;
        private boolean hovered = false;

        public CyberButton(String text, Color baseColor) {
            super(text);
            this.baseColor = baseColor;
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                public void mouseEntered(MouseEvent e) { hovered = true; repaint(); }
                public void mouseExited(MouseEvent e) { hovered = false; repaint(); }
            });
        }
        public void setBaseColor(Color c) { this.baseColor = c; repaint(); }

        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            if (!isEnabled()) g2.setColor(COLOR_PANEL);
            else if (hovered) g2.setColor(baseColor.brighter());
            else g2.setColor(baseColor);

            g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 10, 10));

            g2.setColor(!isEnabled() ? COLOR_MUTED : COLOR_BG);
            g2.setFont(FONT_UI);
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(getText(), (getWidth() - fm.stringWidth(getText())) / 2, (getHeight() + fm.getAscent() - fm.getDescent()) / 2);
            g2.dispose();
        }
    }

    private void toggleSession() {
        if (!isSessionActive) startSession();
        else terminateSession();
    }

    private void startSession() {
        try {
            int localPort = Integer.parseInt(txtLocalPort.getText().trim());
            int remotePort = Integer.parseInt(txtRemotePort.getText().trim());
            String remoteIP = txtRemoteIP.getText().trim();
            boolean isTCP = tglTCP.isSelected();

            this.sender = ChatFactory.build(remoteIP, remotePort, localPort, this, isTCP);

            isSessionActive = true;
            toggleInputs(false);

            btnSession.setText("DISCONNECT");
            btnSession.setBaseColor(COLOR_NEON_PINK);

            txtMessageInput.setEnabled(true);
            btnSend.setEnabled(true);
            btnSend.setBaseColor(COLOR_NEON_CYAN);
            txtMessageInput.requestFocus();

            appendLog(String.format("[LINK ESTABLISHED] Protocol: %s | Port: %d", isTCP ? "TCP" : "UDP", localPort));

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Falha no Bind da Porta.\nSe for um reconnect, você DEVE trocar a Porta Local.\nErro Original: " + ex.getMessage(), "BIND ERROR", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void terminateSession() {
        isSessionActive = false;
        this.sender = null;

        toggleInputs(true);
        btnSession.setText("CONECTAR");
        btnSession.setBaseColor(COLOR_NEON_CYAN);

        txtMessageInput.setEnabled(false);
        txtMessageInput.setText("");
        btnSend.setEnabled(false);
        btnSend.setBaseColor(COLOR_MUTED);

        appendLog("[LINK TERMINATED] A interface foi resetada. WARNING: O Socket anterior retém a porta. Altere a 'LOCAL PORT' para reconectar.");
    }

    private void toggleInputs(boolean state) {
        txtLocalPort.setEnabled(state);
        txtRemoteIP.setEnabled(state);
        txtRemotePort.setEnabled(state);
        txtUsername.setEnabled(state);
        tglUDP.setEnabled(state);
        tglTCP.setEnabled(state);
    }

    private void executeTX() {
        String data = txtMessageInput.getText().trim();
        if (data.isEmpty()) return;

        try {
            String payload = String.format("%s%s%s", data, MessageContainer.FROM, txtUsername.getText());
            sender.send(payload);
            appendLog(txtUsername.getText() + " > " + data);
            txtMessageInput.setText("");
        } catch (ChatException ex) {
            appendLog("[SYS_ERR] " + ex.getMessage());
        }
    }

    @Override
    public void newMessage(String message) {
        SwingUtilities.invokeLater(() -> {
            if (message == null || message.trim().isEmpty() || !isSessionActive) return;
            String[] parts = message.split(MessageContainer.FROM);
            if (parts.length == 2) appendLog(parts[1] + " > " + parts[0]);
            else appendLog("[RAW] " + message);
        });
    }

    private void appendLog(String log) {
        String ts = new SimpleDateFormat("HH:mm:ss").format(new Date());
        txtChatArea.append(String.format("[%s] %s\n", ts, log));
        txtChatArea.setCaretPosition(txtChatArea.getDocument().getLength());
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new SwingChatClient().setVisible(true));
    }
}