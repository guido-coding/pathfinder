package pathfinder;

import java.util.ArrayList;
import java.util.List;

public class Grid3D implements ValidMoveCheckable<Node3D> {
	
	private final boolean[][][] grid;
	
	public Grid3D(boolean[][][] grid) {
		if (grid == null) {
			throw new IllegalArgumentException("Grid cannot be null.");
		}
		
		this.grid = grid;
	}
	
	public Grid3D(int xMax, int yMax, int zMax, double fractionAccessable, Node3D start, Node3D target) {
		if (xMax <= 0 || yMax <= 0 || zMax <= 0) throw new IllegalArgumentException("Dimensions should be larger than 0");
		
		if (fractionAccessable < 0) fractionAccessable = 0;
		if (fractionAccessable > 1) fractionAccessable = 1;
		
		grid = new boolean[zMax][yMax][xMax];
		
		for (int z = 0; z<zMax; z++) {
			for (int y = 0; y<yMax; y++) {
				for (int x = 0; x<xMax; x++) {
					grid[z][y][x] = (Math.random() < fractionAccessable);
				}
			}
		}
		
		grid[start.z()][start.y()][start.x()] = true;
		grid[start.z()][target.y()][target.x()] = true;
	}
	
	public Grid3D(int xMax, int yMax, int zMax, Node3D start, Node3D target) {
		this(xMax, yMax, zMax, start, target, Node3D.NeighborModels.ALL);
	}
	
	public Grid3D(int xMax, int yMax, int zMax, Node3D start, Node3D target, Node3D.NeighborModels model) {
		if (xMax <= 0 || yMax <= 0 || zMax <= 0) throw new IllegalArgumentException("Dimensions should be larger than 0");
		
		grid = new boolean[zMax][yMax][xMax];
		grid[start.z()][start.y()][start.x()] = true;
		grid[start.z()][target.y()][target.x()] = true;
		
		PathFinder<Node3D> pathFinder = new PathFinder<>(Node3D.createNeighborModel(model));
		
		
		/*
		List<Node3D> nodes = new ArrayList<Node3D>();
		nodes.add(start);
		
		for (int i=0; i<40;i++) {		
			Node3D node = new Node3D((int)(Math.random()*xMax), (int)(Math.random()*yMax), (int)(Math.random()*zMax));
			pathFinder.findPath(nodes.get((int)(Math.random()*nodes.size())), node).ifPresent(
					path -> path.forEach(
							n -> grid[n.z()][n.y()][n.x()] = true));
			nodes.add(node);
		}
		
		pathFinder.findPath(nodes.get((int)(Math.random()*nodes.size())), target).ifPresent(
				path -> path.forEach(
						n -> grid[n.z()][n.y()][n.x()] = true));
		*/
		
		List<Node3D> nodes = new ArrayList<Node3D>();
		
		for (int i=0; i<3;i++) {		
			Node3D node = new Node3D((int)(Math.random()*xMax), (int)(Math.random()*yMax), (int)(Math.random()*zMax));
			nodes.add(node);
			pathFinder.findPath(start, node).ifPresent(
					path -> path.forEach(
							n -> grid[n.z()][n.y()][n.x()] = true));
			grid[node.z()][node.y()][node.x()] = true;
		}	
		
		for (int i=0; i<5; i++) {			
			List<Node3D> nodesNew = new ArrayList<Node3D>();
			for (Node3D startNode : nodes) {
				Node3D node = new Node3D((int)(Math.random()*xMax), (int)(Math.random()*yMax), (int)(Math.random()*zMax));
				nodesNew.add(node);
				pathFinder.findPath(startNode, node).ifPresent(
						path -> path.forEach(
								n -> grid[n.z()][n.y()][n.x()] = true));
				grid[node.z()][node.y()][node.x()] = true;
			}	
			nodes.clear();
			nodes.addAll(nodesNew);
		}

		for (Node3D startNode : nodes) {
			pathFinder.findPath(startNode, target).ifPresent(
					path -> path.forEach(
							n -> grid[n.z()][n.y()][n.x()] = true));
		}
		
		
		
	}
	

	@Override
	public boolean isValidMove(Node3D node) {
		if (
				node.x() < 0 || node.y() < 0 || node.z() < 0 ||
				node.x() >= grid[0][0].length || node.y() >= grid[0].length || node.z() >= grid.length
				) return false;
		
		return grid[node.z()][node.y()][node.x()];
	}
	
	public boolean[][][] getGrid() {
		return grid;
	}

}
