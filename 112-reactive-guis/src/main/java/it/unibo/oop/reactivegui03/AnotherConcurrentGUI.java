package it.unibo.oop.reactivegui03;

import java.io.Serial;
import java.lang.reflect.InvocationTargetException;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import it.unibo.oop.JFrameUtil;

/**
 * Third experiment with reactive gui.
 */
public final class AnotherConcurrentGUI extends JFrame {

    @Serial
    private static final long serialVersionUID = 1L;
    private static final Logger LOGGER = LoggerFactory.getLogger(AnotherConcurrentGUI.class);
    private final JLabel display = new JLabel();
    private final JButton up = new JButton("up");
    private final JButton down = new JButton("down");
    private final JButton stop = new JButton("stop");

    /**
     * Builds a new ACGUI.
     */
    AnotherConcurrentGUI() {
        super();
        JFrameUtil.dimensionJFrame(this);
        final JPanel panel = new JPanel();
        display.setText("0");
        panel.add(display);
        panel.add(up);
        panel.add(down);
        panel.add(stop);
        this.getContentPane().add(panel);
        this.setVisible(true);
        // Create the counter agent and start it
        final Agent agent = new Agent();
        new Thread(agent).start();
        final StopAgent stopAgent = new StopAgent(agent);
        new Thread(stopAgent).start();
        /*
         * Register a listener that stops it
         */
        up.addActionListener(e -> agent.increment());
        down.addActionListener(e -> agent.decrement());
        stop.addActionListener(e -> {
            agent.stopCounting();
            up.setEnabled(false);
            down.setEnabled(false);
            stop.setEnabled(false);
        });
    }

    /*
     * The counter agent is implemented as a nested class. This makes it
     * invisible outside and encapsulated.
     */
    private final class Agent implements Runnable {
        private volatile boolean stop;
        private volatile boolean increment = true;
        private int counter;

        @Override
        public void run() {
            while (!this.stop) {
                try {
                    final var nextText = Integer.toString(this.counter);
                    SwingUtilities.invokeAndWait(() -> AnotherConcurrentGUI.this.display.setText(nextText));
                    if (this.increment) {
                        this.counter++;
                    } else {
                        this.counter--;
                    }
                    Thread.sleep(100);
                } catch (InvocationTargetException | InterruptedException ex) {
                    LOGGER.error(ex.getMessage(), ex);
                }
            }

            SwingUtilities.invokeLater(() -> {
                AnotherConcurrentGUI.this.stop.setEnabled(false);
                AnotherConcurrentGUI.this.up.setEnabled(false);
                AnotherConcurrentGUI.this.down.setEnabled(false);
            });
        }

        /**
         * External command to increment the counter.
         */
        void increment() {
            this.increment = true;
        }

        /**
         * External command to decrement the counter.
         */
        void decrement() {
            this.increment = false;
        }

        /**
         * External command to stop counting.
         */
        void stopCounting() {
            this.stop = true;
        }
    }

    /*
     * The stop agent is implemented as a nested class. This makes it
     * invisible outside and encapsulated.
     */
    private final class StopAgent implements Runnable {
        private static final int MILLISECONDS = 10 * 1000;
        private final Agent agent;

        StopAgent(final Agent agent) {
            this.agent = agent;
        }

        @Override
        public void run() {
            while (true) {
                try {
                    Thread.sleep(MILLISECONDS);
                    this.agent.stopCounting();
                } catch (final InterruptedException ex) {
                    LOGGER.error(ex.getMessage(), ex);
                    Thread.currentThread().interrupt();
                }
            }
        }
    }
}
