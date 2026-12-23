package ui;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.util.ArrayList;
import javax.imageio.ImageIO;
import javax.swing.JPanel;
import model.Settings;
import simulation.*;

public class Graph extends JPanel {
    private static final long serialVersionUID = 1L;
    private final Color blue = new Color(27, 83, 164);
    private final Color green = new Color(0, 125, 115);
    private final Color orange = new Color(198, 91, 36);
    private final Color purple = new Color(129, 70, 165);
    private Settings s;
    private ArrayList<Sample> points;
    private boolean effect;
    private int patient;
    private int width;
    private int height;
    private double min;
    private double max;
    private final int left = 77;
    private final int top = 47;

    public Graph(boolean effect) {
        this.effect = effect;
        setBackground(Color.WHITE);
    }

    public void showData(Study study, int index) {
        s = study.settings;
        points = study.results.get(index).samples;
        patient = index + 1;
        min = 0;

        if (effect) {
            max = 0;
        } else {
            max = s.high;
        }

        for (Sample a : points) {
            min = Math.min(min, value(a));
            max = Math.max(max, value(a));

            if (!effect && s.delayed) {
                max = Math.max(max, a.site);
            }
        }

        if (max == min) {
            max = min + 1;
        }

        double margin = (max - min) * 0.08;
        max += margin;

        if (min < 0) {
            min -= margin;
        }

        repaint();
    }

    private double value(Sample a) {
        if (effect) {
            return a.effect;
        } else {
            return a.concentration;
        }
    }

    private int x(double t) {
        return left + (int)Math.round(t / s.endTime() * width);
    }

    private int y(double v) {
        return top + (int)Math.round((max - v) / (max - min) * height);
    }

    private String label(double v) {
        if (v == 0) {
            return "0";
        }

        if (Math.abs(v) < 0.01 || Math.abs(v) >= 10000) {
            return String.format("%.1e", v);
        }

        if (Math.abs(v) < 1) {
            return String.format("%.3f", v);
        }

        return String.format("%.2f", v);
    }

    private void axes(Graphics g) {
        int bottom = top + height;
        g.setFont(new Font("SansSerif", Font.PLAIN, 12));

        for (int i = 0; i <= 4; i++) {
            double v = min + i * (max - min) / 4;
            double t = s.endTime() * (i / 4.0);
            g.setColor(new Color(214, 224, 232));
            g.drawLine(left, y(v), left + width, y(v));
            g.setColor(Color.DARK_GRAY);
            g.drawString(label(v), left - 8 - g.getFontMetrics().stringWidth(label(v)), y(v) + 4);
            g.drawString(label(t), x(t) - g.getFontMetrics().stringWidth(label(t))/2, bottom + 17);
        }

        g.drawLine(left, top, left, bottom);
        g.drawLine(left, bottom, left + width, bottom);
        g.drawString("Time (h)", left + width/2 - 22, bottom + 35);

        if (width > 490) {
            g.drawString("Patient " + patient, left + width - 65, 25);
        }
    }

    private void window(Graphics g) {
        g.setColor(new Color(216, 244, 231));
        g.fillRect(left, y(s.high), width, y(s.low) - y(s.high));
        g.setColor(green);
        g.drawString("Window " + label(s.low) + " - " + label(s.high), left + 120, 25);
        g.drawLine(left, y(s.low), left + width, y(s.low));
        g.drawLine(left, y(s.high), left + width, y(s.high));
        g.setColor(orange);
        g.drawString("Dose", left + 310, 25);

        for (int i = 0; i < s.doses; i++) {
            int pos = x(i * s.interval);
            g.drawLine(pos, top, pos, top + height);
            g.fillOval(pos - 3, top - 3, 7, 7);
        }
    }

    private void curve(Graphics g, boolean site) {
        Color main;

        if (effect) {
            main = green;
        } else {
            main = blue;
        }

        if (site) {
            g.setColor(purple);
        } else {
            g.setColor(main);
        }

        String title;

        if (effect) {
            title = s.effect + " effect (units)";
        } else {
            title = "Plasma (mg/L)";
        }

        if (site) {
            g.drawString("Site", left + 365, 25);
        } else {
            g.drawString(title, left, 25);
        }

        Sample prev = points.get(0);

        for (Sample a : points) {
            double from;

            if (site) {
                from = prev.site;
            } else {
                from = value(prev);
            }

            double to;

            if (site) {
                to = a.site;
            } else {
                to = value(a);
            }

            g.drawLine(x(prev.time), y(from), x(a.time), y(to));
            prev = a;
        }
    }

    private void draw(Graphics g, int w, int h) {
        width = w - left - 44;
        height = h - top - 45;

        if (points == null || width < 10 || height < 10) {
            return;
        }

        g.setFont(new Font("SansSerif", Font.BOLD, 13));

        if (!effect) {
            window(g);
        }

        axes(g);
        g.setFont(new Font("SansSerif", Font.BOLD, 13));

        if (!effect && s.delayed) {
            curve(g, true);
        }

        curve(g, false);
    }

    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        draw(g, getWidth(), getHeight());
    }

    public void save(File file) throws IOException {
        BufferedImage image = new BufferedImage(1200, 520, BufferedImage.TYPE_INT_RGB);
        Graphics g = image.getGraphics();
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, 1200, 520);
        draw(g, 1200, 520);
        g.dispose();
        ImageIO.write(image, "png", file);
    }
}
