package prooject305;

import javax.swing.*;

/**
 *
 * @author dhuha
 */
public class AppThreads {


    //  =========== Idle Logout Thread ===========
    public static void startIdleThread(JFrame frame,
                                       Runnable logoutAction,
                                       long idleLimit,
                                       long warningDelay,
                                       ActivityTracker tracker) {

        Thread idleThread = new Thread(() -> {

            while (frame.isDisplayable()) {

                try { Thread.sleep(500); } catch (Exception ignored) {}

                long idle = System.currentTimeMillis() - tracker.lastActivity;

                if (!tracker.warningShown && idle >= idleLimit) {

                    tracker.warningShown = true;

                    SwingUtilities.invokeLater(() ->
                            JOptionPane.showMessageDialog(
                                    frame,
                                    "You have been inactive for too long.\nYou will be logged out soon.",
                                    "Warning",
                                    JOptionPane.WARNING_MESSAGE
                            )
                    );

                    // Wait warningDelay milliseconds before forcing logout
                    new Thread(() -> {
                        try { Thread.sleep(warningDelay); } catch (Exception ignored) {}

                        if (System.currentTimeMillis() - tracker.lastActivity >= idleLimit) {
                            SwingUtilities.invokeLater(logoutAction);
                        }

                    }).start();
                }
            }
        });

        idleThread.setDaemon(true);
        idleThread.start();
    }


    //  =========== First-Time Reminder Thread ===========

    public static void startReminderThread(JFrame frame,
                                           Runnable messageAction,
                                           long delay,
                                           BooleanTracker tracker) {

        new Thread(() -> {

            try { Thread.sleep(delay); } catch (Exception ignored) {}

            if (!tracker.value && frame.isDisplayable()) {
                SwingUtilities.invokeLater(messageAction);
            }

        }).start();
    }


    // =========== Helper Classes ===========
    public static class ActivityTracker {
        public long lastActivity = System.currentTimeMillis();
        public boolean warningShown = false;
    }

    public static class BooleanTracker {
        public boolean value = false;
    }
}