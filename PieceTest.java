import junit.framework.TestCase;

import java.util.*;

/*
  Unit test for Piece class -- starter shell.
 */
public class PieceTest extends TestCase {
	// You can create data to be used in the your
	// test cases like this. For each run of a test method,
	// a new PieceTest object is created and setUp() is called
	// automatically by JUnit.
	// For example, the code below sets up some
	// pyramid and s pieces in instance variables
	// that can be used in tests.
	private Piece pyr1, pyr2, pyr3, pyr4;
	private Piece s, sRotated;
	private Piece s2, s2Rotated;
	private Piece stick, stickRotated;
	private Piece square, squareRotated;
	private Piece l1, l1Rotated;
	private Piece l2, l2Rotated;

	protected void setUp() throws Exception {
		super.setUp();

		// 4-state piece
		pyr1 = new Piece(Piece.PYRAMID_STR);
		pyr2 = pyr1.computeNextRotation();
		pyr3 = pyr2.computeNextRotation();
		pyr4 = pyr3.computeNextRotation();

		s = new Piece(Piece.S1_STR);
		sRotated = s.computeNextRotation();

		stick = new Piece(Piece.STICK_STR);
		stickRotated = stick.computeNextRotation();

		square = new Piece(Piece.SQUARE_STR);
		squareRotated = square.computeNextRotation();

		l1 = new Piece(Piece.L1_STR);
		l1Rotated = l1.computeNextRotation();

		s2 = new Piece(Piece.S2_STR);
		s2Rotated = s2.computeNextRotation();

		l2 = new Piece(Piece.L2_STR);
		l2Rotated = l2.computeNextRotation();
	}
	
	// Here are some sample tests to get you started
	
	public void testSampleSize() {
		// Check size of pyr piece
		assertEquals(3, pyr1.getWidth());
		assertEquals(2, pyr1.getHeight());
		
		// Now try after rotation
		// Effectively we're testing size and rotation code here
		assertEquals(2, pyr2.getWidth());
		assertEquals(3, pyr2.getHeight());

		assertEquals(1, stick.getWidth());
		assertEquals(4, stick.getHeight());
		assertEquals(4, stickRotated.getWidth());
		assertEquals(1, stickRotated.getHeight());

		assertEquals(2, square.getWidth());
		assertEquals(2, square.getHeight());
		assertEquals(2, squareRotated.getWidth());
		assertEquals(2, squareRotated.getHeight());

		assertEquals(2, pyr4.getWidth());
		assertEquals(3, pyr4.getHeight());

		assertEquals(2, l2.getWidth());
		assertEquals(3, l2.getHeight());
		assertEquals(2, l2Rotated.getHeight());
		assertEquals(3, s2.getWidth());
		assertEquals(3, s2Rotated.getHeight());
		assertEquals(2, s2.getHeight());
	}
	
	
	// Test the skirt returned by a few pieces
	public void testSampleSkirt() {
		// Note must use assertTrue(Arrays.equals(... as plain .equals does not work
		// right for arrays.
		assertTrue(Arrays.equals(new int[] {0, 0, 0}, pyr1.getSkirt()));
		assertTrue(Arrays.equals(new int[] {1, 0, 1}, pyr3.getSkirt()));
		
		assertTrue(Arrays.equals(new int[] {0, 0, 1}, s.getSkirt()));
		assertTrue(Arrays.equals(new int[] {1, 0}, sRotated.getSkirt()));

		assertTrue(Arrays.equals(new int[] {0}, stick.getSkirt()));
		assertTrue(Arrays.equals(new int[] {0, 0, 0, 0}, stickRotated.getSkirt()));

		assertTrue(Arrays.equals(new int[] {0, 0}, l1.getSkirt()));
		assertTrue(Arrays.equals(new int[] {0, 0, 0}, l1Rotated.getSkirt()));

		assertTrue(Arrays.equals(new int[] {0, 1}, pyr4.getSkirt()));

		assertTrue(Arrays.equals(new int[] {1, 0, 0}, s2.getSkirt()));

		assertTrue(Arrays.equals(new int[] {0, 0}, l2.getSkirt()));
	}

	public void testEquals() {
		// self equality
		assertTrue(pyr1.equals(pyr1));

		// same shape, different object
		Piece pyrCopy = new Piece(Piece.PYRAMID_STR);
		assertTrue(pyr1.equals(pyrCopy));

		assertFalse(pyr1.equals(pyr2));
		assertFalse(stick.equals(stickRotated));

		assertFalse(pyr1.equals(s));

		Piece backwardSquare = new Piece("1 1  1 0  0 1  0 0");
		assertTrue(square.equals(backwardSquare));

		assertTrue(pyr4.computeNextRotation().equals(pyr1));
	}

	public void testFastRotation() {
		Piece[] pieces = Piece.getPieces();

		Piece fastPyr = pieces[Piece.PYRAMID];
		Piece fastStick = pieces[Piece.STICK];
		Piece fastSquare = pieces[Piece.SQUARE];

		Piece p2 = fastPyr.fastRotation();
		Piece p3 = p2.fastRotation();
		Piece p4 = p3.fastRotation();
		Piece p5 = p4.fastRotation();

		assertFalse(fastPyr.equals(p2));
		assertFalse(fastPyr.equals(p3));
		assertTrue(fastPyr.equals(p5));

		Piece s2 = fastStick.fastRotation();
		Piece s3 = s2.fastRotation();

		assertFalse(fastStick.equals(s2));
		assertTrue(fastStick.equals(s3));

		Piece sq2 = fastSquare.fastRotation();
		assertTrue(fastSquare.equals(sq2));
	}

	public void testGetBody() {
		Piece p = new Piece("0 0  1 0  2 0  1 1");

		TPoint[] body = p.getBody();

		assertEquals(4, body.length);

		assertEquals(new TPoint(0, 0), body[0]);
		assertEquals(new TPoint(1, 0), body[1]);
		assertEquals(new TPoint(2, 0), body[2]);
		assertEquals(new TPoint(1, 1), body[3]);
	}

	public void testBadStringParsing() {
		try {
			new Piece("0 0  0 1  0 2  oops 3");

			// line above should throw an exception
			fail("Expected a RuntimeException when parsing a bad string");
			// also this line drops the line coverage of PieceTest.java, but
			// we still need to keep it to make sure the exception is thrown

		} catch (RuntimeException e) {
			assertTrue(e.getMessage().startsWith("Could not parse x,y string:"));
		}
	}
	
}
