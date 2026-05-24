import javax.swing.*;
import java.awt.*;

public class JBrainTetris extends JTetris {

    // constants to avoid magic numbers
    private static final int MIN_SLIDE_VALUE = 0;
    private static final int MAX_SLIDE_VALUE = 100;
    private static final int START_SLIDE_VALUE = 0;
    private static final int TICK_SPACING = 100;
    private static final int VERTICAL_STRUCT_HEIGHT = 15;
    private static final double WORST_SCORE_INITIAL_VALUE = -10000.0;

    // UI related instances
    private JCheckBox brainMode;
    private final DefaultBrain brain;
    private Brain.Move brainMove;
    private JSlider adversary;
    private JLabel okStatus;
    private int currentCount = -1;

    public JBrainTetris(int pixels) {
        super(pixels);
        brain = new DefaultBrain();
    }

    /**
     * Overrides JTetris.createControlPanel() to add our own custom
     * brain controls
     */
    @Override
    public JComponent createControlPanel() {
        JComponent panel = super.createControlPanel();

        panel.add(new JLabel("Brain:"));
        brainMode = new JCheckBox("Brain active");
        panel.add(brainMode);

        panel.add(Box.createVerticalStrut(VERTICAL_STRUCT_HEIGHT));
        panel.add(new JLabel("Adversary:"));
        adversary = new JSlider(MIN_SLIDE_VALUE, MAX_SLIDE_VALUE, START_SLIDE_VALUE);
        adversary.setMajorTickSpacing(TICK_SPACING);
        adversary.setPaintTicks(true);
        panel.add(adversary);

        okStatus = new JLabel("ok");
        panel.add(okStatus);

        return panel;
    }

    /**
     * Overrides the piece generator to occasionally feed the worst possible piece
     */
    @Override
    public Piece pickNextPiece() {
        int sliderValue = adversary.getValue();
        int rand = random.nextInt(MAX_SLIDE_VALUE);

        if (rand >= sliderValue) {
            okStatus.setText("ok");
            return super.pickNextPiece();
        } else {
            // giving sign of worst figure being chosen
            okStatus.setText("*ok*");

            Piece worstPiece = null;
            double worstScore = WORST_SCORE_INITIAL_VALUE;

            Piece[] pieces = Piece.getPieces();

            for (Piece p : pieces) {
                board.commit();
                Brain.Move move = brain.bestMove(board, p, HEIGHT - TOP_SPACE, null);
                // higher scores to worst boards
                if (move != null && move.score > worstScore) {
                    worstScore = move.score;
                    worstPiece = p;
                }
            }

            if (worstPiece != null) {
                return worstPiece;
            } else {
                return super.pickNextPiece(); // we fall back just in case
            }
        }
    }

    public static void main(String[] args) {
        JBrainTetris tetris = new JBrainTetris(16);
        JFrame frame = JTetris.createFrame(tetris);
        frame.setVisible(true);
    }

    @Override
    public void tick(int verb){
        if (brainMode.isSelected() && verb == DOWN) {
            if (currentPiece != null) {

                if (count != currentCount) {
                    currentCount = count;
                    board.undo();
                    brainMove = brain.bestMove(board, currentPiece, HEIGHT - TOP_SPACE, brainMove);
                }

                if (brainMove != null) {
                    if (!currentPiece.equals(brainMove.piece)) {
                        super.tick(ROTATE);
                    }

                    if (brainMove.x > currentX) {
                        super.tick(RIGHT);
                    } else if (brainMove.x < currentX) {
                        super.tick(LEFT);
                    }
                }
            }
        }
        super.tick(verb);
    }
}