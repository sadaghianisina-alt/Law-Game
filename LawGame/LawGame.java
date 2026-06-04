import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.io.File;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

public class LawGame extends JFrame {
    private final Color background = new Color(23, 28, 38);
    private final Color sidePanel = new Color(31, 38, 51);
    private final Color cardColor = new Color(245, 247, 250);
    private final Color ink = new Color(26, 32, 44);
    private final Color accent = new Color(66, 153, 225);
    private final Color success = new Color(72, 187, 120);
    private final Color danger = new Color(229, 62, 62);

    private PlayerState player;
    private ArrayList<CaseStage> stages;
    private JLabel titleLabel;
    private JLabel statsLabel;
    private JTextArea lessonArea;
    private JPanel gamePanel;
    private JButton startButton;
    private JButton profileButton;
    private JButton menuButton;
    private Timer timer;

    public LawGame() {
        super("LawGame: Trial Quest");
        player = null;
        stages = CaseBook.buildStages();
        buildGui();
        showMainMenu();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                new LawGame().setVisible(true);
            }
        });
    }

    private void buildGui() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1120, 760);
        setMinimumSize(new Dimension(980, 660));
        setLocationRelativeTo(null);
        getContentPane().setBackground(background);
        setLayout(new BorderLayout());

        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(new Color(28, 34, 46));
        top.setBorder(BorderFactory.createEmptyBorder(12, 18, 12, 18));
        top.setPreferredSize(new Dimension(1000, 82));
        add(top, BorderLayout.NORTH);

        titleLabel = new JLabel();
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 25));
        top.add(titleLabel, BorderLayout.WEST);

        statsLabel = new JLabel();
        statsLabel.setForeground(new Color(198, 208, 224));
        statsLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        top.add(statsLabel, BorderLayout.EAST);

        JPanel left = new JPanel(new BorderLayout(0, 12));
        left.setPreferredSize(new Dimension(370, 650));
        left.setBackground(sidePanel);
        left.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));
        add(left, BorderLayout.WEST);

        JLabel lessonTitle = new JLabel("Court Lesson");
        lessonTitle.setForeground(Color.WHITE);
        lessonTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        left.add(lessonTitle, BorderLayout.NORTH);

        lessonArea = new JTextArea();
        lessonArea.setEditable(false);
        lessonArea.setLineWrap(true);
        lessonArea.setWrapStyleWord(true);
        lessonArea.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        lessonArea.setForeground(new Color(238, 241, 245));
        lessonArea.setBackground(new Color(43, 51, 66));
        lessonArea.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
        left.add(new JScrollPane(lessonArea), BorderLayout.CENTER);

        JPanel controls = new JPanel(new GridLayout(3, 1, 0, 10));
        controls.setBackground(sidePanel);
        controls.setPreferredSize(new Dimension(330, 155));
        left.add(controls, BorderLayout.SOUTH);

        startButton = makeButton("Start Mini-Game", accent);
        startButton.addActionListener(event -> startMiniGame(currentStage().getMiniGameType()));
        controls.add(startButton);

        profileButton = makeButton("Profile / Achievements", new Color(74, 85, 104));
        profileButton.addActionListener(event -> showProfile());
        controls.add(profileButton);

        menuButton = makeButton("Save Menu", new Color(74, 85, 104));
        menuButton.addActionListener(event -> showMainMenu());
        controls.add(menuButton);

        gamePanel = new JPanel(null);
        gamePanel.setBackground(cardColor);
        add(gamePanel, BorderLayout.CENTER);
    }

    private CaseStage currentStage() {
        return stages.get(Math.min(player.getCurrentStage(), stages.size() - 1));
    }

    private void showMainMenu() {
        stopTimer();
        titleLabel.setText("LawGame: Trial Quest");
        statsLabel.setText("Main Menu");
        lessonArea.setText(
            "Choose a save file to continue State v. Rivera, create a new save with a player name, or delete an old save.\n\n"
            + "Each save is a separate text file. The game still auto-saves after each completed stage."
        );

        startButton.setText("New Save");
        startButton.setEnabled(true);
        for (java.awt.event.ActionListener listener : startButton.getActionListeners()) {
            startButton.removeActionListener(listener);
        }
        startButton.addActionListener(event -> createNewSave());

        profileButton.setText("Refresh Saves");
        profileButton.setEnabled(true);
        for (java.awt.event.ActionListener listener : profileButton.getActionListeners()) {
            profileButton.removeActionListener(listener);
        }
        profileButton.addActionListener(event -> showMainMenu());

        menuButton.setText("Exit");
        for (java.awt.event.ActionListener listener : menuButton.getActionListeners()) {
            menuButton.removeActionListener(listener);
        }
        menuButton.addActionListener(event -> System.exit(0));

        gamePanel.removeAll();
        gamePanel.repaint();

        JLabel header = header("Save Files");
        gamePanel.add(header);

        ArrayList<File> saves = SaveManager.getSaveFiles();
        if (saves.size() == 0) {
            addCenteredMessage("No Saves Yet", "Click New Save to create a player and start the case.");
        } else {
            for (int i = 0; i < saves.size(); i++) {
                File saveFile = saves.get(i);
                addSaveCard(saveFile, i);
            }
        }
    }

    private void addSaveCard(File saveFile, int index) {
        JPanel card = new RoundedPanel(Color.WHITE);
        card.setLayout(null);
        card.setBounds(38, 78 + index * 92, 735, 76);
        card.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
        gamePanel.add(card);

        JLabel label = new JLabel(SaveManager.describeSave(saveFile));
        label.setBounds(18, 10, 450, 52);
        label.setFont(new Font("Segoe UI", Font.BOLD, 14));
        label.setForeground(ink);
        card.add(label);

        JButton loadButton = makeButton("Load", accent);
        loadButton.setBounds(490, 17, 95, 42);
        loadButton.addActionListener(event -> loadSave(saveFile));
        card.add(loadButton);

        JButton deleteButton = makeButton("Delete", danger);
        deleteButton.setBounds(600, 17, 105, 42);
        deleteButton.addActionListener(event -> deleteSave(saveFile));
        card.add(deleteButton);
    }

    private void createNewSave() {
        String name = JOptionPane.showInputDialog(this, "Enter player name for this save:", "New Save", JOptionPane.PLAIN_MESSAGE);
        if (name == null) {
            return;
        }

        name = name.trim();
        if (name.length() == 0) {
            JOptionPane.showMessageDialog(this, "Please enter a player name.");
            return;
        }

        player = SaveManager.createNewSave(name);
        restoreGameButtons();
        showStageIntro();
    }

    private void loadSave(File saveFile) {
        player = SaveManager.load(saveFile);
        restoreGameButtons();
        showStageIntro();
    }

    private void deleteSave(File saveFile) {
        int result = JOptionPane.showConfirmDialog(
            this,
            "Delete this save file?\n" + saveFile.getName(),
            "Delete Save",
            JOptionPane.YES_NO_OPTION
        );

        if (result == JOptionPane.YES_OPTION) {
            SaveManager.deleteSave(saveFile);
            showMainMenu();
        }
    }

    private void restoreGameButtons() {
        startButton.setText("Start Mini-Game");
        for (java.awt.event.ActionListener listener : startButton.getActionListeners()) {
            startButton.removeActionListener(listener);
        }
        startButton.addActionListener(event -> startMiniGame(currentStage().getMiniGameType()));

        profileButton.setText("Profile / Achievements");
        for (java.awt.event.ActionListener listener : profileButton.getActionListeners()) {
            profileButton.removeActionListener(listener);
        }
        profileButton.addActionListener(event -> showProfile());

        menuButton.setText("Save Menu");
        for (java.awt.event.ActionListener listener : menuButton.getActionListeners()) {
            menuButton.removeActionListener(listener);
        }
        menuButton.addActionListener(event -> showMainMenu());
    }

    private void showStageIntro() {
        stopTimer();
        updateHeader();
        gamePanel.removeAll();
        gamePanel.repaint();

        if (player.getCurrentStage() >= stages.size()) {
            titleLabel.setText("Trial Complete");
            lessonArea.setText("You completed State v. Rivera and practiced courtroom skills from search rights through verdict.");
            addCenteredMessage("Case Closed", "All 10 stages are complete. Your progress is saved in this save file.");
            startButton.setEnabled(false);
            return;
        }

        CaseStage stage = currentStage();
        titleLabel.setText(stage.getTitle());
        lessonArea.setText(stage.getTopic() + "\n\n" + stage.getLesson());
        addCenteredMessage(stage.getTopic(), "Start the mini-game when ready. The game auto-saves only after the stage is complete.");
        startButton.setEnabled(true);
    }

    private void updateHeader() {
        int stageNumber = Math.min(player.getCurrentStage() + 1, stages.size());
        statsLabel.setText(player.getName() + "  |  Stage " + stageNumber + "/10  |  Score " + player.getScore());
    }

    private void addCenteredMessage(String heading, String body) {
        JPanel card = new RoundedPanel(Color.WHITE);
        card.setLayout(new BorderLayout());
        card.setBounds(135, 160, 560, 245);
        card.setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));
        gamePanel.add(card);

        JLabel h = new JLabel(heading, SwingConstants.CENTER);
        h.setFont(new Font("Segoe UI", Font.BOLD, 26));
        h.setForeground(ink);
        card.add(h, BorderLayout.NORTH);

        JLabel b = new JLabel("<html><div style='text-align:center;'>" + body + "</div></html>", SwingConstants.CENTER);
        b.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        b.setForeground(new Color(74, 85, 104));
        card.add(b, BorderLayout.CENTER);
    }

    private void startMiniGame(MiniGameType type) {
        stopTimer();
        startButton.setEnabled(false);
        gamePanel.removeAll();
        gamePanel.repaint();
        requestFocusInWindow();

        if (type == MiniGameType.EVIDENCE_RUNNER) {
            startEvidenceRunner();
        } else if (type == MiniGameType.EVIDENCE_SORT) {
            startEvidenceSort();
        } else if (type == MiniGameType.JURY_SELECTION) {
            startJurySelection();
        } else if (type == MiniGameType.OBJECTION_TIMING) {
            startObjectionTiming();
        } else {
            startContradictionSpotter();
        }
    }

    private void completeStage(int points, String feedback) {
        stopTimer();
        CaseStage stage = currentStage();
        player.addScore(points);
        player.addEthicalChoice();
        player.completeCase(stage.getTitle());

        if (stage.getMiniGameType() == MiniGameType.EVIDENCE_RUNNER || stage.getMiniGameType() == MiniGameType.EVIDENCE_SORT) {
            player.addEvidenceWin();
        }
        if (stage.getMiniGameType() == MiniGameType.OBJECTION_TIMING) {
            player.addObjectionWin();
        }
        if (player.getCurrentStage() == 0) {
            player.unlock(Achievement.RIGHTS_DEFENDER);
        }

        player.setCurrentStage(player.getCurrentStage() + 1);
        if (player.getCurrentStage() >= stages.size()) {
            player.unlock(Achievement.TRIAL_CHAMPION);
        }

        SaveManager.save(player);
        JOptionPane.showMessageDialog(this, feedback + "\n\n+" + points + " points\nProgress auto-saved to your save file.");
        showStageIntro();
    }

    private void startEvidenceRunner() {
        JLabel header = header("Use arrow keys to collect green exhibits. Avoid red rumor traps.");
        gamePanel.add(header);

        RunnerPanel runner = new RunnerPanel();
        runner.setBounds(50, 88, 720, 430);
        gamePanel.add(runner);
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                runner.requestFocusInWindow();
            }
        });
        gamePanel.repaint();
    }

    private class RunnerPanel extends JPanel {
        private Rectangle playerBox;
        private ArrayList<Rectangle> evidence;
        private ArrayList<Rectangle> rumors;
        private int hits;

        public RunnerPanel() {
            setBackground(new Color(26, 32, 44));
            setFocusable(true);
            playerBox = new Rectangle(330, 190, 32, 32);
            evidence = new ArrayList<Rectangle>();
            rumors = new ArrayList<Rectangle>();
            evidence.add(new Rectangle(60, 60, 30, 30));
            evidence.add(new Rectangle(620, 54, 30, 30));
            evidence.add(new Rectangle(120, 330, 30, 30));
            evidence.add(new Rectangle(530, 325, 30, 30));
            evidence.add(new Rectangle(345, 92, 30, 30));
            rumors.add(new Rectangle(250, 180, 42, 42));
            rumors.add(new Rectangle(455, 208, 42, 42));
            rumors.add(new Rectangle(350, 335, 42, 42));

            addKeyListener(new KeyAdapter() {
                public void keyPressed(KeyEvent event) {
                    move(event.getKeyCode());
                }
            });
        }

        private void move(int keyCode) {
            int speed = 18;
            if (keyCode == KeyEvent.VK_LEFT) {
                playerBox.x -= speed;
            } else if (keyCode == KeyEvent.VK_RIGHT) {
                playerBox.x += speed;
            } else if (keyCode == KeyEvent.VK_UP) {
                playerBox.y -= speed;
            } else if (keyCode == KeyEvent.VK_DOWN) {
                playerBox.y += speed;
            }

            playerBox.x = Math.max(0, Math.min(getWidth() - playerBox.width, playerBox.x));
            playerBox.y = Math.max(0, Math.min(getHeight() - playerBox.height, playerBox.y));

            for (int i = evidence.size() - 1; i >= 0; i--) {
                if (playerBox.intersects(evidence.get(i))) {
                    evidence.remove(i);
                }
            }

            for (int i = rumors.size() - 1; i >= 0; i--) {
                if (playerBox.intersects(rumors.get(i))) {
                    rumors.remove(i);
                    hits++;
                }
            }

            repaint();
            if (evidence.size() == 0) {
                completeStage(Math.max(45, 100 - hits * 15), "You collected the exhibits. Rumor traps hit: " + hits + ".");
            }
        }

        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g = (Graphics2D) graphics;
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(accent);
            g.fillRoundRect(playerBox.x, playerBox.y, playerBox.width, playerBox.height, 10, 10);
            g.setColor(success);
            for (Rectangle item : evidence) {
                g.fillOval(item.x, item.y, item.width, item.height);
            }
            g.setColor(danger);
            for (Rectangle item : rumors) {
                g.fillRoundRect(item.x, item.y, item.width, item.height, 8, 8);
            }
        }
    }

    private void startEvidenceSort() {
        gamePanel.add(header("Drag each card into ADMIT or EXCLUDE."));
        DropZone admit = new DropZone("ADMIT", true, success);
        DropZone exclude = new DropZone("EXCLUDE", false, danger);
        admit.setBounds(40, 86, 300, 230);
        exclude.setBounds(370, 86, 300, 230);
        gamePanel.add(admit);
        gamePanel.add(exclude);

        String[][] cards = {
            {"Security camera timestamp", "true"},
            {"Anonymous hallway rumor", "false"},
            {"Signed laptop checkout form", "true"},
            {"Witness guessing what happened", "false"},
            {"Repair shop receipt", "true"},
            {"Edited meme about Rivera", "false"}
        };

        for (int i = 0; i < cards.length; i++) {
            EvidenceCard card = new EvidenceCard(cards[i][0], Boolean.parseBoolean(cards[i][1]));
            card.setBounds(55 + (i % 3) * 215, 350 + (i / 3) * 82, 190, 56);
            gamePanel.add(card);
        }
        gamePanel.repaint();
    }

    private class EvidenceCard extends JLabel {
        private boolean admissible;
        private boolean placed;
        private Point dragOffset;

        public EvidenceCard(String text, boolean admissible) {
            super(text, SwingConstants.CENTER);
            this.admissible = admissible;
            dragOffset = new Point(0, 0);
            setOpaque(true);
            setBackground(Color.WHITE);
            setForeground(ink);
            setFont(new Font("Segoe UI", Font.BOLD, 12));
            setBorder(BorderFactory.createLineBorder(new Color(203, 213, 224)));

            addMouseListener(new MouseAdapter() {
                public void mousePressed(MouseEvent event) {
                    if (!placed) {
                        dragOffset = event.getPoint();
                        gamePanel.setComponentZOrder(EvidenceCard.this, 0);
                    }
                }

                public void mouseReleased(MouseEvent event) {
                    if (!placed) {
                        tryPlaceCard(EvidenceCard.this);
                    }
                }
            });
            addMouseMotionListener(new MouseMotionAdapter() {
                public void mouseDragged(MouseEvent event) {
                    if (!placed) {
                        int x = getX() + event.getX() - dragOffset.x;
                        int y = getY() + event.getY() - dragOffset.y;
                        setLocation(x, y);
                    }
                }
            });
        }

        public boolean isAdmissible() {
            return admissible;
        }

        public boolean isPlaced() {
            return placed;
        }

        public void place() {
            placed = true;
        }
    }

    private class DropZone extends JPanel {
        private boolean admits;
        private int total;
        private int correct;

        public DropZone(String title, boolean admits, Color color) {
            this.admits = admits;
            setLayout(null);
            setBackground(Color.WHITE);
            setBorder(BorderFactory.createLineBorder(color, 3));

            JLabel label = new JLabel(title, SwingConstants.CENTER);
            label.setOpaque(true);
            label.setBackground(color);
            label.setForeground(Color.WHITE);
            label.setFont(new Font("Segoe UI", Font.BOLD, 16));
            label.setBounds(0, 0, 300, 42);
            add(label);
        }
    }

    private void tryPlaceCard(EvidenceCard card) {
        Point center = new Point(card.getX() + card.getWidth() / 2, card.getY() + card.getHeight() / 2);
        for (java.awt.Component component : gamePanel.getComponents()) {
            if (component instanceof DropZone) {
                DropZone zone = (DropZone) component;
                if (zone.getBounds().contains(center)) {
                    card.place();
                    gamePanel.remove(card);
                    card.setBounds(18, 56 + zone.total * 34, 260, 30);
                    zone.add(card);
                    zone.total++;
                    if (card.isAdmissible() == zone.admits) {
                        zone.correct++;
                    }
                    zone.repaint();
                    gamePanel.repaint();
                    checkEvidenceSortComplete();
                    return;
                }
            }
        }
    }

    private void checkEvidenceSortComplete() {
        int placed = 0;
        int correct = 0;
        for (java.awt.Component component : gamePanel.getComponents()) {
            if (component instanceof DropZone) {
                DropZone zone = (DropZone) component;
                placed += zone.total;
                correct += zone.correct;
            }
        }

        if (placed == 6) {
            completeStage(40 + correct * 10, "Evidence sorted. Correct cards: " + correct + "/6.");
        }
    }

    private void startJurySelection() {
        gamePanel.add(header("Select 6 fair jurors. Avoid people who already decided the case."));
        String[][] jurors = {
            {"Alex", "Can listen to both sides", "true"},
            {"Blair", "Says Rivera is guilty already", "false"},
            {"Casey", "Needs evidence before deciding", "true"},
            {"Devon", "Hates all defendants", "false"},
            {"Elliot", "Understands presumption of innocence", "true"},
            {"Finley", "Will follow the judge's rules", "true"},
            {"Gray", "Only trusts rumors online", "false"},
            {"Harper", "Can be fair to both sides", "true"},
            {"Indigo", "Friend of a key witness", "false"},
            {"Jordan", "Comfortable saying not guilty if proof is weak", "true"}
        };

        final int[] selected = {0};
        final int[] fair = {0};
        for (int i = 0; i < jurors.length; i++) {
            JButton card = makeButton("<html><b>" + jurors[i][0] + "</b><br>" + jurors[i][1] + "</html>", Color.WHITE);
            card.setForeground(ink);
            card.setBounds(28 + (i % 5) * 150, 95 + (i / 5) * 132, 138, 100);
            boolean isFair = Boolean.parseBoolean(jurors[i][2]);
            card.addActionListener(event -> {
                card.setEnabled(false);
                selected[0]++;
                if (isFair) {
                    fair[0]++;
                    card.setBackground(new Color(198, 246, 213));
                } else {
                    card.setBackground(new Color(254, 215, 215));
                }
                if (selected[0] == 6) {
                    completeStage(40 + fair[0] * 10, "Jury selected. Fair jurors chosen: " + fair[0] + "/6.");
                }
            });
            gamePanel.add(card);
        }
    }

    private void startObjectionTiming() {
        gamePanel.add(header("Object fast when the question breaks a rule."));
        JLabel prompt = bigPrompt();
        gamePanel.add(prompt);
        JLabel timeLabel = new JLabel("Time: 100");
        timeLabel.setBounds(44, 84, 200, 30);
        timeLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        gamePanel.add(timeLabel);

        String[][] rounds = {
            {"What did your friend tell you Rivera admitted?", "Hearsay"},
            {"What color shoes do you like?", "Relevance"},
            {"You think Rivera probably planned this, right?", "Speculation"},
            {"What did you personally see at 3:10?", "No Objection"},
            {"Did another student say Rivera had the laptop?", "Hearsay"}
        };

        final int[] index = {0};
        final int[] correct = {0};
        final int[] time = {100};
        prompt.setText("<html><div style='text-align:center;'>" + rounds[0][0] + "</div></html>");

        String[] answers = {"Hearsay", "Relevance", "Speculation", "No Objection"};
        for (int i = 0; i < answers.length; i++) {
            JButton button = makeButton(answers[i], accent);
            button.setBounds(45 + i * 182, 390, 160, 56);
            String answer = answers[i];
            button.addActionListener(event -> answerObjection(rounds, index, correct, time, prompt, answer));
            gamePanel.add(button);
        }

        timer = new Timer(120, event -> {
            time[0] -= 3;
            timeLabel.setText("Time: " + Math.max(0, time[0]));
            if (time[0] <= 0) {
                answerObjection(rounds, index, correct, time, prompt, "Too Late");
            }
        });
        timer.start();
    }

    private void answerObjection(String[][] rounds, int[] index, int[] correct, int[] time, JLabel prompt, String answer) {
        if (answer.equals(rounds[index[0]][1])) {
            correct[0]++;
        }
        index[0]++;
        time[0] = 100;
        if (index[0] >= rounds.length) {
            completeStage(45 + correct[0] * 10, "Objection round complete. Correct calls: " + correct[0] + "/" + rounds.length + ".");
        } else {
            prompt.setText("<html><div style='text-align:center;'>" + rounds[index[0]][0] + "</div></html>");
        }
    }

    private void startContradictionSpotter() {
        gamePanel.add(header("Click contradictions in the witness board before time runs out."));
        JLabel timeLabel = new JLabel("Time: 30");
        timeLabel.setBounds(32, 75, 160, 30);
        timeLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        gamePanel.add(timeLabel);

        String[][] board = {
            {"Saw 3:10", "Saw 4:30", "Blue bag", "Receipt"},
            {"No glasses", "Wore glasses", "Camera", "Locker"},
            {"Heard rumor", "Personal view", "Door open", "Door locked"},
            {"Signed form", "No signature", "Same route", "Clear timeline"}
        };
        boolean[][] contradictions = {
            {false, true, false, false},
            {false, true, false, false},
            {true, false, false, true},
            {false, true, false, false}
        };

        final int[] found = {0};
        final int[] time = {30};
        for (int row = 0; row < board.length; row++) {
            for (int col = 0; col < board[row].length; col++) {
                JButton tile = makeButton(board[row][col], accent);
                tile.setBounds(62 + col * 178, 130 + row * 82, 154, 56);
                boolean isContradiction = contradictions[row][col];
                tile.addActionListener(event -> {
                    tile.setEnabled(false);
                    if (isContradiction) {
                        found[0]++;
                        tile.setBackground(success);
                    } else {
                        tile.setBackground(danger);
                    }
                    if (found[0] == 5) {
                        completeStage(95, "You caught the major contradictions and weakened the testimony.");
                    }
                });
                gamePanel.add(tile);
            }
        }

        timer = new Timer(1000, event -> {
            time[0]--;
            timeLabel.setText("Time: " + time[0]);
            if (time[0] <= 0) {
                completeStage(35 + found[0] * 10, "Time is up. Contradictions found: " + found[0] + "/5.");
            }
        });
        timer.start();
    }

    private JLabel header(String text) {
        JLabel label = new JLabel(text);
        label.setBounds(24, 20, 760, 40);
        label.setFont(new Font("Segoe UI", Font.BOLD, 17));
        label.setForeground(ink);
        return label;
    }

    private JLabel bigPrompt() {
        JLabel label = new JLabel("", SwingConstants.CENTER);
        label.setBounds(42, 135, 760, 190);
        label.setOpaque(true);
        label.setBackground(Color.WHITE);
        label.setForeground(ink);
        label.setBorder(BorderFactory.createLineBorder(new Color(203, 213, 224)));
        label.setFont(new Font("Segoe UI", Font.BOLD, 20));
        return label;
    }

    private JButton makeButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
        return button;
    }

    private void showProfile() {
        String text = "Player: " + player.getName()
            + "\nScore: " + player.getScore()
            + "\nStage: " + Math.min(player.getCurrentStage() + 1, stages.size()) + "/10"
            + "\nEthical choices: " + player.getEthicalChoices()
            + "\nEvidence wins: " + player.getEvidenceWins()
            + "\nObjections won: " + player.getObjectionsWon()
            + "\n\nCompleted stages:\n" + listText(player.getCompletedCases())
            + "\nAchievements:\n" + listText(player.getAchievements());
        JOptionPane.showMessageDialog(this, text, "Profile", JOptionPane.INFORMATION_MESSAGE);
    }

    private String listText(ArrayList<String> items) {
        if (items.size() == 0) {
            return "- None yet\n";
        }
        String text = "";
        for (String item : items) {
            text += "- " + item + "\n";
        }
        return text;
    }

    private void stopTimer() {
        if (timer != null) {
            timer.stop();
            timer = null;
        }
    }

    private class RoundedPanel extends JPanel {
        private Color fill;

        public RoundedPanel(Color fill) {
            this.fill = fill;
            setOpaque(false);
        }

        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics;
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(fill);
            g.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);
            g.setColor(new Color(225, 232, 240));
            g.setStroke(new BasicStroke(1.4f));
            g.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);
            super.paintComponent(graphics);
        }
    }
}
