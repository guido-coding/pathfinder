package pathfinder;

import java.util.List;

public class Grid2D implements ValidMoveCheckable<Node2D> {

	private final boolean[][] grid;
	
	/**
	 * Create grid using a defined grid structure
	 * @param grid
	 */
	public Grid2D(boolean[][] grid) {
		if (grid == null) {
			throw new IllegalArgumentException("Grid cannot be null.");
		}
		
		this.grid = grid;
	}
	
	
	/**
	 * Create a grid that is randomly initialized
	 * @param width
	 * @param height
	 * @param fractionAccessable
	 * @param start
	 * @param target
	 */
	public Grid2D(int width, int height, double fractionAccessable, Node2D start, Node2D target) {
		if (width <= 0 || height <= 0) throw new IllegalArgumentException("Dimensions should be larger than 0");
		if (fractionAccessable < 0) fractionAccessable = 0;
		if (fractionAccessable > 1) fractionAccessable = 1;
		
		grid = new boolean[height][width];
		
		for (int y = 0; y<height; y++) {
			for (int x = 0; x<width; x++) {
				grid[y][x] = (Math.random() < fractionAccessable);
			}
		}
		
		grid[start.y()][start.x()] = true;
		grid[target.y()][target.x()] = true;
	}

	
	
	@Override
	public boolean isValidMove(Node2D node) {
		if (node.x() < 0 || node.y() < 0 || node.x() >= grid[0].length || node.y() >= grid.length) return false;
		
		return grid[node.y()][node.x()];
	}
	
	
	
	/**
	 * Print a graphical representation of the grid and path to the System.out output stream.
	 * @param path
	 */
	public void printPath(List<Node2D> path) {
		boolean[][] nodes = new boolean[grid.length][grid[0].length];
		path.forEach(node -> nodes[node.y()][node.x()] = true);
		
		System.out.println("---Calculated path ---");
		for (int y = 0; y<grid.length; y++) {
			for (int x = 0; x<grid[0].length; x++) {
				System.out.print("__");
			}
			System.out.println("_");
			for (int x = 0; x<grid[0].length; x++) {
				System.out.print("|");
				if (!grid[y][x]) {
					System.out.print("x");
				} else if (nodes[y][x]) {
					System.out.print("o");
				} else {
					System.out.print(" ");
				}
			}
			System.out.println("|");
		}
		for (int x = 0; x<grid[0].length; x++) {
			System.out.print("__");
		}
		System.out.println("_");
		System.out.println("---");
	
	}
	
	
}
