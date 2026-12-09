import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.SourceDataLine;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.geom.Arc2D;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Main {
  final String label;
        final Color bg, card, row, text, muted, placeholder, accent, accentHover,
                accentSoft, border, good, goodSoft, onAccent;

        Theme(String label, int bg, int card, int row, int text, int muted, int placeholder,
              int accent, int accentHover, int accentSoft, int border, int good, int goodSoft, int onAccent) {
            this.label = label;
            this.bg = new Color(bg);
            this.card = new Color(card);
            this.row = new Color(row);
            this.text = new Color(text);
            this.muted = new Color(muted);
            this.placeholder = new Color(placeholder);
            this.accent = new Color(accent);
            this.accentHover = new Color(accentHover);
            this.accentSoft = new Color(accentSoft);
            this.border = new Color(border);
            this.good = new Color(good);
            this.goodSoft = new Color(goodSoft);
            this.onAccent = new Color(onAccent);
        }
    }

  private static final Color[] SUBJECT_COLORS = {
            new Color(0xE11D48), new Color(0xF59E0B), new Color(0x10B981),
            new Color(0x0EA5E9), new Color(0x8B5CF6), new Color(0xEC4899)
    };

    private static final String[] QUOTES = {
            "Small steps every day add up to big results.",
            "You don't have to be perfect, just consistent.",
            "Focus on progress, not perfection.",
            "One page at a time. One problem at a time.",
            "Rest is part of studying too."
    };

    private static final String CARD_WELCOME = "WELCOME";
    private static final String CARD_PLANNER = "PLANNER";
    private static final String FREE_BLOCK = "Free focus block";
 private Theme theme = Theme.PAPER;
    private final List<StudyTask> tasks = new ArrayList<>();
    private StudyTask activeTask = null;
    private String dailyIntention = "";
    private boolean plannerShown = false;
    private int totalSeconds = 25 * 60;
    private int secondsLeft = 25 * 60;
    private boolean timerRunning = false;
    private boolean onBreak = false;
    private boolean autoBreak = true;      
    private int sessionsDone = 0;
    private int focusedMinutes = 0;
    private final Timer focusTimer;

  private final JFrame frame = new JFrame("Study Buddy");
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel mainContainer = new JPanel(cardLayout);

    private JLabel intentionLabel;
    private JPanel taskListPanel;
    private BarPanel progressBar;
    private JLabel progressLabel;
    private JLabel activeTaskLabel;
    private JLabel statsLabel;
    private RoundedButton startPauseBtn;
    private RingPanel ring;


public Main() {
        focusTimer = new Timer(1000, e -> tickTimer());
        seedSampleTasks();

        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1060, 680);
        frame.setMinimumSize(new Dimension(900, 600));
        frame.setLocationRelativeTo(null);
        frame.setContentPane(mainContainer);

        buildContent();
        showCard(CARD_WELCOME);
        frame.setVisible(true);
    }
 private void seedSampleTasks() {
        tasks.add(new StudyTask("Structured Programming", "C language", 30));
        tasks.add(new StudyTask("Object Oriented Programming", "JAVA", 40));
    }
 private void buildContent() {
        mainContainer.removeAll();
        mainContainer.setBackground(theme.bg);
        mainContainer.add(createWelcomeScreen(), CARD_WELCOME);
        mainContainer.add(createPlannerScreen(), CARD_PLANNER);
        refreshTasks();
        updateTimerLabel();
        updateStats();
        mainContainer.revalidate();
        mainContainer.repaint();
    }

    private void applyTheme(Theme newTheme) {
        theme = newTheme;
        buildContent();
        showCard(plannerShown ? CARD_PLANNER : CARD_WELCOME);
    }

    private void showCard(String name) {
        plannerShown = name.equals(CARD_PLANNER);
        cardLayout.show(mainContainer, name);
    }
 private JPanel createWelcomeScreen() {
        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.setBackground(theme.bg);
        wrapper.setBorder(new EmptyBorder(32, 32, 32, 32));

        RoundedCard hero = new RoundedCard(28, theme.card, theme.border);
        hero.setLayout(new BoxLayout(hero, BoxLayout.Y_AXIS));
        hero.setBorder(new EmptyBorder(36, 44, 36, 44));
        hero.setPreferredSize(new Dimension(600, 520));

        RoundedCard pill = new RoundedCard(999, theme.goodSoft, theme.good);
        pill.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 4));
        pill.setMaximumSize(new Dimension(200, 30));
        pill.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel pillText = label("✦  Calm Study Space", 11, Font.BOLD, theme.good);
        pill.add(pillText);

        JLabel title = label("Welcome to Study Buddy", 32, Font.BOLD, theme.text);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel description = new JLabel("<html><body style='width: 460px'>"
                + "A quiet place to map out today's subjects, run focused study timers, "
                + "and celebrate small wins without clutter.</body></html>");
        description.setFont(new Font("SansSerif", Font.PLAIN, 14));
        description.setForeground(theme.muted);
        description.setAlignmentX(Component.LEFT_ALIGNMENT);

   
        String quote = QUOTES[new Random().nextInt(QUOTES.length)];
        RoundedCard quoteBox = new RoundedCard(14, theme.accentSoft, theme.accentSoft);
        quoteBox.setLayout(new BorderLayout());
        quoteBox.setBorder(new EmptyBorder(10, 14, 10, 14));
        quoteBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        quoteBox.setAlignmentX(Component.LEFT_ALIGNMENT);
        quoteBox.add(label("“ " + quote + " ”", 13, Font.ITALIC, theme.accent), BorderLayout.CENTER);

        JLabel intentionPrompt = label("Today's gentle goal (optional)", 12, Font.BOLD, theme.text);
        intentionPrompt.setAlignmentX(Component.LEFT_ALIGNMENT);

        final String hint = "e.g., Finish OOP notes & stay present";
        JTextField intentionField = createPlaceholderInput(hint);
        intentionField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        intentionField.setAlignmentX(Component.LEFT_ALIGNMENT);

        RoundedButton enterBtn = primaryButton("Enter Study Space  →");
        enterBtn.setFont(new Font("SansSerif", Font.BOLD, 14));
        enterBtn.setBorder(new EmptyBorder(11, 22, 11, 22));
        enterBtn.setAlignmentX(Component.LEFT_ALIGNMENT);

        Runnable enterAction = () -> {
            String typed = readInput(intentionField, hint);
            if (!typed.isEmpty()) {
                dailyIntention = typed;
            }
            updateIntentionLabel();
            showCard(CARD_PLANNER);
        };
        enterBtn.addActionListener(e -> enterAction.run());
        intentionField.addActionListener(e -> enterAction.run());

         JLabel themeLabel = label("Choose a look", 12, Font.BOLD, theme.text);
        themeLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        JPanel picker = createThemePicker();
        picker.setAlignmentX(Component.LEFT_ALIGNMENT);

        hero.add(pill);
        hero.add(Box.createVerticalStrut(14));
        hero.add(title);
        hero.add(Box.createVerticalStrut(10));
        hero.add(description);
        hero.add(Box.createVerticalStrut(16));
        hero.add(quoteBox);
        hero.add(Box.createVerticalStrut(20));
        hero.add(intentionPrompt);
        hero.add(Box.createVerticalStrut(7));
        hero.add(intentionField);
        hero.add(Box.createVerticalStrut(18));
        hero.add(themeLabel);
        hero.add(Box.createVerticalStrut(6));
        hero.add(picker);
        hero.add(Box.createVerticalStrut(22));
        hero.add(enterBtn);

        wrapper.add(hero);
        return wrapper;
    }

     private JPanel createThemePicker() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        panel.setOpaque(false);
        for (Theme t : Theme.values()) {
            boolean selected = (t == theme);
            RoundedButton b = selected ? primaryButton(t.label) : secondaryButton(t.label);
            b.addActionListener(e -> applyTheme(t));
            panel.add(b);
        }
        return panel;
    }

    private JPanel createPlannerScreen() {
        JPanel root = new JPanel(new BorderLayout(20, 20));
        root.setBackground(theme.bg);
        root.setBorder(new EmptyBorder(24, 28, 24, 28));

        root.add(createHeader(), BorderLayout.NORTH);

        JPanel columns = new JPanel(new GridLayout(1, 2, 20, 0));
        columns.setOpaque(false);
        columns.add(createTasksCard());
        columns.add(createTimerCard());
        root.add(columns, BorderLayout.CENTER);
        return root;
    }

     private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout(12, 6));
        header.setOpaque(false);

        JLabel title = label("Study Buddy", 26, Font.BOLD, theme.text);

        intentionLabel = label("", 13, Font.PLAIN, theme.muted);
        updateIntentionLabel();

        JPanel titleGroup = new JPanel();
        titleGroup.setLayout(new BoxLayout(titleGroup, BoxLayout.Y_AXIS));
        titleGroup.setOpaque(false);
        titleGroup.add(title);
        titleGroup.add(Box.createVerticalStrut(2));
        titleGroup.add(intentionLabel);

        RoundedButton welcomeBackBtn = secondaryButton("← Welcome");
        welcomeBackBtn.addActionListener(e -> showCard(CARD_WELCOME));

        progressLabel = label("0 of 0 completed", 12, Font.BOLD, theme.text);
        progressLabel.setAlignmentX(Component.RIGHT_ALIGNMENT);
        progressBar = new BarPanel();
        progressBar.setAlignmentX(Component.RIGHT_ALIGNMENT);

        JPanel progressBox = new JPanel();
        progressBox.setLayout(new BoxLayout(progressBox, BoxLayout.Y_AXIS));
        progressBox.setOpaque(false);
        progressBox.add(progressLabel);
        progressBox.add(Box.createVerticalStrut(6));
        progressBox.add(progressBar);

        JPanel rightGroup = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        rightGroup.setOpaque(false);
        rightGroup.add(createThemePicker());
        rightGroup.add(welcomeBackBtn);
        rightGroup.add(progressBox);

        header.add(titleGroup, BorderLayout.WEST);
        header.add(rightGroup, BorderLayout.EAST);
        return header;
    }
 private JPanel createTasksCard() {
        RoundedCard card = new RoundedCard(22, theme.card, theme.border);
        card.setLayout(new BorderLayout(0, 14));
        card.setBorder(new EmptyBorder(22, 22, 22, 22));

        JLabel heading = label("Today's Study Plan", 18, Font.BOLD, theme.text);
        JLabel guide = label("Add Subject, Topic, and Mins — click Focus to start its timer.",
                12, Font.PLAIN, theme.muted);

        JTextField subjectField = createPlaceholderInput("Subject");
        JTextField topicField = createPlaceholderInput("Topic to study");
        JTextField minutesField = createPlaceholderInput("Mins");
        subjectField.setPreferredSize(new Dimension(105, 36));
        topicField.setPreferredSize(new Dimension(140, 36));
        minutesField.setPreferredSize(new Dimension(56, 36));

        RoundedButton addBtn = primaryButton("+ Add");

        JPanel inputRow = new JPanel(new BorderLayout(8, 0));
        inputRow.setOpaque(false);
        inputRow.add(subjectField, BorderLayout.WEST);
        inputRow.add(topicField, BorderLayout.CENTER);
        JPanel rightControls = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        rightControls.setOpaque(false);
        rightControls.add(minutesField);
        rightControls.add(addBtn);
        inputRow.add(rightControls, BorderLayout.EAST);

        Runnable addAction = () -> {
            String subject = readInput(subjectField, "Subject");
            String topic = readInput(topicField, "Topic to study");
            String rawMins = readInput(minutesField, "Mins");

            if (subject.isEmpty() || topic.isEmpty()) {
                JOptionPane.showMessageDialog(card, "Please enter both a Subject and a Topic.");
                return;
            }
            int mins = 25;
            if (!rawMins.isEmpty()) {
                try {
                    mins = Math.max(1, Integer.parseInt(rawMins));
                } catch (NumberFormatException ignored) {
                    mins = 25;
                }
            }
            tasks.add(new StudyTask(subject, topic, mins));
            resetPlaceholder(topicField, "Topic to study");
            resetPlaceholder(minutesField, "Mins");
            refreshTasks();
        };
        addBtn.addActionListener(e -> addAction.run());
        topicField.addActionListener(e -> addAction.run());
        minutesField.addActionListener(e -> addAction.run());

        taskListPanel = new JPanel();
        taskListPanel.setLayout(new BoxLayout(taskListPanel, BoxLayout.Y_AXIS));
        taskListPanel.setBackground(theme.card);

        JScrollPane scrollPane = new JScrollPane(taskListPanel);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(theme.card);
        scrollPane.getVerticalScrollBar().setUnitIncrement(14);

        JPanel northSection = new JPanel();
        northSection.setLayout(new BoxLayout(northSection, BoxLayout.Y_AXIS));
        northSection.setOpaque(false);
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);
        guide.setAlignmentX(Component.LEFT_ALIGNMENT);
        inputRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        northSection.add(heading);
        northSection.add(Box.createVerticalStrut(3));
        northSection.add(guide);
        northSection.add(Box.createVerticalStrut(12));
        northSection.add(inputRow);

        RoundedButton clearBtn = secondaryButton("Clear completed");
        clearBtn.addActionListener(e -> {
            tasks.removeIf(StudyTask::isCompleted);
            refreshTasks();
        });
        JPanel south = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        south.setOpaque(false);
        south.add(clearBtn);

        card.add(northSection, BorderLayout.NORTH);
        card.add(scrollPane, BorderLayout.CENTER);
        card.add(south, BorderLayout.SOUTH);
        return card;
    }
private JPanel createTimerCard() {
        RoundedCard card = new RoundedCard(22, theme.card, theme.border);
        card.setLayout(new BorderLayout(0, 10));
        card.setBorder(new EmptyBorder(24, 24, 24, 24));

        JLabel heading = label("Focus Session", 18, Font.BOLD, theme.text);
        JLabel hint = label("Click Focus on a task or pick a preset block", 13, Font.PLAIN, theme.muted);
        JPanel top = new JPanel();
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.setOpaque(false);
        top.add(heading);
        top.add(Box.createVerticalStrut(2));
        top.add(hint);
  
  
