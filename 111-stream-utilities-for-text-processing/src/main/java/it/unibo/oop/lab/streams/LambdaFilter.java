package it.unibo.oop.lab.streams;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.LayoutManager;
import java.awt.Toolkit;
import java.io.Serial;
import java.util.Arrays;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JTextArea;

/**
 * Modify this small program adding new filters.
 * Realize this exercise using as much as possible the Stream library.
 * <br>
 * 1) Convert to lowercase
 * <br>
 * 2) Count the number of chars
 * <br>
 * 3) Count the number of lines
 * <br>
 * 4) List all the words in alphabetical order
 * <br>
 * 5) Write the count for each word, e.g. "word word pippo" should output "pippo -> 1 word -> 2"
 *
 */
public final class LambdaFilter extends JFrame {

    @Serial
    private static final long serialVersionUID = 1760990730218643730L;

    private enum Command {
        /**
         * Commands.
         */
        IDENTITY("No modifications", Function.identity()),
        TO_LOWER("Convert String to Lowercase", String::toLowerCase), //s -> s.toLowerCase()
        COUNT_CHARS("Count the number of characters", s -> Integer.toString(s.length())),
        COUNT_LINES("Count the number of lines", s -> Long.toString(s.lines().count())),
        ORDERED_LIST("Order all words in alphabetical order and list them", s -> 
            Arrays.stream(s.split(" "))
                .sorted()
                .collect(Collectors.joining(" ")) ), //we add " " so the whole String gains back it's whitespaces as it was before
        HOW_MANY_WORDS("Counts how many instances of a word can be found", s ->
            Arrays.stream(s.split(" ")) //Stream<String[]>
            .collect(Collectors.groupingBy(Function.identity(), Collectors.counting())) //keys = identity, so equal names. values = counting.
            .entrySet().stream() //we created a Map. Now we get the entries (stream of entries), and write all entries in a single String, then we join all strings so it's easily printable
            .map( kv -> kv.getValue() + " instances of " + kv.getKey()) //stream of Strings.
            .collect(Collectors.joining("; "))
        );

        private final String commandName;
        private final Function<String, String> fun;

        Command(final String name, final Function<String, String> process) {
            commandName = name;
            fun = process;
        }

        @Override
        public String toString() {
            return commandName;
        }

        String translate(final String s) {
            return fun.apply(s);
        }
    }

    private LambdaFilter() {
        super("Lambda filter GUI");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        final JPanel panel1 = new JPanel();
        final LayoutManager layout = new BorderLayout();
        panel1.setLayout(layout);
        final JComboBox<Command> combo = new JComboBox<>(Command.values());
        panel1.add(combo, BorderLayout.NORTH);
        final JPanel centralPanel = new JPanel(new GridLayout(1, 2));
        final JTextArea left = new JTextArea();
        left.setBorder(BorderFactory.createLineBorder(Color.BLACK));
        final JTextArea right = new JTextArea();
        right.setBorder(BorderFactory.createLineBorder(Color.BLACK));
        right.setEditable(false);
        centralPanel.add(left);
        centralPanel.add(right);
        panel1.add(centralPanel, BorderLayout.CENTER);
        final JButton apply = new JButton("Apply");
        apply.addActionListener(ev ->
            right.setText(
                ((Command) Objects.requireNonNull(combo.getSelectedItem()))
                    .translate(left.getText())
            )
        );
        panel1.add(apply, BorderLayout.SOUTH);
        setContentPane(panel1);
        final Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
        final int sw = (int) screen.getWidth();
        final int sh = (int) screen.getHeight();
        setSize(sw / 4, sh / 4);
        setLocationByPlatform(true);
    }

    /**
     * Program entry point.
     */
    public static void main() {
        final LambdaFilter gui = new LambdaFilter();
        gui.setVisible(true);
    }
}
