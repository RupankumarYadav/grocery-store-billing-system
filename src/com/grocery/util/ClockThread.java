package com.grocery.util;

import javax.swing.JLabel;
import javax.swing.SwingUtilities;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** Background thread (Multithreading) that shows a live date-time clock on the dashboard. */
public class ClockThread extends Thread {
    private static final DateTimeFormatter FMT =
            DateTimeFormatter.ofPattern("dd MMM yyyy   hh:mm:ss a");
    private final JLabel label;

    public ClockThread(JLabel label) {
        this.label = label;
        setDaemon(true);                 // stops automatically when the app closes
    }

    @Override
    public void run() {
        while (!isInterrupted()) {
            String now = LocalDateTime.now().format(FMT);
            SwingUtilities.invokeLater(() -> label.setText(now));   // update UI safely
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                break;
            }
        }
    }
}
