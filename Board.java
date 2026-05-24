// Board.java

/**
 CS108 Tetris Board.
 Represents a Tetris board -- essentially a 2-d grid
 of booleans. Supports tetris pieces and row clearing.
 Has an "undo" feature that allows clients to add and remove pieces efficiently.
 Does not do any drawing or have any idea of pixels. Instead,
 just represents the abstract 2-d board.
*/
public class Board	{
	// Some ivars are stubbed out for you:
	private int width;
	private int height;
	private boolean[][] grid;
	private boolean DEBUG = true;
	boolean committed;

	private int maxHeight;
	private int[] heightAtColumn;
	private int[] widthAtRow;

	private int[] backupHeightAtColumn;
	private int[] backupWidthAtRow;
	private boolean[][] backupGrid;
	private int backupMaxHeight;
	
	// Here a few trivial methods are provided:
	
	/**
	 Creates an empty board of the given width and height
	 measured in blocks.
	*/
	public Board(int width, int height) {
		this.width = width;
		this.height = height;
		grid = new boolean[width][height];
		committed = true;

		// writes zeros by default
		heightAtColumn = new int[width];
		widthAtRow = new int[height];
		maxHeight = 0;

		// initialize backups
		backupHeightAtColumn = new int[width];
		backupWidthAtRow = new int[height];
		backupGrid = new boolean[width][height];
		backupMaxHeight = 0;
	}
	
	
	/**
	 Returns the width of the board in blocks.
	*/
	public int getWidth() {
		return width;
	}
	
	
	/**
	 Returns the height of the board in blocks.
	*/
	public int getHeight() {
		return height;
	}
	
	
	/**
	 Returns the max column height present in the board.
	 For an empty board this is 0.
	*/
	public int getMaxHeight() {	 
		return maxHeight;
	}
	
	
	/**
	 Checks the board for internal consistency -- used
	 for debugging.
	*/
	public void sanityCheck() {
		if (DEBUG) {
			checkWidthAtRow();

			checkHeightAtColumn();

			checkMaxHeight();
		}
	}

	private void checkWidthAtRow(){
		for(int r = 0; r < height; r++){
			int widthAtRowCount = 0;
			for(int c = 0; c < width; c++){
				if(grid[c][r]){
					widthAtRowCount++;
				}
			}
			if (widthAtRowCount != widthAtRow[r]) {
				throw new RuntimeException("widthAtRow is not correct at row " + r);
			}
		}
	}

	private void checkHeightAtColumn(){
		for(int c = 0; c < width; c++){
			int heightAtColumnCount = 0;
			for(int r = 0; r < height; r++){
				if(grid[c][r]){
					heightAtColumnCount = r + 1;
				}
			}
			if (heightAtColumnCount != heightAtColumn[c]) {
				throw new RuntimeException("heightAtColumns is not correct at column " + c);
			}
		}
	}

	private void checkMaxHeight(){
		int currMaxHeight = 0;
		for(int heigth : heightAtColumn){
			currMaxHeight = Math.max(currMaxHeight, heigth);
		}
		if (currMaxHeight != maxHeight) {
			throw new RuntimeException("maxHeight is not correct");
		}
	}

	/**
	 Given a piece and an x, returns the y
	 value where the piece would come to rest
	 if it were dropped straight down at that x.
	 
	 <p>
	 Implementation: use the skirt and the col heights
	 to compute this fast -- O(skirt length).
	*/
	public int dropHeight(Piece piece, int x) {
		int[] skirt = piece.getSkirt();
		int maxLandingY = 0;

		for (int i = 0; i < skirt.length; i++) {
			int landingYForCol = heightAtColumn[x + i] - skirt[i];

			if (landingYForCol > maxLandingY) {
				maxLandingY = landingYForCol;
			}
		}

		return maxLandingY;
	}
	
	
	/**
	 Returns the height of the given column --
	 i.e. the y value of the highest block + 1.
	 The height is 0 if the column contains no blocks.
	*/
	public int getColumnHeight(int x) {
		return heightAtColumn[x]; // YOUR CODE HERE
	}
	
	
	/**
	 Returns the number of filled blocks in
	 the given row.
	*/
	public int getRowWidth(int y) {
		return widthAtRow[y]; // YOUR CODE HERE
	}
	
	
	/**
	 Returns true if the given block is filled in the board.
	 Blocks outside of the valid width/height area
	 always return true.
	*/
	public boolean getGrid(int x, int y) {
		if (x < 0 || x >= width || y < 0 || y >= height) {
			return true;
		}
		return grid[x][y];
	}
	
	
	public static final int PLACE_OK = 0;
	public static final int PLACE_ROW_FILLED = 1;
	public static final int PLACE_OUT_BOUNDS = 2;
	public static final int PLACE_BAD = 3;
	
	/**
	 Attempts to add the body of a piece to the board.
	 Copies the piece blocks into the board grid.
	 Returns PLACE_OK for a regular placement, or PLACE_ROW_FILLED
	 for a regular placement that causes at least one row to be filled.
	 
	 <p>Error cases:
	 A placement may fail in two ways. First, if part of the piece may falls out
	 of bounds of the board, PLACE_OUT_BOUNDS is returned.
	 Or the placement may collide with existing blocks in the grid
	 in which case PLACE_BAD is returned.
	 In both error cases, the board may be left in an invalid
	 state. The client can use undo(), to recover the valid, pre-place state.
	*/
	public int place(Piece piece, int x, int y) {
		// flag !committed problem
		if (!committed) throw new RuntimeException("place commit problem");
			
		int result = PLACE_OK;

		backupData();
		committed = false;

		TPoint[] body = piece.getBody();
		for (TPoint p : body) {
			int boardX = x + p.x;
			int boardY = y + p.y;

			if (boardX < 0 || boardX >= width || boardY < 0 || boardY >= height) {
				return PLACE_OUT_BOUNDS;
			}

			if (grid[boardX][boardY]) {
				return PLACE_BAD;
			}

			grid[boardX][boardY] = true;
			widthAtRow[boardY]++;

			if (widthAtRow[boardY] == width) {
				result = PLACE_ROW_FILLED;
			}

			heightAtColumn[boardX] = Math.max(heightAtColumn[boardX], boardY + 1);
			maxHeight = Math.max(maxHeight, heightAtColumn[boardX]);
		}

		sanityCheck();

		return result;
	}

	private void backupData(){
		System.arraycopy(heightAtColumn, 0, backupHeightAtColumn, 0, width);
		System.arraycopy(widthAtRow, 0, backupWidthAtRow, 0, height);
		for (int c = 0; c < width; c++) {
			System.arraycopy(grid[c], 0, backupGrid[c], 0, height);
		}
		backupMaxHeight = maxHeight;
	}

	/**
	 Deletes rows that are filled all the way across, moving
	 things above down. Returns the number of rows cleared.
	*/
	public int clearRows() {
		if (committed) {
			backupData();
			committed = false;
		}

		// bubble down rows
		int rowsCleared = 0;
		int toRow = 0;
		for (int fromRow = 0; fromRow < maxHeight; fromRow++) {
			if (widthAtRow[fromRow] == width) {
				rowsCleared++;
			} else {
				widthAtRow[toRow] = widthAtRow[fromRow];
				for (int c = 0; c < width; c++) {
					grid[c][toRow] = grid[c][fromRow];
				}
				toRow++;
			}
		}

		cleanLeftOverRows(toRow);
		recalculateVariables(toRow);

		sanityCheck();
		return rowsCleared;
	}

	private void cleanLeftOverRows(int toRow){
		for (int r = toRow; r < maxHeight; r++) {
			widthAtRow[r] = 0;
			for (int c = 0; c < width; c++) {
				grid[c][r] = false;
			}
		}
	}

	private void recalculateVariables(int toRow){
		maxHeight = 0;
		for (int c = 0; c < width; c++) {
			int colHeight = 0;
			for (int r = toRow - 1; r >= 0; r--) {
				if (grid[c][r]) {
					colHeight = r + 1;
					break;
				}
			}
			heightAtColumn[c] = colHeight;
			maxHeight = Math.max(maxHeight, colHeight);
		}
	}

	/**
	 Reverts the board to its state before up to one place
	 and one clearRows();
	 If the conditions for undo() are not met, such as
	 calling undo() twice in a row, then the second undo() does nothing.
	 See the overview docs.
	*/
	public void undo() {
		if(committed)return;

		// we make swaps for variables
		int[] tempWidth = widthAtRow;
		widthAtRow = backupWidthAtRow;
		backupWidthAtRow = tempWidth;

		int[] tempHeight = heightAtColumn;
		heightAtColumn = backupHeightAtColumn;
		backupHeightAtColumn = tempHeight;

		boolean[][] tempGrid = grid;
		grid = backupGrid;
		backupGrid = tempGrid;

		int tempMaxHeight = maxHeight;
		maxHeight = backupMaxHeight;
		backupMaxHeight = tempMaxHeight;

		commit();

		sanityCheck();
	}
	
	
	/**
	 Puts the board in the committed state.
	*/
	public void commit() {
		committed = true;
	}


	
	/*
	 Renders the board state as a big String, suitable for printing.
	 This is the sort of print-obj-state utility that can help see complex
	 state change over time.
	 (provided debugging utility) 
	 */
	public String toString() {
		StringBuilder buff = new StringBuilder();
		for (int y = height-1; y>=0; y--) {
			buff.append('|');
			for (int x=0; x<width; x++) {
				if (getGrid(x,y)) buff.append('+');
				else buff.append(' ');
			}
			buff.append("|\n");
		}
		for (int x=0; x<width+2; x++) buff.append('-');
		return(buff.toString());
	}
}


