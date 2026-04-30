package org.wangfuyuan.sgs.gui.family;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;

import org.wangfuyuan.sgs.data.constant.Const_UI;
import org.wangfuyuan.sgs.family.Family;
import org.wangfuyuan.sgs.family.FamilyManagement;
import org.wangfuyuan.sgs.family.FamilyMember;
import org.wangfuyuan.sgs.util.ImgUtil;

public class Panel_FamilyMain extends JPanel {
    private static final long serialVersionUID = 1L;

    private String currentPlayerId = "player_001";
    private String currentPlayerName = "???1";

    private JTabbedPane tabbedPane;
    private Panel_FamilyList familyListPanel;
    private Panel_MyFamily myFamilyPanel;
    private Panel_CreateFamily createFamilyPanel;
    private Panel_FamilyChat chatPanel;

    public Panel_FamilyMain() {
        this.setSize(Const_UI.FRAME_WIDTH, Const_UI.FRAME_HEIGHT);
        this.setLocation(0, 0);
        this.setLayout(null);
        this.setOpaque(false);

        initComponents();
    }

    private void initComponents() {
        tabbedPane = new JTabbedPane();
        tabbedPane.setSize(Const_UI.FRAME_WIDTH - 20, Const_UI.FRAME_HEIGHT - 80);
        tabbedPane.setLocation(10, 10);
        tabbedPane.setFont(new Font("????", Font.BOLD, 16));
        tabbedPane.setBackground(Color.BLACK);
        tabbedPane.setForeground(Color.WHITE);

        familyListPanel = new Panel_FamilyList();
        myFamilyPanel = new Panel_MyFamily();
        createFamilyPanel = new Panel_CreateFamily();
        chatPanel = new Panel_FamilyChat();

        tabbedPane.addTab("?????§Ò?", familyListPanel);
        tabbedPane.addTab("??????", myFamilyPanel);
        tabbedPane.addTab("????????", createFamilyPanel);
        tabbedPane.addTab("????????", chatPanel);

        add(tabbedPane);

        refreshPanels();
    }

    public void refreshPanels() {
        familyListPanel.refresh();
        myFamilyPanel.refresh();
        chatPanel.refresh();

        Family myFamily = FamilyManagement.getInstance().getFamilyByPlayer(currentPlayerId);
        if (myFamily != null) {
            tabbedPane.setEnabledAt(2, false);
            tabbedPane.setTitleAt(2, "????????(?????)");
        } else {
            tabbedPane.setEnabledAt(2, true);
            tabbedPane.setTitleAt(2, "????????");
        }
    }

    public void setCurrentPlayer(String playerId, String playerName) {
        this.currentPlayerId = playerId;
        this.currentPlayerName = playerName;
        refreshPanels();
    }

    class Panel_FamilyList extends JPanel {
        private static final long serialVersionUID = 1L;
        private JTable familyTable;
        private DefaultTableModel tableModel;
        private JButton refreshBtn;
        private JButton joinBtn;

        public Panel_FamilyList() {
            this.setLayout(null);
            this.setOpaque(false);
            initComponents();
        }

        private void initComponents() {
            String[] columnNames = {"????????", "?á½", "???", "?????", "???"};
            tableModel = new DefaultTableModel(columnNames, 0) {
                private static final long serialVersionUID = 1L;
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

            familyTable = new JTable(tableModel);
            familyTable.setFont(new Font("????", Font.PLAIN, 14));
            familyTable.setRowHeight(25);
            familyTable.setBackground(new Color(50, 50, 50));
            familyTable.setForeground(Color.WHITE);
            familyTable.setSelectionBackground(new Color(100, 100, 200));

            JScrollPane scrollPane = new JScrollPane(familyTable);
            scrollPane.setSize(700, 400);
            scrollPane.setLocation(20, 20);
            scrollPane.getViewport().setBackground(new Color(30, 30, 30));
            scrollPane.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Color.GRAY), 
                "???§Þ???", 
                TitledBorder.LEFT, 
                TitledBorder.TOP, 
                new Font("????", Font.BOLD, 16), 
                Color.WHITE));

            add(scrollPane);

            refreshBtn = new JButton("????§Ò?");
            refreshBtn.setSize(120, 40);
            refreshBtn.setLocation(20, 440);
            refreshBtn.setFont(new Font("????", Font.BOLD, 16));
            refreshBtn.addActionListener(new ActionListener() {
                public void actionPerformed(ActionEvent e) {
                    refresh();
                }
            });
            add(refreshBtn);

            joinBtn = new JButton("???????");
            joinBtn.setSize(120, 40);
            joinBtn.setLocation(160, 440);
            joinBtn.setFont(new Font("????", Font.BOLD, 16));
            joinBtn.addActionListener(new ActionListener() {
                public void actionPerformed(ActionEvent e) {
                    joinSelectedFamily();
                }
            });
            add(joinBtn);
        }

        public void refresh() {
            tableModel.setRowCount(0);
            List<Family> families = FamilyManagement.getInstance().getAllFamilies();
            for (Family family : families) {
                FamilyMember leader = family.getLeader();
                String leaderName = leader != null ? leader.getPlayerName() : "??";
                String winRate = family.getBattleWinCount() + "?/" + family.getBattleLoseCount() + "??";
                Object[] row = {
                    family.getFamilyName(),
                    leaderName,
                    family.getLevel(),
                    family.getMemberCount() + "/" + family.getMaxMembers(),
                    winRate
                };
                tableModel.addRow(row);
            }
        }

        private void joinSelectedFamily() {
            int selectedRow = familyTable.getSelectedRow();
            if (selectedRow < 0) {
                JOptionPane.showMessageDialog(this, "?????????????‰Ç", "???", JOptionPane.WARNING_MESSAGE);
                return;
            }

            Family myFamily = FamilyManagement.getInstance().getFamilyByPlayer(currentPlayerId);
            if (myFamily != null) {
                JOptionPane.showMessageDialog(this, "?????????????‰Ç", "???", JOptionPane.WARNING_MESSAGE);
                return;
            }

            String familyName = (String) tableModel.getValueAt(selectedRow, 0);
            List<Family> families = FamilyManagement.getInstance().getAllFamilies();
            for (Family family : families) {
                if (family.getFamilyName().equals(familyName)) {
                    boolean success = FamilyManagement.getInstance().joinFamily(
                        family.getFamilyId(), currentPlayerId, currentPlayerName);
                    if (success) {
                        JOptionPane.showMessageDialog(this, "?????????‰Ø" + familyName, "???", JOptionPane.INFORMATION_MESSAGE);
                        refreshPanels();
                    } else {
                        JOptionPane.showMessageDialog(this, "???????????", "????", JOptionPane.ERROR_MESSAGE);
                    }
                    break;
                }
            }
        }
    }

    class Panel_MyFamily extends JPanel {
        private static final long serialVersionUID = 1L;
        private JLabel familyNameLabel;
        private JLabel familyLevelLabel;
        private JLabel leaderLabel;
        private JLabel memberCountLabel;
        private JLabel winRateLabel;
        private JTable memberTable;
        private DefaultTableModel memberTableModel;
        private JButton leaveBtn;
        private JButton promoteBtn;
        private JButton demoteBtn;
        private JButton battleBtn;

        public Panel_MyFamily() {
            this.setLayout(null);
            this.setOpaque(false);
            initComponents();
        }

        private void initComponents() {
            JPanel infoPanel = new JPanel();
            infoPanel.setSize(700, 120);
            infoPanel.setLocation(20, 20);
            infoPanel.setLayout(null);
            infoPanel.setBackground(new Color(40, 40, 40, 200));
            infoPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Color.GRAY), 
                "???????", 
                TitledBorder.LEFT, 
                TitledBorder.TOP, 
                new Font("????", Font.BOLD, 16), 
                Color.WHITE));

            Font labelFont = new Font("????", Font.BOLD, 14);
            Color labelColor = Color.WHITE;

            familyNameLabel = new JLabel("????????????????");
            familyNameLabel.setFont(labelFont);
            familyNameLabel.setForeground(labelColor);
            familyNameLabel.setLocation(20, 30);
            familyNameLabel.setSize(300, 25);
            infoPanel.add(familyNameLabel);

            familyLevelLabel = new JLabel("????????1??");
            familyLevelLabel.setFont(labelFont);
            familyLevelLabel.setForeground(labelColor);
            familyLevelLabel.setLocation(350, 30);
            familyLevelLabel.setSize(150, 25);
            infoPanel.add(familyLevelLabel);

            leaderLabel = new JLabel("?á½??????");
            leaderLabel.setFont(labelFont);
            leaderLabel.setForeground(labelColor);
            leaderLabel.setLocation(20, 60);
            leaderLabel.setSize(300, 25);
            infoPanel.add(leaderLabel);

            memberCountLabel = new JLabel("???????0/20");
            memberCountLabel.setFont(labelFont);
            memberCountLabel.setForeground(labelColor);
            memberCountLabel.setLocation(350, 60);
            memberCountLabel.setSize(150, 25);
            infoPanel.add(memberCountLabel);

            winRateLabel = new JLabel("?????0?/0??");
            winRateLabel.setFont(labelFont);
            winRateLabel.setForeground(labelColor);
            winRateLabel.setLocation(20, 90);
            winRateLabel.setSize(300, 25);
            infoPanel.add(winRateLabel);

            add(infoPanel);

            String[] memberColumnNames = {"???????", "?¦Ë", "?????", "??"};
            memberTableModel = new DefaultTableModel(memberColumnNames, 0) {
                private static final long serialVersionUID = 1L;
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

            memberTable = new JTable(memberTableModel);
            memberTable.setFont(new Font("????", Font.PLAIN, 14));
            memberTable.setRowHeight(25);
            memberTable.setBackground(new Color(50, 50, 50));
            memberTable.setForeground(Color.WHITE);
            memberTable.setSelectionBackground(new Color(100, 100, 200));

            JScrollPane memberScrollPane = new JScrollPane(memberTable);
            memberScrollPane.setSize(700, 250);
            memberScrollPane.setLocation(20, 160);
            memberScrollPane.getViewport().setBackground(new Color(30, 30, 30));
            memberScrollPane.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Color.GRAY), 
                "????§Ò?", 
                TitledBorder.LEFT, 
                TitledBorder.TOP, 
                new Font("????", Font.BOLD, 16), 
                Color.WHITE));
            add(memberScrollPane);

            leaveBtn = new JButton("??????");
            leaveBtn.setSize(120, 40);
            leaveBtn.setLocation(20, 430);
            leaveBtn.setFont(new Font("????", Font.BOLD, 14));
            leaveBtn.addActionListener(new ActionListener() {
                public void actionPerformed(ActionEvent e) {
                    leaveFamily();
                }
            });
            add(leaveBtn);

            promoteBtn = new JButton("????????");
            promoteBtn.setSize(140, 40);
            promoteBtn.setLocation(160, 430);
            promoteBtn.setFont(new Font("????", Font.BOLD, 14));
            promoteBtn.addActionListener(new ActionListener() {
                public void actionPerformed(ActionEvent e) {
                    promoteMember();
                }
            });
            add(promoteBtn);

            demoteBtn = new JButton("??????");
            demoteBtn.setSize(120, 40);
            demoteBtn.setLocation(320, 430);
            demoteBtn.setFont(new Font("????", Font.BOLD, 14));
            demoteBtn.addActionListener(new ActionListener() {
                public void actionPerformed(ActionEvent e) {
                    demoteMember();
                }
            });
            add(demoteBtn);

            battleBtn = new JButton("????????");
            battleBtn.setSize(140, 40);
            battleBtn.setLocation(460, 430);
            battleBtn.setFont(new Font("????", Font.BOLD, 14));
            battleBtn.addActionListener(new ActionListener() {
                public void actionPerformed(ActionEvent e) {
                    startFamilyBattle();
                }
            });
            add(battleBtn);
        }

        public void refresh() {
            Family family = FamilyManagement.getInstance().getFamilyByPlayer(currentPlayerId);
            if (family == null) {
                familyNameLabel.setText("????????????????");
                familyLevelLabel.setText("????????--");
                leaderLabel.setText("?á½??--");
                memberCountLabel.setText("???????--");
                winRateLabel.setText("?????--");
                memberTableModel.setRowCount(0);
                leaveBtn.setEnabled(false);
                promoteBtn.setEnabled(false);
                demoteBtn.setEnabled(false);
                battleBtn.setEnabled(false);
                return;
            }

            FamilyMember leader = family.getLeader();
            String leaderName = leader != null ? leader.getPlayerName() : "??";

            familyNameLabel.setText("?????????" + family.getFamilyName());
            familyLevelLabel.setText("????????" + family.getLevel() + "??");
            leaderLabel.setText("?á½??" + leaderName);
            memberCountLabel.setText("???????" + family.getMemberCount() + "/" + family.getMaxMembers());
            winRateLabel.setText("?????" + family.getBattleWinCount() + "?/" + family.getBattleLoseCount() + "??");

            memberTableModel.setRowCount(0);
            for (FamilyMember member : family.getMembers()) {
                String status = member.isOnline() ? "????" : "????";
                Object[] row = {
                    member.getPlayerName(),
                    member.getRole().getName(),
                    member.getContribution(),
                    status
                };
                memberTableModel.addRow(row);
            }

            FamilyMember currentMember = family.getMember(currentPlayerId);
            boolean canManage = currentMember != null && currentMember.canManageFamily();
            
            leaveBtn.setEnabled(true);
            promoteBtn.setEnabled(canManage);
            demoteBtn.setEnabled(canManage);
            battleBtn.setEnabled(canManage);
        }

        private void leaveFamily() {
            int result = JOptionPane.showConfirmDialog(this, 
                "????????????", "???", 
                JOptionPane.YES_NO_OPTION);
            if (result == JOptionPane.YES_OPTION) {
                boolean success = FamilyManagement.getInstance().leaveFamily(currentPlayerId);
                if (success) {
                    JOptionPane.showMessageDialog(this, "????????", "???", JOptionPane.INFORMATION_MESSAGE);
                    refreshPanels();
                } else {
                    JOptionPane.showMessageDialog(this, "???????á½??????????", "????", JOptionPane.ERROR_MESSAGE);
                }
            }
        }

        private void promoteMember() {
            int selectedRow = memberTable.getSelectedRow();
            if (selectedRow < 0) {
                JOptionPane.showMessageDialog(this, "???????????????", "???", JOptionPane.WARNING_MESSAGE);
                return;
            }
            String memberName = (String) memberTableModel.getValueAt(selectedRow, 0);
            Family family = FamilyManagement.getInstance().getFamilyByPlayer(currentPlayerId);
            if (family != null) {
                for (FamilyMember member : family.getMembers()) {
                    if (member.getPlayerName().equals(memberName)) {
                        if (member.getRole().getLevel() >= 2) {
                            JOptionPane.showMessageDialog(this, "?¨®?????????????á½??", "???", JOptionPane.WARNING_MESSAGE);
                            return;
                        }
                        boolean success = FamilyManagement.getInstance().setMemberRole(
                            currentPlayerId, member.getPlayerId(), org.wangfuyuan.sgs.family.FamilyRole.ELDER);
                        if (success) {
                            JOptionPane.showMessageDialog(this, "??¦Ã????", "???", JOptionPane.INFORMATION_MESSAGE);
                            refresh();
                        } else {
                            JOptionPane.showMessageDialog(this, "???????????????", "????", JOptionPane.ERROR_MESSAGE);
                        }
                        break;
                    }
                }
            }
        }

        private void demoteMember() {
            int selectedRow = memberTable.getSelectedRow();
            if (selectedRow < 0) {
                JOptionPane.showMessageDialog(this, "???????????????", "???", JOptionPane.WARNING_MESSAGE);
                return;
            }
            String memberName = (String) memberTableModel.getValueAt(selectedRow, 0);
            Family family = FamilyManagement.getInstance().getFamilyByPlayer(currentPlayerId);
            if (family != null) {
                for (FamilyMember member : family.getMembers()) {
                    if (member.getPlayerName().equals(memberName)) {
                        if (member.getRole().getLevel() <= 1) {
                            JOptionPane.showMessageDialog(this, "?¨®???????????????", "???", JOptionPane.WARNING_MESSAGE);
                            return;
                        }
                        boolean success = FamilyManagement.getInstance().setMemberRole(
                            currentPlayerId, member.getPlayerId(), org.wangfuyuan.sgs.family.FamilyRole.MEMBER);
                        if (success) {
                            JOptionPane.showMessageDialog(this, "????????", "???", JOptionPane.INFORMATION_MESSAGE);
                            refresh();
                        } else {
                            JOptionPane.showMessageDialog(this, "???????????????", "????", JOptionPane.ERROR_MESSAGE);
                        }
                        break;
                    }
                }
            }
        }

        private void startFamilyBattle() {
            List<Family> families = FamilyManagement.getInstance().getAllFamilies();
            Family myFamily = FamilyManagement.getInstance().getFamilyByPlayer(currentPlayerId);
            
            if (families.size() < 2) {
                JOptionPane.showMessageDialog(this, "???????????????????", "???", JOptionPane.WARNING_MESSAGE);
                return;
            }

            String[] familyNames = new String[families.size() - 1];
            int idx = 0;
            for (Family family : families) {
                if (!family.getFamilyId().equals(myFamily.getFamilyId())) {
                    familyNames[idx++] = family.getFamilyName();
                }
            }

            if (familyNames.length == 0) {
                JOptionPane.showMessageDialog(this, "???????????????????", "???", JOptionPane.WARNING_MESSAGE);
                return;
            }

            String selected = (String) JOptionPane.showInputDialog(this, 
                "???????????‰Ø", 
                "????????", 
                JOptionPane.QUESTION_MESSAGE, 
                null, 
                familyNames, 
                familyNames[0]);

            if (selected != null) {
                for (Family family : families) {
                    if (family.getFamilyName().equals(selected)) {
                        org.wangfuyuan.sgs.family.FamilyBattle battle = FamilyManagement.getInstance().startFamilyBattle(
                            myFamily.getFamilyId(), family.getFamilyId());
                        if (battle != null) {
                            StringBuilder sb = new StringBuilder();
                            sb.append("??????????\n\n");
                            for (String log : battle.getBattleLog()) {
                                sb.append(log).append("\n");
                            }
                            sb.append("\n??????‰Ø").append(battle.getWinnerFamilyName());
                            JOptionPane.showMessageDialog(this, sb.toString(), "??????", JOptionPane.INFORMATION_MESSAGE);
                            refresh();
                        }
                        break;
                    }
                }
            }
        }
    }

    class Panel_CreateFamily extends JPanel {
        private static final long serialVersionUID = 1L;
        private JTextField nameField;
        private JButton createBtn;

        public Panel_CreateFamily() {
            this.setLayout(null);
            this.setOpaque(false);
            initComponents();
        }

        private void initComponents() {
            JLabel titleLabel = new JLabel("?????????");
            titleLabel.setFont(new Font("????", Font.BOLD, 24));
            titleLabel.setForeground(Color.WHITE);
            titleLabel.setLocation(300, 50);
            titleLabel.setSize(200, 40);
            add(titleLabel);

            JLabel nameLabel = new JLabel("?????????");
            nameLabel.setFont(new Font("????", Font.BOLD, 18));
            nameLabel.setForeground(Color.WHITE);
            nameLabel.setLocation(200, 150);
            nameLabel.setSize(120, 30);
            add(nameLabel);

            nameField = new JTextField();
            nameField.setFont(new Font("????", Font.PLAIN, 16));
            nameField.setLocation(320, 150);
            nameField.setSize(250, 35);
            add(nameField);

            JLabel hintLabel = new JLabel("??????????????????????á½??");
            hintLabel.setFont(new Font("????", Font.PLAIN, 14));
            hintLabel.setForeground(Color.YELLOW);
            hintLabel.setLocation(280, 200);
            hintLabel.setSize(300, 25);
            add(hintLabel);

            createBtn = new JButton("????????");
            createBtn.setFont(new Font("????", Font.BOLD, 18));
            createBtn.setLocation(300, 280);
            createBtn.setSize(180, 50);
            createBtn.addActionListener(new ActionListener() {
                public void actionPerformed(ActionEvent e) {
                    createFamily();
                }
            });
            add(createBtn);
        }

        private void createFamily() {
            String familyName = nameField.getText().trim();
            if (familyName.isEmpty()) {
                JOptionPane.showMessageDialog(this, "??????????????", "???", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (familyName.length() < 2 || familyName.length() > 10) {
                JOptionPane.showMessageDialog(this, "????????????????2-10????????", "???", JOptionPane.WARNING_MESSAGE);
                return;
            }

            Family myFamily = FamilyManagement.getInstance().getFamilyByPlayer(currentPlayerId);
            if (myFamily != null) {
                JOptionPane.showMessageDialog(this, "?????????????ÈÉ?????????????‰Ç", "???", JOptionPane.WARNING_MESSAGE);
                return;
            }

            Family newFamily = FamilyManagement.getInstance().createFamily(
                familyName, currentPlayerId, currentPlayerName);
            if (newFamily != null) {
                JOptionPane.showMessageDialog(this, "??????????‰Ø" + familyName, "???", JOptionPane.INFORMATION_MESSAGE);
                nameField.setText("");
                refreshPanels();
            } else {
                JOptionPane.showMessageDialog(this, "????????????????????????????", "????", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    class Panel_FamilyChat extends JPanel {
        private static final long serialVersionUID = 1L;
        private javax.swing.JTextArea chatArea;
        private JTextField inputField;
        private JButton sendBtn;

        public Panel_FamilyChat() {
            this.setLayout(null);
            this.setOpaque(false);
            initComponents();
        }

        private void initComponents() {
            chatArea = new javax.swing.JTextArea();
            chatArea.setEditable(false);
            chatArea.setFont(new Font("????", Font.PLAIN, 14));
            chatArea.setBackground(new Color(40, 40, 40));
            chatArea.setForeground(Color.WHITE);
            chatArea.setLineWrap(true);

            JScrollPane chatScrollPane = new JScrollPane(chatArea);
            chatScrollPane.setSize(700, 380);
            chatScrollPane.setLocation(20, 20);
            chatScrollPane.getViewport().setBackground(new Color(30, 30, 30));
            chatScrollPane.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Color.GRAY), 
                "??????????", 
                TitledBorder.LEFT, 
                TitledBorder.TOP, 
                new Font("????", Font.BOLD, 16), 
                Color.WHITE));
            add(chatScrollPane);

            inputField = new JTextField();
            inputField.setFont(new Font("????", Font.PLAIN, 14));
            inputField.setSize(550, 40);
            inputField.setLocation(20, 420);
            add(inputField);

            sendBtn = new JButton("????");
            sendBtn.setFont(new Font("????", Font.BOLD, 16));
            sendBtn.setSize(130, 40);
            sendBtn.setLocation(590, 420);
            sendBtn.addActionListener(new ActionListener() {
                public void actionPerformed(ActionEvent e) {
                    sendMessage();
                }
            });
            add(sendBtn);
        }

        public void refresh() {
            Family family = FamilyManagement.getInstance().getFamilyByPlayer(currentPlayerId);
            if (family == null) {
                chatArea.setText("??????§Þ????¦Ê¦Ì??ÈÉ????????????????‰^\n");
                inputField.setEnabled(false);
                sendBtn.setEnabled(false);
                return;
            }

            inputField.setEnabled(true);
            sendBtn.setEnabled(true);

            chatArea.setText("");
            for (org.wangfuyuan.sgs.family.ChatMessage msg : family.getChatRoom().getMessages()) {
                chatArea.append(msg.toString() + "\n");
            }
            chatArea.setCaretPosition(chatArea.getText().length());
        }

        private void sendMessage() {
            String content = inputField.getText().trim();
            if (content.isEmpty()) {
                return;
            }

            Family family = FamilyManagement.getInstance().getFamilyByPlayer(currentPlayerId);
            if (family != null) {
                family.getChatRoom().addMessage(currentPlayerId, currentPlayerName, content);
                inputField.setText("");
                refresh();
            }
        }
    }

    public void paintComponent(Graphics g) {
        g.drawImage(ImgUtil.getJpgImgByName("bg"), 0, 0, this.getWidth(), this.getHeight(), null);
        super.paintComponents(g);
    }
}

