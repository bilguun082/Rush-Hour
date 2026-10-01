package org.example.rushhour;

import org.example.rushhour.model.*;
import org.example.rushhour.pattern.factory.DefaultBoardLoader;
import org.example.rushhour.ui.CoordinateParser;
import org.example.rushhour.ui.MoveParser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

/**
 * Exhaustive unit tests for {@link CoordinateParser} and {@link MoveParser}.
 */
class CoordinateAndMoveParserTest {

    private Board board;
    private MoveParser moveParser;

    @BeforeEach
    void setUp() {
        board = new DefaultBoardLoader().load();
        moveParser = new MoveParser();
    }

    // =========================================================================
    // CoordinateParser Tests
    // =========================================================================

    @Test
    void columnLettersTranslateCorrectly() {
        assertThat(CoordinateParser.columnToLetter(0)).isEqualTo('a');
        assertThat(CoordinateParser.columnToLetter(1)).isEqualTo('b');
        assertThat(CoordinateParser.columnToLetter(11)).isEqualTo('l');

        assertThat(CoordinateParser.letterToColumn('a')).isEqualTo(0);
        assertThat(CoordinateParser.letterToColumn('A')).isEqualTo(0);
        assertThat(CoordinateParser.letterToColumn('l')).isEqualTo(11);
        assertThat(CoordinateParser.letterToColumn('L')).isEqualTo(11);
    }

    @Test
    void invalidColumnLetterThrowsException() {
        assertThatThrownBy(() -> CoordinateParser.letterToColumn('1'))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> CoordinateParser.columnToLetter(-1))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void userRowConvertsCorrectly() {
        assertThat(CoordinateParser.userRowToInternal(1)).isEqualTo(0);
        assertThat(CoordinateParser.userRowToInternal(6)).isEqualTo(5);

        assertThat(CoordinateParser.internalRowToUser(0)).isEqualTo(1);
        assertThat(CoordinateParser.internalRowToUser(5)).isEqualTo(6);
    }

    @Test
    void parseCoordinateMapsProperly() {
        Position p1 = CoordinateParser.parseCoordinate("a1");
        assertThat(p1).isEqualTo(new Position(0, 0));

        Position p2 = CoordinateParser.parseCoordinate("j2");
        assertThat(p2).isEqualTo(new Position(1, 9));

        Position p3 = CoordinateParser.parseCoordinate("l6");
        assertThat(p3).isEqualTo(new Position(5, 11));
    }

    @Test
    void formatCoordinateProducesExpectedString() {
        assertThat(CoordinateParser.formatCoordinate(new Position(0, 0))).isEqualTo("a1");
        assertThat(CoordinateParser.formatCoordinate(new Position(1, 9))).isEqualTo("j2");
        assertThat(CoordinateParser.formatCoordinate(new Position(5, 11))).isEqualTo("l6");
    }

    // =========================================================================
    // MoveParser Tests
    // =========================================================================

    @Test
    void parseStandardDirectionalMove() {
        // Car A is on board
        Move m1 = moveParser.parse("A right 2", board);
        assertThat(m1).isNotNull();
        assertThat(m1.vehicle().getId()).isEqualTo('A');
        assertThat(m1.delta()).isEqualTo(2);

        // Direction alias 'r'
        Move m2 = moveParser.parse("A r 1", board);
        assertThat(m2).isNotNull();
        assertThat(m2.delta()).isEqualTo(1);

        // Move vertical vehicle '1' down 2
        Move m3 = moveParser.parse("1 down 2", board);
        assertThat(m3).isNotNull();
        assertThat(m3.vehicle().getId()).isEqualTo('1');
        assertThat(m3.delta()).isEqualTo(2);

        // Alias 'u' for up
        Move m4 = moveParser.parse("1 u 1", board);
        assertThat(m4).isNotNull();
        assertThat(m4.delta()).isEqualTo(-1);
    }

    @Test
    void parseMoveByCoordinateSelection() {
        // Vehicle A has head at (1, 9) which is j2
        Move m = moveParser.parse("j2 right 1", board);
        assertThat(m).isNotNull();
        assertThat(m.vehicle().getId()).isEqualTo('A');
        assertThat(m.delta()).isEqualTo(1);
    }

    @Test
    void parseSignedDeltaFormat() {
        Move m1 = moveParser.parse("A +2", board);
        assertThat(m1).isNotNull();
        assertThat(m1.vehicle().getId()).isEqualTo('A');
        assertThat(m1.delta()).isEqualTo(2);

        Move m2 = moveParser.parse("A -1", board);
        assertThat(m2).isNotNull();
        assertThat(m2.delta()).isEqualTo(-1);
    }

    @Test
    void parseMoveWithIncompatibleOrientationReturnsNullAndSetsError() {
        // Car A is HORIZONTAL — moving up is impossible
        Move m = moveParser.parse("A up 1", board);
        assertThat(m).isNull();
        assertThat(moveParser.getLastError()).contains("HORIZONTAL and cannot move up or down");

        // Vehicle 1 is VERTICAL — moving left is impossible
        Move m2 = moveParser.parse("1 left 2", board);
        assertThat(m2).isNull();
        assertThat(moveParser.getLastError()).contains("VERTICAL and cannot move left or right");
    }

    @Test
    void parseInvalidMoveStringsReturnsNull() {
        assertThat(moveParser.parse("", board)).isNull();
        assertThat(moveParser.parse("nonexistent right 2", board)).isNull();
        assertThat(moveParser.parse("A right zero", board)).isNull();
        assertThat(moveParser.parse("A right -2", board)).isNull();
    }
}
