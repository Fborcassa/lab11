package it.unibo.oop.reactivegui02;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import it.unibo.oop.JFrameUtil;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

import java.io.Serial;
import java.lang.reflect.InvocationTargetException;
import java.security.Provider;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * Second example of reactive GUI.
 */

    /*
     * Realizzare una classe ConcurrentGUI con costruttore privo di argomenti,
     * tale che quando istanziata crei un JFrame con l'aspetto mostrato nella
     * figura allegata (e contatore inizialmente posto a zero).
     *
     * Il contatore venga aggiornato incrementandolo ogni 100 millisecondi
     * circa, e il suo nuovo valore venga mostrato ogni volta (l'interfaccia sia
     * quindi reattiva).
     *
     * Alla pressione del pulsante "down", il conteggio venga da lì in poi
     * aggiornato decrementandolo; alla pressione del pulsante "up", il
     * conteggio venga da lì in poi aggiornato incrementandolo; e così via, in
     * modo alternato.
     *
     * Alla pressione del pulsante "stop", il conteggio si blocchi, e i tre
     * pulsanti vengano disabilitati. Per far partire l'applicazioni si tolga il
     * commento nel main della classe Test.
     *
     * Suggerimenti: - si mantenga la struttura dell'esercizio precedente - per
     * pilotare la direzione su/giù si aggiunga un flag booleano all'agente --
     * deve essere volatile? - la disabilitazione dei pulsanti sia realizzata
     * col metodo setEnabled
     */

public final class ConcurrentGUI extends JFrame {

    private final JLabel display = new JLabel();
    private static final Logger LOGGER = LoggerFactory.getLogger(ConcurrentGUI.class);

    public ConcurrentGUI() {
        super();
        JFrameUtil.dimensionJFrame(this);
        JPanel canvas = new JPanel(); //no layout needed
        this.getContentPane().add(canvas);
        JButton up = new JButton("up");
        JButton down = new JButton("down");
        JButton stop = new JButton("stop");



        //building whole frame
        canvas.add(display);
        canvas.add(up);
        canvas.add(down);
        canvas.add(stop);

        this.setVisible(true);

        //first we create the agent, then we add the action listeners (they operate on the agent)

        final Agent agent = new Agent();
        down.addActionListener((e) -> agent.op = Agent.Operation.DOWN);
        up.addActionListener((e) -> agent.op = Agent.Operation.UP);
        new Thread(agent).start();
        stop.addActionListener(e -> {
            agent.stopCounting();
            //disable all buttons too
            up.setEnabled(false);
            down.setEnabled(false);
            stop.setEnabled(false);
        });

    }

    private final class Agent implements Runnable{
        //not sure if using enum here is okay
        private enum Operation {

            UP(e -> e + 1),
            DOWN(e -> e - 1);


            Operation(Function<Integer, Integer> run) {
                this.run = run;
            }

            private final Function<Integer, Integer> run;

            //translate method?
            int translate(int i){
                return run.apply(i);
            }
        }

        private volatile boolean stop;
        private int counter;
        /**
         * op is the current operation selected. can be up or down. Hardcoded default value is UP.
         * it must be set volatile because the Agent thread must see when the EDT (the ConcurrentGUI's thread)
         * edits it's value
         */
        private volatile Operation op = Operation.UP;

        @Override
        public void run() {
            while (!this.stop) {
                try {
                    // The EDT doesn't access `counter` anymore, it doesn't need to be volatile
                    final var nextText = Integer.toString(this.counter);
                    SwingUtilities.invokeAndWait(() -> ConcurrentGUI.this.display.setText(nextText));
                    this.counter = op.translate(this.counter); //with this, we increment or decrement counter based on what op is set currently
                    Thread.sleep(100);
                } catch (InvocationTargetException | InterruptedException ex) {
                    LOGGER.error(ex.getMessage(), ex);
                }
            }
        }

        void stopCounting() {
            this.stop = true;
        }

    }

    @Serial
    private static final long serialVersionUID = 1L;
}
