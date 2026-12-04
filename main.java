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


  
