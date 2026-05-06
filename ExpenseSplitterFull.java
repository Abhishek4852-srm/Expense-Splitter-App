import java.awt.*;
import java.util.*;
import javax.swing.*;

// ================= BACKEND =================
class ExpenseManager {

    ArrayList<String> members = new ArrayList<>();
    HashMap<String, Double> balances = new HashMap<>();
    ArrayList<Expense> history = new ArrayList<>();

    void addMember(String name) {
        if (!members.contains(name)) {
            members.add(name);
            balances.put(name, 0.0);
        }
    }

    // Equal split
    void addEqualExpense(String payer, double amount, String category) {

        history.add(new Expense(payer, amount, category));

        double share = amount / members.size();

        for (String m : members) {
            if (m.equals(payer)) {
                balances.put(m, balances.get(m) + (amount - share));
            } else {
                balances.put(m, balances.get(m) - share);
            }
        }
    }

    // Unequal split
    void addUnequalExpense(String payer, double amount, String category,
                           HashMap<String, Double> splitMap) {

        history.add(new Expense(payer, amount, category));

        for (String m : splitMap.keySet()) {
            double share = splitMap.get(m);

            if (m.equals(payer)) {
                balances.put(m, balances.get(m) + (amount - share));
            } else {
                balances.put(m, balances.get(m) - share);
            }
        }
    }

    HashMap<String, Double> getBalances() {
        return balances;
    }

    ArrayList<Expense> getHistory() {
        return history;
    }
}

// ================= FRONTEND =================
public class ExpenseSplitterFull {

    JFrame frame;

    JTextField amountField, memberField;
    JComboBox<String> paidByBox, categoryBox;

    DefaultListModel<String> memberModel;
    JList<String> memberList;

    JTextArea summaryArea, analyticsArea, historyArea;

    ExpenseManager manager = new ExpenseManager();

    public ExpenseSplitterFull() {

        frame = new JFrame("Expense Splitter");
        frame.setSize(1000, 600);
        frame.setLayout(new GridLayout(1, 4));

        // ===== EXPENSE PANEL =====
        JPanel expensePanel = new JPanel(new GridLayout(10, 1));
        expensePanel.setBorder(BorderFactory.createTitledBorder("Add Expense"));

        amountField = new JTextField();
        paidByBox = new JComboBox<>();
        categoryBox = new JComboBox<>(new String[]{
                "Food", "Travel", "Rent", "Shopping", "Bills", "Other"
        });

        JButton equalBtn = new JButton("Equal Split");
        JButton unequalBtn = new JButton("Unequal Split");

        expensePanel.add(new JLabel("Amount"));
        expensePanel.add(amountField);
        expensePanel.add(new JLabel("Paid By"));
        expensePanel.add(paidByBox);
        expensePanel.add(new JLabel("Category"));
        expensePanel.add(categoryBox);
        expensePanel.add(equalBtn);
        expensePanel.add(unequalBtn);

        // ===== MEMBER PANEL =====
        JPanel memberPanel = new JPanel(new BorderLayout());
        memberPanel.setBorder(BorderFactory.createTitledBorder("Members"));

        memberField = new JTextField();
        JButton addMemberBtn = new JButton("Add Member");

        memberModel = new DefaultListModel<>();
        memberList = new JList<>(memberModel);

        JPanel top = new JPanel(new GridLayout(2, 1));
        top.add(memberField);
        top.add(addMemberBtn);

        memberPanel.add(top, BorderLayout.NORTH);
        memberPanel.add(new JScrollPane(memberList), BorderLayout.CENTER);

        // ===== SUMMARY PANEL =====
        JPanel summaryPanel = new JPanel(new BorderLayout());
        summaryPanel.setBorder(BorderFactory.createTitledBorder("Summary"));

        summaryArea = new JTextArea();
        summaryArea.setEditable(false);

        summaryPanel.add(new JScrollPane(summaryArea));

        // ===== ANALYTICS + HISTORY =====
        JPanel analyticsPanel = new JPanel(new BorderLayout());
        analyticsPanel.setBorder(BorderFactory.createTitledBorder("Analytics + History"));

        analyticsArea = new JTextArea();
        historyArea = new JTextArea();

        analyticsArea.setEditable(false);
        historyArea.setEditable(false);

        JSplitPane split = new JSplitPane(
                JSplitPane.VERTICAL_SPLIT,
                new JScrollPane(analyticsArea),
                new JScrollPane(historyArea)
        );

        split.setResizeWeight(0.5);
        analyticsPanel.add(split);

        // ===== ADD PANELS =====
        frame.add(expensePanel);
        frame.add(memberPanel);
        frame.add(summaryPanel);
        frame.add(analyticsPanel);

        // ===== ADD MEMBER =====
        addMemberBtn.addActionListener(e -> {
            String name = memberField.getText().trim();

            if (!name.isEmpty()) {
                manager.addMember(name);
                memberModel.addElement(name);
                paidByBox.addItem(name);
                memberField.setText("");
            }
        });

        // ===== EQUAL SPLIT =====
        equalBtn.addActionListener(e -> {
            try {
                double amount = Double.parseDouble(amountField.getText());
                String payer = (String) paidByBox.getSelectedItem();
                String category = (String) categoryBox.getSelectedItem();

                manager.addEqualExpense(payer, amount, category);

                updateAll();
                amountField.setText("");

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(frame, "Invalid Input");
            }
        });

        // ===== UNEQUAL SPLIT =====
        unequalBtn.addActionListener(e -> {

            try {
                double amount = Double.parseDouble(amountField.getText());
                String payer = (String) paidByBox.getSelectedItem();
                String category = (String) categoryBox.getSelectedItem();

                HashMap<String, Double> splitMap = new HashMap<>();
                double total = 0;

                for (String m : manager.members) {

                    String input = JOptionPane.showInputDialog(
                            frame,
                            "Enter amount for " + m
                    );

                    double val = Double.parseDouble(input);
                    splitMap.put(m, val);
                    total += val;
                }

                if (Math.abs(total - amount) > 0.01) {
                    JOptionPane.showMessageDialog(frame,
                            "Split total must match amount!");
                    return;
                }

                manager.addUnequalExpense(payer, amount, category, splitMap);

                updateAll();
                amountField.setText("");

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(frame, "Invalid Input");
            }
        });

        frame.setVisible(true);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    }

    // ===== UPDATE METHODS =====
    void updateAll() {
        updateSummary();
        updateAnalytics();
        updateHistory();
    }

    void updateSummary() {
        summaryArea.setText("");

        for (String m : manager.getBalances().keySet()) {
            summaryArea.append(m + " : " +
                    String.format("%.2f", manager.getBalances().get(m)) + "\n");
        }
    }

    void updateAnalytics() {

        double total = 0;
        HashMap<String, Double> catMap = new HashMap<>();

        for (Expense ex : manager.getHistory()) {
            total += ex.amount;

            catMap.put(ex.category,
                    catMap.getOrDefault(ex.category, 0.0) + ex.amount);
        }

        StringBuilder sb = new StringBuilder();

        sb.append("TOTAL: ").append(total).append("\n\n");
        sb.append("CATEGORY:\n");

        for (String c : catMap.keySet()) {
            sb.append(c).append(" : ").append(catMap.get(c)).append("\n");
        }

        analyticsArea.setText(sb.toString());
    }

    void updateHistory() {

        historyArea.setText("");

        int i = 1;

        for (Expense ex : manager.getHistory()) {
            historyArea.append(i++ + ". " +
                    ex.payer + " paid " +
                    ex.amount + " for " +
                    ex.category + "\n");
        }
    }

    public static void main(String[] args) {
        new ExpenseSplitterFull();
    }
}

// ================= MODEL =================
class Expense {
    String payer;
    double amount;
    String category;
    Date date;

    Expense(String payer, double amount, String category) {
        this.payer = payer;
        this.amount = amount;
        this.category = category;
        this.date = new Date();
    }
}