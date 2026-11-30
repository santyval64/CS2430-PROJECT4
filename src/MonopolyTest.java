
import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

import org.junit.jupiter.api.Test;

public class MonopolyTest {

    // ---------------- BOARD TESTS ----------------

    @Test
    public void testBoardHas40Squares() {
        Board board = new Board();

        assertEquals(Board.SIZE, 40);
        assertEquals("GO", board.get(0).getName());
        assertEquals("Boardwalk", board.get(39).getName());
    }

    @Test
    public void testBoardSquareTypes() {
        Board board = new Board();

        assertEquals(Square.Type.GO, board.get(0).getType());
        assertEquals(Square.Type.PROPERTY, board.get(1).getType());
        assertEquals(Square.Type.CHANCE, board.get(7).getType());
        assertEquals(Square.Type.JAIL, board.get(10).getType());
        assertEquals(Square.Type.RAILROAD, board.get(5).getType());
        assertEquals(Square.Type.UTILITY, board.get(12).getType());
        assertEquals(Square.Type.GO_TO_JAIL, board.get(30).getType());
        assertEquals(Square.Type.FREE_PARKING, board.get(20).getType());
        assertEquals(Square.Type.TAX, board.get(38).getType());
    }

    @Test
    public void testBoardRejectsInvalidIndex() {
        Board board = new Board();

        assertThrows(IllegalArgumentException.class, () -> board.get(-1));
        assertThrows(IllegalArgumentException.class, () -> board.get(40));
    }

    @Test
    public void testNearestForwardDestination() {
        assertEquals(15, Board.nearestForward(10, 5, 15, 25, 35));
        assertEquals(5, Board.nearestForward(36, 5, 15, 25, 35));
        assertEquals(12, Board.nearestForward(11, 12, 28));
    }

    @Test
    public void testNearestForwardSamePositionRequiresFullLoop() {
        assertEquals(10, Board.nearestForward(10, 10));
    }


    // ---------------- SQUARE TESTS ----------------

    @Test
    public void testSquareStoresInformation() {
        Square square = new Square(3, "Baltic Avenue",
                Square.Type.PROPERTY);

        assertEquals(3, square.getIndex());
        assertEquals("Baltic Avenue", square.getName());
        assertEquals(Square.Type.PROPERTY, square.getType());
    }


    // ---------------- CARD TESTS ----------------

    @Test
    public void testCardStoresInformation() {
        Card card = new Card(Card.DeckType.CHANCE,
                "Advance to Boardwalk",
                Card.Action.ADVANCE_TO_BOARDWALK);

        assertEquals(Card.DeckType.CHANCE, card.getDeckType());
        assertEquals("Advance to Boardwalk", card.getDescription());
        assertEquals(Card.Action.ADVANCE_TO_BOARDWALK, card.getAction());
    }


    // ---------------- DICE TESTS ----------------

    @Test
    public void testDiceRollValuesAreValid() {
        Dice dice = new Dice(new Random(2430));

        for (int i = 0; i < 100; i++) {
            Dice.Roll roll = dice.roll();

            assertTrue(roll.getFirst() >= 1 && roll.getFirst() <= 6);
            assertTrue(roll.getSecond() >= 1 && roll.getSecond() <= 6);
            assertTrue(roll.sum() >= 2 && roll.sum() <= 12);
        }
    }

    @Test
    public void testRollDetectsDoubles() {
        Dice.Roll doubles = new Dice.Roll(4, 4);
        Dice.Roll nonDoubles = new Dice.Roll(3, 5);

        assertTrue(doubles.isDouble());
        assertFalse(nonDoubles.isDouble());
        assertEquals(8, doubles.sum());
        assertEquals(8, nonDoubles.sum());
    }

    @Test
    public void testRollRejectsInvalidValues() {
        assertThrows(IllegalArgumentException.class,
                () -> new Dice.Roll(0, 3));

        assertThrows(IllegalArgumentException.class,
                () -> new Dice.Roll(3, 7));
    }


    // ---------------- PLAYER TESTS ----------------

    @Test
    public void testPlayerStartsAtGo() {
        Player player = new Player();

        assertEquals(Board.GO, player.getPosition());
        assertFalse(player.isJailed());
        assertEquals(0, player.getPositionMoves());
        assertEquals(0, player.getFailedJailAttempts());
        assertFalse(player.hasJailCard());
    }

    @Test
    public void testPlayerMovement() {
        Player player = new Player();

        player.moveTo(5);

        assertEquals(5, player.getPosition());
        assertEquals(1, player.getPositionMoves());

        // Moving to the same position does not count as a relocation.
        
        player.moveTo(5);

        assertEquals(1, player.getPositionMoves());
    }

    @Test
    public void testPlayerRejectsInvalidPosition() {
        Player player = new Player();

        assertThrows(IllegalArgumentException.class,
                () -> player.moveTo(-1));

        assertThrows(IllegalArgumentException.class,
                () -> player.moveTo(40));
    }

    @Test
    public void testSendPlayerToJail() {
        Player player = new Player();

        player.moveTo(8);
        player.sendToJail();

        assertEquals(Board.JAIL, player.getPosition());
        assertTrue(player.isJailed());
        assertEquals(0, player.getFailedJailAttempts());
    }

    @Test
    public void testFailedJailAttempts() {
        Player player = new Player();

        player.sendToJail();
        player.recordFailedJailAttempt();
        player.recordFailedJailAttempt();

        assertEquals(2, player.getFailedJailAttempts());

        player.releaseFromJail();

        assertFalse(player.isJailed());
        assertEquals(0, player.getFailedJailAttempts());
    }

    @Test
    public void testFailedJailAttemptRequiresJail() {
        Player player = new Player();

        assertThrows(IllegalStateException.class,
                player::recordFailedJailAttempt);
    }

    @Test
    public void testPlayerCanHoldAndUseJailCard() {
        Player player = new Player();

        Card card = new Card(Card.DeckType.CHANCE,
                "Get Out of Jail Free",
                Card.Action.GET_OUT_OF_JAIL_FREE);

        player.holdJailCard(card);

        assertTrue(player.hasJailCard());
        assertEquals(card, player.useJailCard());
        assertFalse(player.hasJailCard());
    }

    @Test
    public void testPlayerRejectsNonJailCard() {
        Player player = new Player();

        Card card = new Card(Card.DeckType.CHANCE,
                "Advance to Boardwalk",
                Card.Action.ADVANCE_TO_BOARDWALK);

        assertThrows(IllegalArgumentException.class,
                () -> player.holdJailCard(card));
    }

    @Test
    public void testPlayerRejectsDuplicateJailCardFromSameDeck() {
        Player player = new Player();

        Card first = new Card(Card.DeckType.CHANCE,
                "Get Out of Jail Free",
                Card.Action.GET_OUT_OF_JAIL_FREE);

        Card second = new Card(Card.DeckType.CHANCE,
                "Get Out of Jail Free",
                Card.Action.GET_OUT_OF_JAIL_FREE);

        player.holdJailCard(first);

        assertThrows(IllegalStateException.class,
                () -> player.holdJailCard(second));
    }

    @Test
    public void testPlayerPrefersChanceJailCard() {
        Player player = new Player();

        Card chance = new Card(Card.DeckType.CHANCE,
                "Chance jail card",
                Card.Action.GET_OUT_OF_JAIL_FREE);

        Card chest = new Card(Card.DeckType.COMMUNITY_CHEST,
                "Chest jail card",
                Card.Action.GET_OUT_OF_JAIL_FREE);

        player.holdJailCard(chest);
        player.holdJailCard(chance);

        assertEquals(chance, player.useJailCard());
        assertTrue(player.hasJailCard());
        assertEquals(chest, player.useJailCard());
        assertFalse(player.hasJailCard());
    }


    // ---------------- DECK TESTS ----------------

    @Test
    public void testDeckDrawsCards() {
        List<Card> cards = Arrays.asList(
                new Card(Card.DeckType.CHANCE, "Card 1",
                        Card.Action.NONE),
                new Card(Card.DeckType.CHANCE, "Card 2",
                        Card.Action.NONE));

        Deck deck = new Deck(Card.DeckType.CHANCE,
                cards, new Random(2430), false);

        assertEquals(2, deck.getDrawPileSize());

        deck.draw();

        assertEquals(1, deck.getDrawPileSize());
    }

    @Test
    public void testDeckDiscardsAndReshuffles() {
        List<Card> cards = Arrays.asList(
                new Card(Card.DeckType.CHANCE, "Card 1",
                        Card.Action.NONE),
                new Card(Card.DeckType.CHANCE, "Card 2",
                        Card.Action.NONE));

        Deck deck = new Deck(Card.DeckType.CHANCE,
                cards, new Random(2430), false);

        Card first = deck.draw();
        Card second = deck.draw();

        assertEquals(0, deck.getDrawPileSize());

        deck.discard(first);
        deck.discard(second);

        assertEquals(2, deck.getDiscardPileSize());

        // Drawing when empty replenishes the draw pile.
        Card next = deck.draw();

        assertNotNull(next);
        assertEquals(1, deck.getDrawPileSize());
        assertEquals(0, deck.getDiscardPileSize());
    }

    @Test
    public void testDeckRejectsWrongDeckCard() {
        List<Card> cards = Arrays.asList(
                new Card(Card.DeckType.CHANCE, "Card 1",
                        Card.Action.NONE));

        Deck deck = new Deck(Card.DeckType.CHANCE,
                cards, new Random(2430), false);

        Card chestCard = new Card(Card.DeckType.COMMUNITY_CHEST,
                "Chest card", Card.Action.NONE);

        assertThrows(IllegalArgumentException.class,
                () -> deck.discard(chestCard));
    }

    @Test
    public void testDeckRejectsEmptyInitialCards() {
        assertThrows(IllegalArgumentException.class,
                () -> new Deck(Card.DeckType.CHANCE,
                        new ArrayList<Card>(),
                        new Random(2430), false));
    }

    @Test
    public void testDeckRejectsCardOfWrongTypeAtConstruction() {
        List<Card> cards = Arrays.asList(
                new Card(Card.DeckType.COMMUNITY_CHEST,
                        "Chest card", Card.Action.NONE));

        assertThrows(IllegalArgumentException.class,
                () -> new Deck(Card.DeckType.CHANCE,
                        cards, new Random(2430), false));
    }
}
