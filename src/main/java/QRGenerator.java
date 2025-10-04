import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.image.BufferedImage;

public class QRGenerator extends JFrame {
    private JTextField textInput;
    private JPanel qrPanel;
    private JComboBox<String> typeSelector;
    private Color primaryColor = new Color(74, 144, 226);
    private Color accentColor = new Color(52, 152, 219);
    private Color backgroundColor = new Color(248, 249, 250);
    
    public QRGenerator() {
        setTitle("✨ QR Code Generator");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        getContentPane().setBackground(backgroundColor);

        JPanel inputPanel = new JPanel();
        inputPanel.setLayout(new BoxLayout(inputPanel, BoxLayout.Y_AXIS));
        inputPanel.setBackground(backgroundColor);
        inputPanel.setBorder(new EmptyBorder(20, 20, 10, 20));

        JLabel titleLabel = new JLabel("🎯 Create Your QR Code");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(new Color(44, 62, 80));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel typePanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        typePanel.setBackground(backgroundColor);
        JLabel typeLabel = new JLabel("📋 Type:");
        typeLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        typeSelector = new JComboBox<>(new String[]{"📝 Text", "🌐 URL", "📶 WiFi", "📞 Phone", "📧 Email"});
        styleComboBox(typeSelector);
        typePanel.add(typeLabel);
        typePanel.add(typeSelector);

        JPanel contentPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        contentPanel.setBackground(backgroundColor);
        JLabel contentLabel = new JLabel("✏️ Content:");
        contentLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        textInput = new JTextField(25);
        styleTextField(textInput);
        contentPanel.add(contentLabel);
        contentPanel.add(textInput);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        buttonPanel.setBackground(backgroundColor);
        JButton generateBtn = createStyledButton("🚀 Generate", primaryColor);
        JButton saveBtn = createStyledButton("💾 Save", accentColor);
        buttonPanel.add(generateBtn);
        buttonPanel.add(saveBtn);
        
        inputPanel.add(titleLabel);
        inputPanel.add(Box.createVerticalStrut(20));
        inputPanel.add(typePanel);
        inputPanel.add(contentPanel);
        inputPanel.add(buttonPanel);

        qrPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                GradientPaint gradient = new GradientPaint(0, 0, new Color(240, 242, 245), 
                    getWidth(), getHeight(), new Color(255, 255, 255));
                g2d.setPaint(gradient);
                g2d.fillRect(0, 0, getWidth(), getHeight());

                g2d.setColor(new Color(220, 221, 225));
                g2d.setStroke(new BasicStroke(3, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 0, new float[]{10, 10}, 0));
                g2d.drawRoundRect(50, 50, 300, 300, 20, 20);
                
                g2d.setColor(new Color(149, 165, 166));
                g2d.setFont(new Font("Arial", Font.PLAIN, 16));
                FontMetrics fm = g2d.getFontMetrics();
                String text = "📱 Your QR code will appear here";
                int x = (getWidth() - fm.stringWidth(text)) / 2;
                g2d.drawString(text, x, 210);
            }
        };
        qrPanel.setPreferredSize(new Dimension(400, 450));
        qrPanel.setBackground(Color.WHITE);
        
        generateBtn.addActionListener(e -> generateQR());
        saveBtn.addActionListener(e -> saveQRCode());


        
        add(inputPanel, BorderLayout.NORTH);
        add(qrPanel, BorderLayout.CENTER);
        
        pack();
        setLocationRelativeTo(null);
        setResizable(false);
    }
    
    private JButton createStyledButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.BOLD, 14));
        button.setForeground(Color.WHITE);
        button.setBackground(color);
        button.setBorder(BorderFactory.createEmptyBorder(12, 24, 12, 24));
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setOpaque(true);
        button.setBorderPainted(false);
        
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(color.darker());
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(color);
            }
        });
        
        return button;
    }
    

    
    private void styleTextField(JTextField field) {
        field.setFont(new Font("Arial", Font.PLAIN, 14));
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(189, 195, 199), 1),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)));
        field.setBackground(Color.WHITE);
    }
    
    private void styleComboBox(JComboBox<String> comboBox) {
        comboBox.setFont(new Font("Arial", Font.PLAIN, 14));
        comboBox.setBackground(Color.WHITE);
        comboBox.setBorder(BorderFactory.createLineBorder(new Color(189, 195, 199), 1));
    }
    
    private void generateQR() {
        String content = textInput.getText().trim();
        if (content.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter some content!");
            return;
        }

        String selectedType = (String) typeSelector.getSelectedItem();
        String formattedContent = formatContent(content, selectedType);

        BufferedImage qrImage = createSimpleQR(formattedContent);

        qrPanel.removeAll();
        qrPanel.setLayout(new BorderLayout());

        JPanel qrContainer = new JPanel();
        qrContainer.setBackground(Color.WHITE);
        qrContainer.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(189, 195, 199), 1),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)));
        
        JLabel imageLabel = new JLabel(new ImageIcon(qrImage));
        qrContainer.add(imageLabel);

        JLabel successLabel = new JLabel("✅ QR Code Generated Successfully!");
        successLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        successLabel.setForeground(new Color(39, 174, 96));
        successLabel.setHorizontalAlignment(SwingConstants.CENTER);
        
        qrPanel.add(qrContainer, BorderLayout.CENTER);
        qrPanel.add(successLabel, BorderLayout.SOUTH);
        qrPanel.revalidate();
        qrPanel.repaint();
    }
    
    private String formatContent(String content, String type) {
        switch (type) {
            case "URL":
                if (!content.startsWith("http")) {
                    return "https://" + content;
                }
                return content;
            case "WiFi":
                if (!content.startsWith("WIFI:")) {
                    return "WIFI:T:WPA;S:" + content + ";P:password;;";
                }
                return content;
            case "Phone":
                if (!content.startsWith("tel:")) {
                    return "tel:" + content;
                }
                return content;
            case "Email":
                if (!content.startsWith("mailto:")) {
                    return "mailto:" + content;
                }
                return content;
            default:
                return content;
        }
    }
    
    private BufferedImage createSimpleQR(String content) {
        try {
            com.google.zxing.qrcode.QRCodeWriter qrCodeWriter = new com.google.zxing.qrcode.QRCodeWriter();
            com.google.zxing.common.BitMatrix bitMatrix = qrCodeWriter.encode(content, com.google.zxing.BarcodeFormat.QR_CODE, 300, 300);
            
            BufferedImage qrImage = new BufferedImage(300, 300, BufferedImage.TYPE_INT_RGB);
            for (int x = 0; x < 300; x++) {
                for (int y = 0; y < 300; y++) {
                    qrImage.setRGB(x, y, bitMatrix.get(x, y) ? Color.BLACK.getRGB() : Color.WHITE.getRGB());
                }
            }
            return qrImage;
        } catch (Exception e) {
            // Fallback to simple pattern if library fails
            BufferedImage img = new BufferedImage(300, 300, BufferedImage.TYPE_INT_RGB);
            Graphics2D g = img.createGraphics();
            g.setColor(Color.WHITE);
            g.fillRect(0, 0, 300, 300);
            g.setColor(Color.BLACK);
            g.drawString("Error generating QR: " + e.getMessage(), 10, 150);
            return img;
        }
    }
    

    
    private void saveQRCode() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setSelectedFile(new java.io.File("qrcode.png"));
        
        if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                String content = textInput.getText().trim();
                String selectedType = (String) typeSelector.getSelectedItem();
                String formattedContent = formatContent(content, selectedType);
                BufferedImage qrImage = createSimpleQR(formattedContent);
                
                javax.imageio.ImageIO.write(qrImage, "PNG", fileChooser.getSelectedFile());
                JOptionPane.showMessageDialog(this, "QR Code saved successfully!");
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error saving file: " + e.getMessage());
            }
        }
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new QRGenerator().setVisible(true));
    }
}