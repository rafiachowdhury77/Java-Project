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
