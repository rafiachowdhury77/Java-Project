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

    enum Theme {

        PAPER   ("Paper",    0xF7F4EC, 0xFFFEFA, 0xFAF8F3, 0x1E293B, 0x64748B, 0x94A3B8,   0x4F46E5, 0x4338CA, 0xEEF2FF,   0xE6E1D6, 0x047857, 0xECFDF5, 0xFFFFFF),
        MIDNIGHT("Midnight", 0x0F172A, 0x1E293B, 0x273449, 0xF1F5F9, 0x94A3B8, 0x64748B,   0x818CF8, 0xA5B4FC, 0x2E3A66,   0x334155, 0x6EE7B7, 0x064E3B, 0x0F172A),
        FOREST  ("Forest",   0xEAF1E6, 0xF8FBF5, 0xF0F6EC, 0x1F3A2B, 0x5E7A68, 0x93A89B,   0x2F7D55, 0x256445, 0xDDEFE2,   0xCFE0D3, 0x2F7D55, 0xDDEFE2, 0xFFFFFF);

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
        tasks.add(new StudyTask("Data Structure", "C++", 30));
        tasks.add(new StudyTask("OOP", "Java Script", 40));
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

        activeTaskLabel = label(onBreak ? "Break time" : (activeTask != null ? taskTitle(activeTask) : FREE_BLOCK),
                14, Font.BOLD, theme.text);
        activeTaskLabel.setHorizontalAlignment(SwingConstants.CENTER);
        ring = new RingPanel();

        JPanel middle = new JPanel(new BorderLayout());
        middle.setOpaque(false);
        middle.add(activeTaskLabel, BorderLayout.NORTH);
        middle.add(ring, BorderLayout.CENTER);


        statsLabel = label("", 12, Font.PLAIN, theme.muted);
        statsLabel.setHorizontalAlignment(SwingConstants.CENTER);

        startPauseBtn = primaryButton(timerRunning ? "Pause" : startLabel());
        startPauseBtn.setFont(new Font("SansSerif", Font.BOLD, 14));
        startPauseBtn.setBorder(new EmptyBorder(10, 26, 10, 26));
        RoundedButton resetBtn = secondaryButton("Reset");
        RoundedButton set25Btn = secondaryButton("25m focus");
        RoundedButton set50Btn = secondaryButton("50m focus");
        RoundedButton breakBtn = secondaryButton("5m break");

        startPauseBtn.addActionListener(e -> toggleTimer());
        resetBtn.addActionListener(e -> resetTimer());
        set25Btn.addActionListener(e -> setTimer(25, "25m focus block", false));
        set50Btn.addActionListener(e -> setTimer(50, "50m focus block", false));
        breakBtn.addActionListener(e -> setTimer(5, "Break time — stretch & breathe", true));

        JCheckBox autoBreakBox = new JCheckBox("Auto 5-min break after focus (Pomodoro)", autoBreak);
        autoBreakBox.setOpaque(false);
        autoBreakBox.setForeground(theme.muted);
        autoBreakBox.setFont(new Font("SansSerif", Font.PLAIN, 12));
        autoBreakBox.setFocusPainted(false);
        autoBreakBox.addActionListener(e -> autoBreak = autoBreakBox.isSelected());

        JPanel row1 = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        row1.setOpaque(false);
        row1.add(startPauseBtn);
        row1.add(resetBtn);

        JPanel row2 = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        row2.setOpaque(false);
        row2.add(set25Btn);
        row2.add(set50Btn);
        row2.add(breakBtn);

        JPanel row3 = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        row3.setOpaque(false);
        row3.add(autoBreakBox);

        JPanel bottom = new JPanel();
        bottom.setLayout(new BoxLayout(bottom, BoxLayout.Y_AXIS));
        bottom.setOpaque(false);
        statsLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        bottom.add(statsLabel);
        bottom.add(Box.createVerticalStrut(10));
        bottom.add(row1);
        bottom.add(Box.createVerticalStrut(8));
        bottom.add(row2);
        bottom.add(Box.createVerticalStrut(4));
        bottom.add(row3);

        card.add(top, BorderLayout.NORTH);
        card.add(middle, BorderLayout.CENTER);
        card.add(bottom, BorderLayout.SOUTH);
        return card;
    }


    private String startLabel() {
        return onBreak ? "Start Break" : "Start Focus";
    }

    private String taskTitle(StudyTask t) {
        return t.getSubject() + " — " + t.getTopic();
    }

    private void selectTaskForFocus(StudyTask task) {
        focusTimer.stop();
        onBreak = false;
        activeTask = task;
        totalSeconds = task.getPlannedMinutes() * 60;
        secondsLeft = totalSeconds;
        activeTaskLabel.setText(taskTitle(task));
        updateTimerLabel();

        focusTimer.start();
        timerRunning = true;
        startPauseBtn.setText("Pause");
        refreshTasks();
    }

    private void setTimer(int minutes, String labelText, boolean isBreak) {
        focusTimer.stop();
        timerRunning = false;
        onBreak = isBreak;
        activeTask = null;
        totalSeconds = minutes * 60;
        secondsLeft = totalSeconds;
        activeTaskLabel.setText(labelText);
        startPauseBtn.setText(startLabel());
        updateTimerLabel();
        refreshTasks();
    }

    private void toggleTimer() {
        if (timerRunning) {
            focusTimer.stop();
            timerRunning = false;
            startPauseBtn.setText("Resume");
        } else {
            focusTimer.start();
            timerRunning = true;
            startPauseBtn.setText("Pause");
        }
    }

    private void resetTimer() {
        focusTimer.stop();
        timerRunning = false;
        secondsLeft = totalSeconds;
        startPauseBtn.setText(startLabel());
        updateTimerLabel();
    }

    private void tickTimer() {
        if (secondsLeft > 0) {
            secondsLeft--;
            updateTimerLabel();
            return;
        }

        focusTimer.stop();
        timerRunning = false;
        playCompletionChime();

        if (onBreak) {
            JOptionPane.showMessageDialog(frame, "Break over! Ready for another block?");
            setTimer(25, FREE_BLOCK, false);
            return;
        }

        sessionsDone++;
        focusedMinutes += totalSeconds / 60;

        String message = "Focus block complete! Nice work.";
        if (activeTask != null) {
            activeTask.setCompleted(true);
            message = "Finished " + activeTask.getSubject() + " (" + activeTask.getTopic() + ")! Task marked complete.";
        }
        updateStats();
        refreshTasks();
        JOptionPane.showMessageDialog(frame, message);

        if (autoBreak) {
            setTimer(5, "Break time — stretch & breathe", true);
            focusTimer.start();
            timerRunning = true;
            startPauseBtn.setText("Pause");
        } else {
            setTimer(25, FREE_BLOCK, false);
        }
    }


private void playCompletionChime() {
        new Thread(() -> {
            try {
                float sampleRate = 44100f;
                AudioFormat format = new AudioFormat(sampleRate, 8, 1, true, false);
                SourceDataLine line = AudioSystem.getSourceDataLine(format);
                line.open(format);
                line.start();

                double[] notes = {523.25, 659.25, 783.99};
                int noteDurationMs = 220;
                for (double freq : notes) {
                    int samples = (int) ((noteDurationMs / 1000.0) * sampleRate);
                    byte[] buffer = new byte[samples];
                    for (int i = 0; i < samples; i++) {
                        double angle = 2.0 * Math.PI * i * freq / sampleRate;
                        double envelope = 1.0 - ((double) i / samples);
                        buffer[i] = (byte) (Math.sin(angle) * 70.0 * envelope);
                    }
                    line.write(buffer, 0, buffer.length);
                }
                line.drain();
                line.stop();
                line.close();
            } catch (Exception ex) {
                Toolkit.getDefaultToolkit().beep();
            }
        }).start();
    }

    private void updateTimerLabel() {
        if (ring != null) {
            ring.repaint();
        }
    }

    private void updateStats() {
        if (statsLabel != null) {
            statsLabel.setText("Sessions done: " + sessionsDone + "   ·   Focused: " + focusedMinutes + " min");
        }
    }

    private void updateIntentionLabel() {
        if (intentionLabel != null) {
            intentionLabel.setText(dailyIntention.isEmpty()
                    ? "One focused block at a time."
                    : "Goal: " + dailyIntention);
        }
    }



    private void refreshTasks() {
        if (taskListPanel == null) return;
        taskListPanel.removeAll();
        int completedCount = 0;

        if (tasks.isEmpty()) {
            JLabel empty = label("Nothing planned yet — add your first topic above ✨", 13, Font.ITALIC, theme.muted);
            empty.setBorder(new EmptyBorder(24, 4, 0, 0));
            empty.setAlignmentX(Component.LEFT_ALIGNMENT);
            taskListPanel.add(empty);
        }

        for (StudyTask task : tasks) {
            if (task.isCompleted()) completedCount++;
            JPanel row = createTaskRow(task);
            row.setAlignmentX(Component.LEFT_ALIGNMENT);
            taskListPanel.add(row);
            taskListPanel.add(Box.createVerticalStrut(10));
        }
        taskListPanel.add(Box.createVerticalGlue());

        int total = tasks.size();
        progressLabel.setText(completedCount + " of " + total + " completed");
        progressBar.setPercent(total == 0 ? 0 : (completedCount * 100) / total);

        taskListPanel.revalidate();
        taskListPanel.repaint();
    }

    private JPanel createTaskRow(StudyTask task) {
        boolean isSelected = (task == activeTask);
        Color rowBg = isSelected ? theme.accentSoft : theme.row;
        Color rowBorder = isSelected ? theme.accent : theme.border;

        RoundedCard row = new RoundedCard(16, rowBg, rowBorder);
        row.setLayout(new BorderLayout(10, 0));
        row.setBorder(new EmptyBorder(10, 12, 10, 12));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));

        JCheckBox checkBox = new JCheckBox();
        checkBox.setSelected(task.isCompleted());
        checkBox.setOpaque(false);
        checkBox.addActionListener(e -> {
            task.setCompleted(checkBox.isSelected());
            refreshTasks();
        });

        Color subjectColor = SUBJECT_COLORS[Math.abs(task.getSubject().toLowerCase().hashCode()) % SUBJECT_COLORS.length];
        JLabel subjectBadge = label("●  " + task.getSubject().toUpperCase(), 10, Font.BOLD, subjectColor);

        String topicText = esc(task.getTopic()) + "  ·  " + task.getPlannedMinutes() + " min";
        JLabel topicLabel = new JLabel(task.isCompleted()
                ? "<html><s>" + topicText + "</s></html>"
                : "<html>" + topicText + "</html>");
        topicLabel.setFont(new Font("SansSerif", Font.PLAIN, 13));
        topicLabel.setForeground(task.isCompleted() ? theme.muted : theme.text);

        JPanel textCol = new JPanel();
        textCol.setLayout(new BoxLayout(textCol, BoxLayout.Y_AXIS));
        textCol.setOpaque(false);
        subjectBadge.setAlignmentX(Component.LEFT_ALIGNMENT);
        topicLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        textCol.add(subjectBadge);
        textCol.add(Box.createVerticalStrut(2));
        textCol.add(topicLabel);

        RoundedButton focusBtn = isSelected ? primaryButton("Active") : secondaryButton("Focus");
        focusBtn.addActionListener(e -> selectTaskForFocus(task));

        JButton deleteBtn = new JButton("✕");
        deleteBtn.setFont(new Font("SansSerif", Font.PLAIN, 12));
        deleteBtn.setForeground(theme.muted);
        deleteBtn.setContentAreaFilled(false);
        deleteBtn.setBorderPainted(false);
        deleteBtn.setFocusPainted(false);
        deleteBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        deleteBtn.addActionListener(e -> {
            if (activeTask == task) {
                activeTask = null;
                activeTaskLabel.setText(FREE_BLOCK);
            }
            tasks.remove(task);
            refreshTasks();
        });

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
        actions.setOpaque(false);
        actions.add(focusBtn);
        actions.add(deleteBtn);

        row.add(checkBox, BorderLayout.WEST);
        row.add(textCol, BorderLayout.CENTER);
        row.add(actions, BorderLayout.EAST);
        return row;
    }


    private JLabel label(String text, int size, int style, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("SansSerif", style, size));
        l.setForeground(color);
        return l;
    }


    private String esc(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    private JTextField createPlaceholderInput(String placeholder) {
        JTextField field = new JTextField(placeholder);
        field.setFont(new Font("SansSerif", Font.PLAIN, 13));
        field.setForeground(theme.placeholder);
        field.setBackground(theme.row);
        field.setCaretColor(theme.text);
        field.setToolTipText(placeholder);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(theme.border, 1, true),
                new EmptyBorder(6, 10, 6, 10)));
        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (field.getText().equals(placeholder) && field.getForeground().equals(theme.placeholder)) {
                    field.setText("");
                    field.setForeground(theme.text);
                }
            }

            @Override
            public void focusLost(FocusEvent e) {
                if (field.getText().trim().isEmpty()) {
                    resetPlaceholder(field, placeholder);
                }
            }
        });
        return field;
    }

    private void resetPlaceholder(JTextField field, String placeholder) {
        field.setText(placeholder);
        field.setForeground(theme.placeholder);
    }

    private String readInput(JTextField field, String placeholder) {
        String text = field.getText().trim();
        if (text.equals(placeholder) && field.getForeground().equals(theme.placeholder)) {
            return "";
        }
        return text;
    }

    private RoundedButton primaryButton(String text) {
        RoundedButton b = new RoundedButton(text, theme.accent, theme.accentHover, theme.onAccent, null);
        b.setFont(new Font("SansSerif", Font.BOLD, 13));
        b.setBorder(new EmptyBorder(8, 16, 8, 16));
        return b;
    }

    private RoundedButton secondaryButton(String text) {
        RoundedButton b = new RoundedButton(text, theme.row, theme.accentSoft, theme.text, theme.border);
        b.setFont(new Font("SansSerif", Font.PLAIN, 12));
        b.setBorder(new EmptyBorder(7, 12, 7, 12));
        return b;
    }


    private static class RoundedButton extends JButton {
        private final Color fill, hover, outline;

        RoundedButton(String text, Color fill, Color hover, Color textColor, Color outline) {
            super(text);
            this.fill = fill;
            this.hover = hover;
            this.outline = outline;
            setForeground(textColor);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getModel().isRollover() ? hover : fill);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
            if (outline != null) {
                g2.setColor(outline);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
            }
            g2.dispose();
            super.paintComponent(g);   // draws the text on top
        }
    }

    private static class RoundedCard extends JPanel {
        private final int radius;
        private final Color fillColor;
        private final Color borderColor;

        RoundedCard(int radius, Color fillColor, Color borderColor) {
            this.radius = radius;
            this.fillColor = fillColor;
            this.borderColor = borderColor;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Shape shape = new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 1f, getHeight() - 1f, radius, radius);
            g2.setColor(fillColor);
            g2.fill(shape);
            g2.setColor(borderColor);
            g2.draw(shape);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private class BarPanel extends JPanel {
        private int percent = 0;

        BarPanel() {
            setOpaque(false);
            setPreferredSize(new Dimension(180, 10));
            setMaximumSize(new Dimension(180, 10));
        }

        void setPercent(int p) {
            percent = p;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();
            g2.setColor(theme.border);
            g2.fillRoundRect(0, 0, w, h, h, h);
            if (percent > 0) {
                g2.setColor(theme.good);
                g2.fillRoundRect(0, 0, Math.max(h, w * percent / 100), h, h, h);
            }
            g2.dispose();
        }
    }

    private class RingPanel extends JPanel {
        RingPanel() {
            setOpaque(false);
            setPreferredSize(new Dimension(260, 260));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int size = Math.min(getWidth(), getHeight()) - 40;
            int x = (getWidth() - size) / 2;
            int y = (getHeight() - size) / 2;

            g2.setStroke(new BasicStroke(14f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));


            g2.setColor(theme.border);
            g2.drawOval(x, y, size, size);


            double fraction = totalSeconds == 0 ? 0 : (double) secondsLeft / totalSeconds;
            g2.setColor(onBreak ? theme.good : theme.accent);
            g2.draw(new Arc2D.Double(x, y, size, size, 90, -360 * fraction, Arc2D.OPEN));


            String time = String.format("%02d:%02d", secondsLeft / 60, secondsLeft % 60);
            g2.setFont(new Font("Monospaced", Font.BOLD, 46));
            FontMetrics fm = g2.getFontMetrics();
            g2.setColor(onBreak ? theme.good : theme.accent);
            g2.drawString(time, (getWidth() - fm.stringWidth(time)) / 2, getHeight() / 2 + fm.getAscent() / 3);


            String caption = onBreak ? "BREAK" : (timerRunning ? "FOCUSING" : "READY");
            g2.setFont(new Font("SansSerif", Font.BOLD, 12));
            fm = g2.getFontMetrics();
            g2.setColor(theme.muted);
            g2.drawString(caption, (getWidth() - fm.stringWidth(caption)) / 2, getHeight() / 2 + 40);

            g2.dispose();
        }
    }


    private static class StudyTask {
        private final String subject;
        private final String topic;
        private final int plannedMinutes;
        private boolean completed;

        StudyTask(String subject, String topic, int plannedMinutes) {
            this.subject = subject;
            this.topic = topic;
            this.plannedMinutes = plannedMinutes;
        }

        String getSubject() { return subject; }
        String getTopic() { return topic; }
        int getPlannedMinutes() { return plannedMinutes; }
        boolean isCompleted() { return completed; }
        void setCompleted(boolean completed) { this.completed = completed; }
    }

    public static void main(String[] args) {
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");
        SwingUtilities.invokeLater(Main::new);
    }
}
