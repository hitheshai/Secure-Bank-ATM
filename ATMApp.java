package Microproject;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

// ================= BANK ACCOUNT =================

class BankAccount {

    private String accountNumber;
    private String name;
    private String pin;
    private BigDecimal balance;
    private ArrayList<String> transactions = new ArrayList<>();

    BankAccount(String accountNumber, String name,
                String pin, double balance) {
        this.accountNumber = accountNumber;
        this.name = name;
        this.pin = pin;
        this.balance = BigDecimal.valueOf(balance);
    }

    boolean verifyPin(String enteredPin) {
        return pin.equals(enteredPin);
    }

    String getName() {
        return name;
    }

    String getAccountNumber() {
        return accountNumber;
    }

    BigDecimal getBalance() {
        return balance;
    }

    void deposit(BigDecimal amount) {
        validate(amount);
        balance = balance.add(amount);
        transactions.add("Deposit: Rs. " + amount);
    }

    void withdraw(BigDecimal amount) {
        validate(amount);

        if (amount.compareTo(balance) > 0)
            throw new IllegalArgumentException("Insufficient balance!");

        if (amount.compareTo(new BigDecimal("20000")) > 0)
            throw new IllegalArgumentException("Withdrawal limit is Rs. 20000!");

        balance = balance.subtract(amount);
        transactions.add("Withdrawal: Rs. " + amount);
    }

    void transfer(BankAccount receiver, BigDecimal amount) {
        validate(amount);

        if (receiver == null)
            throw new IllegalArgumentException("Account not found!");

        if (receiver == this)
            throw new IllegalArgumentException("Cannot transfer to same account!");

        if (amount.compareTo(balance) > 0)
            throw new IllegalArgumentException("Insufficient balance!");

        balance = balance.subtract(amount);
        receiver.balance = receiver.balance.add(amount);

        transactions.add("Transfer sent: Rs. " + amount);
        receiver.transactions.add("Transfer received: Rs. " + amount);
    }

    void validate(BigDecimal amount) {
        if (amount == null ||
            amount.compareTo(BigDecimal.ZERO) <= 0)
            throw new IllegalArgumentException("Enter a valid amount!");
    }

    void changePin(String newPin) {
        if (!newPin.matches("\\d{4}"))
            throw new IllegalArgumentException("PIN must contain exactly 4 digits!");

        pin = newPin;
    }

    ArrayList<String> getTransactions() {
        return transactions;
    }
}

// ================= MAIN ATM APPLICATION =================

public class ATMApp extends JFrame {

    BankAccount account1 =
        new BankAccount("1001", "Hithesh", "9148", 15000);

    BankAccount account2 =
        new BankAccount("1002", "Goutham", "9148", 8500);

    BankAccount currentAccount;

    Color navy = new Color(7, 18, 43);
    Color darkBlue = new Color(12, 32, 75);
    Color blue = new Color(0, 130, 255);
    Color cyan = new Color(0, 210, 230);
    Color white = Color.WHITE;
    Color lightText = new Color(190, 210, 235);

    JLabel balanceLabel;

    Font mainFont = new Font("Segoe UI", Font.PLAIN, 15);
    Font boldFont = new Font("Segoe UI", Font.BOLD, 16);

    public ATMApp() {
        showLogin();
    }

    // ================= LOGIN SCREEN =================

    void showLogin() {

        getContentPane().removeAll();

        setTitle("SecureBank ATM");
        setSize(850, 600);
        setMinimumSize(new Dimension(750, 550));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        GradientPanel background = new GradientPanel(navy, darkBlue);
        background.setLayout(new GridBagLayout());

        JPanel card = new JPanel();
        card.setBackground(new Color(19, 39, 78));
        card.setPreferredSize(new Dimension(400, 420));
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(30, 40, 30, 40));

        JLabel icon = new JLabel("🏦");
        icon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 55));
        icon.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel title = new JLabel("SECUREBANK");
        title.setForeground(white);
        title.setFont(new Font("Segoe UI", Font.BOLD, 30));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("YOUR TRUST. OUR PRIORITY.");
        subtitle.setForeground(cyan);
        subtitle.setFont(new Font("Segoe UI", Font.BOLD, 11));
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        JTextField accountField = new JTextField();
        accountField.setMaximumSize(new Dimension(320, 45));
        accountField.setFont(mainFont);
        accountField.setBorder(
            BorderFactory.createTitledBorder("Account Number"));

        JPasswordField pinField = new JPasswordField();
        pinField.setMaximumSize(new Dimension(320, 45));
        pinField.setFont(mainFont);
        pinField.setBorder(
            BorderFactory.createTitledBorder("4-Digit PIN"));

        JButton loginButton = createButton("🔐  LOGIN", blue);

        JLabel message = new JLabel(" ");
        message.setForeground(Color.PINK);
        message.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel demo = new JLabel("Demo: Account 1001 | PIN 9148");
        demo.setForeground(lightText);
        demo.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        demo.setAlignmentX(Component.CENTER_ALIGNMENT);

        card.add(icon);
        card.add(Box.createVerticalStrut(8));
        card.add(title);
        card.add(Box.createVerticalStrut(5));
        card.add(subtitle);
        card.add(Box.createVerticalStrut(25));
        card.add(accountField);
        card.add(Box.createVerticalStrut(15));
        card.add(pinField);
        card.add(Box.createVerticalStrut(20));
        card.add(loginButton);
        card.add(Box.createVerticalStrut(10));
        card.add(message);
        card.add(Box.createVerticalStrut(8));
        card.add(demo);

        background.add(card);
        add(background);

        loginButton.addActionListener(e -> {

            String acc = accountField.getText().trim();
            String pin = new String(pinField.getPassword());

            if (acc.equals(account1.getAccountNumber())
                    && account1.verifyPin(pin)) {

                currentAccount = account1;

            } else if (acc.equals(account2.getAccountNumber())
                    && account2.verifyPin(pin)) {

                currentAccount = account2;

            } else {
                message.setText("Invalid account number or PIN!");
                return;
            }

            showDashboard();
        });

        pinField.addActionListener(e -> loginButton.doClick());

        revalidate();
        repaint();
        setVisible(true);
    }

    // ================= DASHBOARD =================

    void showDashboard() {

        getContentPane().removeAll();

        setTitle("SecureBank | Professional ATM Dashboard");
        setSize(1150, 780);
        setMinimumSize(new Dimension(850, 650));
        setLocationRelativeTo(null);

        GradientPanel main = new GradientPanel(navy, darkBlue);
        main.setLayout(new BorderLayout(20, 20));
        main.setBorder(new EmptyBorder(20, 25, 20, 25));

        // HEADER

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(5, 5, 15, 5));

        JPanel brand = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        brand.setOpaque(false);

        JLabel bankIcon = new JLabel("🏦");
        bankIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 38));

        JLabel logo = new JLabel("SECUREBANK");
        logo.setForeground(white);
        logo.setFont(new Font("Segoe UI", Font.BOLD, 27));

        brand.add(bankIcon);
        brand.add(logo);

        JPanel user = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        user.setOpaque(false);

        JLabel profile = new JLabel("👤");
        profile.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 30));

        JLabel welcome = new JLabel(
            "Welcome, " + currentAccount.getName());

        welcome.setForeground(white);
        welcome.setFont(boldFont);

        user.add(profile);
        user.add(welcome);

        header.add(brand, BorderLayout.WEST);
        header.add(user, BorderLayout.EAST);

        // MAIN CONTENT

        JPanel content = new JPanel(new BorderLayout(20, 20));
        content.setOpaque(false);

        // BALANCE CARD

        GradientPanel balanceCard =
            new GradientPanel(new Color(0, 105, 220),
                              new Color(0, 205, 220));

        balanceCard.setLayout(new BorderLayout());
        balanceCard.setBorder(new EmptyBorder(25, 30, 25, 30));
        balanceCard.setPreferredSize(new Dimension(100, 185));

        JPanel balanceInfo = new JPanel();
        balanceInfo.setOpaque(false);
        balanceInfo.setLayout(new BoxLayout(balanceInfo, BoxLayout.Y_AXIS));

        JLabel balanceTitle = new JLabel("💳  TOTAL ACCOUNT BALANCE");
        balanceTitle.setForeground(white);
        balanceTitle.setFont(boldFont);

        balanceLabel = new JLabel();
        balanceLabel.setForeground(white);
        balanceLabel.setFont(new Font("Segoe UI", Font.BOLD, 38));

        JLabel account = new JLabel(
            "Account Number: " + currentAccount.getAccountNumber());

        account.setForeground(white);
        account.setFont(mainFont);

        JLabel status = new JLabel("●  ACTIVE ACCOUNT");
        status.setForeground(new Color(220, 255, 230));
        status.setFont(new Font("Segoe UI", Font.BOLD, 12));

        balanceInfo.add(balanceTitle);
        balanceInfo.add(Box.createVerticalStrut(12));
        balanceInfo.add(balanceLabel);
        balanceInfo.add(Box.createVerticalStrut(8));
        balanceInfo.add(account);
        balanceInfo.add(Box.createVerticalStrut(5));
        balanceInfo.add(status);

        JLabel illustration = new JLabel("💰");
        illustration.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 75));

        balanceCard.add(balanceInfo, BorderLayout.WEST);
        balanceCard.add(illustration, BorderLayout.EAST);

        updateBalance();

        // ACTION CARDS

        JPanel actions = new JPanel(new GridLayout(3, 2, 15, 15));
        actions.setOpaque(false);

        actions.add(createActionCard(
            "💰", "DEPOSIT MONEY",
            "Add money to your account",
            new Color(0, 160, 125),
            this::depositMoney));

        actions.add(createActionCard(
            "💸", "WITHDRAW MONEY",
            "Withdraw cash securely",
            new Color(100, 65, 220),
            this::withdrawMoney));

        actions.add(createActionCard(
            "🔄", "FUND TRANSFER",
            "Transfer money instantly",
            new Color(0, 110, 210),
            this::transferMoney));

        actions.add(createActionCard(
            "📄", "MINI STATEMENT",
            "View recent transactions",
            new Color(220, 125, 0),
            this::miniStatement));

        actions.add(createActionCard(
            "🔐", "CHANGE PIN",
            "Update your security PIN",
            new Color(0, 145, 125),
            this::changePin));

        actions.add(createActionCard(
            "🛡️", "SECURITY CENTER",
            "Your banking is protected",
            new Color(35, 95, 155),
            this::securityInfo));

        JPanel left = new JPanel(new BorderLayout(15, 20));
        left.setOpaque(false);
        left.add(balanceCard, BorderLayout.NORTH);
        left.add(actions, BorderLayout.CENTER);

        // RIGHT SIDE ILLUSTRATION

        JPanel right = new JPanel();
        right.setOpaque(false);
        right.setPreferredSize(new Dimension(190, 100));
        right.setLayout(new BoxLayout(right, BoxLayout.Y_AXIS));

        JLabel shield = new JLabel("🛡️");
        shield.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 95));
        shield.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel safe = new JLabel("SAFE BANKING");
        safe.setForeground(cyan);
        safe.setFont(new Font("Segoe UI", Font.BOLD, 17));
        safe.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel secure = new JLabel("100% Secure Experience");
        secure.setForeground(lightText);
        secure.setFont(mainFont);
        secure.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel bank = new JLabel("🏛️");
        bank.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 65));
        bank.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel slogan = new JLabel("<html><center>YOUR MONEY.<br>YOUR FUTURE.</center></html>");
        slogan.setForeground(white);
        slogan.setFont(new Font("Segoe UI", Font.BOLD, 18));
        slogan.setAlignmentX(Component.CENTER_ALIGNMENT);

        right.add(Box.createVerticalGlue());
        right.add(shield);
        right.add(Box.createVerticalStrut(15));
        right.add(safe);
        right.add(Box.createVerticalStrut(8));
        right.add(secure);
        right.add(Box.createVerticalStrut(45));
        right.add(bank);
        right.add(Box.createVerticalStrut(15));
        right.add(slogan);
        right.add(Box.createVerticalGlue());

        content.add(left, BorderLayout.CENTER);
        content.add(right, BorderLayout.EAST);

        // FOOTER

        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        footer.setBorder(new EmptyBorder(12, 5, 5, 5));

        JLabel footerText = new JLabel(
            "ℹ  SecureBank ATM  |  Easy Banking • Smart Banking");

        footerText.setForeground(lightText);
        footerText.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        JButton logout = createButton("🚪 LOGOUT",
                                      new Color(200, 40, 55));

        logout.addActionListener(e -> {
            currentAccount = null;
            showLogin();
        });

        footer.add(footerText, BorderLayout.WEST);
        footer.add(logout, BorderLayout.EAST);

        main.add(header, BorderLayout.NORTH);
        main.add(content, BorderLayout.CENTER);
        main.add(footer, BorderLayout.SOUTH);

        add(main);

        revalidate();
        repaint();
    }

    // ================= ACTION CARD =================

    JPanel createActionCard(String icon, String title,
                            String description, Color color,
                            Runnable action) {

        JPanel card = new JPanel(new BorderLayout(12, 8));
        card.setBackground(new Color(20, 42, 82));
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(
                new Color(65, 105, 160), 1),
            new EmptyBorder(15, 15, 15, 15)));

        card.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JLabel iconLabel = new JLabel(icon);
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 36));
        iconLabel.setHorizontalAlignment(SwingConstants.CENTER);

        JPanel textPanel = new JPanel();
        textPanel.setOpaque(false);
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));

        JLabel heading = new JLabel(title);
        heading.setForeground(white);
        heading.setFont(new Font("Segoe UI", Font.BOLD, 15));

        JLabel detail = new JLabel(description);
        detail.setForeground(lightText);
        detail.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        textPanel.add(heading);
        textPanel.add(Box.createVerticalStrut(8));
        textPanel.add(detail);

        JLabel arrow = new JLabel("➜");
        arrow.setForeground(color);
        arrow.setFont(new Font("Segoe UI", Font.BOLD, 25));

        card.add(iconLabel, BorderLayout.WEST);
        card.add(textPanel, BorderLayout.CENTER);
        card.add(arrow, BorderLayout.EAST);

        card.addMouseListener(new MouseAdapter() {

            public void mouseEntered(MouseEvent e) {
                card.setBackground(new Color(35, 65, 115));
                card.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(color, 2),
                    new EmptyBorder(14, 14, 14, 14)));
            }

            public void mouseExited(MouseEvent e) {
                card.setBackground(new Color(20, 42, 82));
                card.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(
                        new Color(65, 105, 160), 1),
                    new EmptyBorder(15, 15, 15, 15)));
            }

            public void mouseClicked(MouseEvent e) {
                action.run();
            }
        });

        return card;
    }

    // ================= CUSTOM BUTTON =================

    JButton createButton(String text, Color color) {

        JButton button = new JButton(text);

        button.setFont(new Font("Segoe UI", Font.BOLD, 15));
        button.setForeground(white);
        button.setBackground(color);
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(12, 25, 12, 25));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        button.addMouseListener(new MouseAdapter() {

            public void mouseEntered(MouseEvent e) {
                button.setBackground(color.brighter());
            }

            public void mouseExited(MouseEvent e) {
                button.setBackground(color);
            }
        });

        return button;
    }

    // ================= BALANCE =================

    void updateBalance() {

        balanceLabel.setText("Rs. " +
            currentAccount.getBalance().toPlainString());
    }

    // ================= AMOUNT INPUT =================

    BigDecimal getAmount() {

        String input = JOptionPane.showInputDialog(
            this, "Enter amount (Rs.):");

        if (input == null)
            return null;

        try {
            return new BigDecimal(input.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Enter a valid numeric amount!");
        }
    }

    // ================= DEPOSIT =================

    void depositMoney() {

        try {
            BigDecimal amount = getAmount();

            if (amount == null) return;

            currentAccount.deposit(amount);
            updateBalance();

            JOptionPane.showMessageDialog(this,
                "✅ Deposit Successful!\n\nAmount: Rs. " + amount +
                "\nNew Balance: Rs. " +
                currentAccount.getBalance());

        } catch (Exception e) {
            showError(e.getMessage());
        }
    }

    // ================= WITHDRAW =================

    void withdrawMoney() {

        try {
            BigDecimal amount = getAmount();

            if (amount == null) return;

            currentAccount.withdraw(amount);
            updateBalance();

            JOptionPane.showMessageDialog(this,
                "💸 Withdrawal Successful!\n\n" +
                "Please collect your cash.\n" +
                "Remaining Balance: Rs. " +
                currentAccount.getBalance());

        } catch (Exception e) {
            showError(e.getMessage());
        }
    }

    // ================= TRANSFER =================

    void transferMoney() {

        try {
            String receiverNo = JOptionPane.showInputDialog(
                this, "Enter receiver account number:");

            if (receiverNo == null) return;

            BankAccount receiver = null;

            if (receiverNo.trim().equals(account1.getAccountNumber()))
                receiver = account1;

            if (receiverNo.trim().equals(account2.getAccountNumber()))
                receiver = account2;

            if (receiver == null)
                throw new IllegalArgumentException("Receiver account not found!");

            BigDecimal amount = getAmount();

            if (amount == null) return;

            int confirm = JOptionPane.showConfirmDialog(
                this,
                "Transfer Rs. " + amount + " to " +
                receiver.getName() + "?",
                "Confirm Transfer",
                JOptionPane.YES_NO_OPTION);

            if (confirm != JOptionPane.YES_OPTION) return;

            currentAccount.transfer(receiver, amount);
            updateBalance();

            JOptionPane.showMessageDialog(this,
                "🔄 Transfer Successful!\n\n" +
                "Receiver: " + receiver.getName() +
                "\nAmount: Rs. " + amount +
                "\nAvailable Balance: Rs. " +
                currentAccount.getBalance());

        } catch (Exception e) {
            showError(e.getMessage());
        }
    }

    // ================= MINI STATEMENT =================

    void miniStatement() {

        StringBuilder statement = new StringBuilder();

        statement.append("       SECUREBANK ATM\n");
        statement.append("================================\n");
        statement.append("Customer: ").append(currentAccount.getName()).append("\n");
        statement.append("Account: ").append(currentAccount.getAccountNumber()).append("\n");
        statement.append("Date: ").append(LocalDateTime.now().format(
            DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm"))).append("\n");
        statement.append("================================\n\n");

        if (currentAccount.getTransactions().isEmpty()) {

            statement.append("No transactions available.");

        } else {

            for (String transaction :
                    currentAccount.getTransactions()) {

                statement.append("• ")
                         .append(transaction)
                         .append("\n");
            }
        }

        statement.append("\n================================\n");
        statement.append("Available Balance: Rs. ")
                 .append(currentAccount.getBalance());

        JTextArea area = new JTextArea(statement.toString());

        area.setEditable(false);
        area.setFont(new Font("Monospaced", Font.PLAIN, 14));
        area.setBackground(new Color(240, 245, 255));
        area.setBorder(new EmptyBorder(15, 15, 15, 15));

        JOptionPane.showMessageDialog(
            this,
            new JScrollPane(area),
            "📄 Mini Statement",
            JOptionPane.INFORMATION_MESSAGE);
    }

    // ================= CHANGE PIN =================

    void changePin() {

        JPasswordField oldPinField = new JPasswordField();

        int result = JOptionPane.showConfirmDialog(
            this, oldPinField,
            "Enter Current PIN",
            JOptionPane.OK_CANCEL_OPTION);

        if (result != JOptionPane.OK_OPTION) return;

        String oldPin = new String(oldPinField.getPassword());

        if (!currentAccount.verifyPin(oldPin)) {
            showError("Incorrect current PIN!");
            return;
        }

        JPasswordField newPinField = new JPasswordField();

        result = JOptionPane.showConfirmDialog(
            this, newPinField,
            "Enter New 4-Digit PIN",
            JOptionPane.OK_CANCEL_OPTION);

        if (result != JOptionPane.OK_OPTION) return;

        String newPin = new String(newPinField.getPassword());

        try {
            currentAccount.changePin(newPin);

            JOptionPane.showMessageDialog(this,
                "🔐 PIN Changed Successfully!");

        } catch (Exception e) {
            showError(e.getMessage());
        }
    }

    // ================= SECURITY INFO =================

    void securityInfo() {

        JOptionPane.showMessageDialog(this,
            "🛡️ SECUREBANK SECURITY CENTER\n\n" +
            "✓ Secure account authentication\n" +
            "✓ Four-digit PIN protection\n" +
            "✓ Transaction confirmation\n" +
            "✓ Withdrawal limit protection\n\n" +
            "Always keep your PIN confidential.",
            "Security Center",
            JOptionPane.INFORMATION_MESSAGE);
    }

    // ================= ERROR MESSAGE =================

    void showError(String message) {

        JOptionPane.showMessageDialog(
            this,
            "⚠️ " + message,
            "Transaction Error",
            JOptionPane.ERROR_MESSAGE);
    }

    // ================= GRADIENT BACKGROUND =================

    class GradientPanel extends JPanel {

        Color color1;
        Color color2;

        GradientPanel(Color color1, Color color2) {
            this.color1 = color1;
            this.color2 = color2;
            setOpaque(false);
        }

        protected void paintComponent(Graphics g) {

            super.paintComponent(g);

            Graphics2D g2 = (Graphics2D) g.create();

            g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);

            GradientPaint gradient = new GradientPaint(
                0, 0, color1,
                getWidth(), getHeight(), color2);

            g2.setPaint(gradient);

            g2.fillRect(0, 0, getWidth(), getHeight());

            g2.dispose();
        }
    }

    // ================= MAIN METHOD =================

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            try {
                UIManager.setLookAndFeel(
                    UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                e.printStackTrace();
            }

            new ATMApp();
        });
    }
}

