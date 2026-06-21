package example;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;

import pathfinder.Grid2D;
import pathfinder.Grid3D;
import pathfinder.Node2D;
import pathfinder.Node3D;
import pathfinder.PathFinder;
import pathfinder.Node2D.NeighborModels;

public class Example {

	public static void main(String arg[]) {

		Example example = new Example();
		
		example.case1();
		example.case2();
		example.case3();
		example.case4();
		example.case5();
		
		
		int count = 0;
		for (int i=0; i<10; i++) {			
			count += example.performanceTest();
		}
		System.out.println("Average: " + (count / 10) + " ms.");
		
	}
	
	
	
	private void case1() {
		PathFinder<Node2D> pathFinder = new PathFinder<>((_) -> true, Node2D.createDefaultNeighborModel()	); 
		
		Node2D start = new Node2D(0,0);
		Node2D target = new Node2D(3,3);

		Future<Optional<List<Node2D>>> future = pathFinder.findPathAsync(start, target);
		try {
			future.get().ifPresentOrElse(
					PathFinder::printPath, 
					() -> System.out.println("No path found")
					);
		} catch (InterruptedException e) {
			e.printStackTrace();
		} catch (ExecutionException e) {
			e.printStackTrace();
		} 
	}
	
	private void case2() {
		int size = 50;
		Node2D start2 = new Node2D((int)(Math.random() * size),(int)(Math.random() * size));
		Node2D target2 = new Node2D((int)(Math.random() * size),(int)(Math.random() * size));
		Grid2D grid2 = new Grid2D(size,size,0.5, start2, target2);
		PathFinder<Node2D> pathFinder2 = new PathFinder<>(grid2, Node2D.createNeighborModel(NeighborModels.SQUARE));
		pathFinder2.findPath(start2, target2).ifPresentOrElse(
				grid2::printPath, 
				() -> System.out.println("No path found")
			);
	}
	
	private void case3() {
		boolean[][] grid = new boolean[10][10];
		for (int y = 0; y<grid.length; y++) {
			for (int x = 0; x<grid[0].length; x++) {
				grid[y][x] = true;
			}
		}
		
		grid[3][4] = false;
		grid[2][4] = false;
		grid[1][4] = false;
		grid[4][4] = false;
		grid[5][4] = false;
		grid[1][3] = false;
		grid[5][3] = false;
		grid[2][5] = false;
		grid[4][5] = false;
		Grid2D g = new Grid2D(grid);
		PathFinder<Node2D> pathFinder3 = new PathFinder<>(g, Node2D.createNeighborModel(NeighborModels.SQUARE));
		Node2D start3 = new Node2D(2, 3);
		Node2D target3 = new Node2D(5, 3);
		pathFinder3.findPath(start3, target3).ifPresentOrElse(
				g::printPath, 
				() -> System.out.println("No path found")
			);
	}
	
	private void case4() {

		PathFinder<Node3D> pathFinder = new PathFinder<>((_) -> true, Node3D.createNeighborModel(Node3D.NeighborModels.NO_DIAGONAL));
		Node3D start = new Node3D(0,0,0);
		Node3D target = new Node3D(3,3,4);
		pathFinder.findPath(start, target).ifPresentOrElse(
				PathFinder::printPath, 
				() -> System.out.println("No path found")
			);
	}
	
	private void case5() {
		int size = 10;
		Node3D start2 = new Node3D((int)(Math.random() * size),(int)(Math.random() * size),(int)(Math.random() * size));
		Node3D target2 = new Node3D((int)(Math.random() * size),(int)(Math.random() * size),(int)(Math.random() * size));
		Grid3D grid = new Grid3D(size,size, size ,0.7, start2, target2);
		
		PathFinder<Node3D> pathFinder = new PathFinder<>(grid, Node3D.createNeighborModel());
		pathFinder.findPath(start2, target2).ifPresentOrElse(
				PathFinder::printPath, 
				() -> System.out.println("No path found")
			);
	}

	
	private int performanceTest() {
		int size = 10;
		Node3D start2 = new Node3D((int)(Math.random() * size),(int)(Math.random() * size),(int)(Math.random() * size));
		Node3D target2 = new Node3D((int)(Math.random() * size),(int)(Math.random() * size),(int)(Math.random() * size));

		
		
		//warm-up
		for (int i=0; i<10; i++) {
			Grid3D grid = new Grid3D(size,size, size ,0.7, start2, target2);
			PathFinder<Node3D> pathFinder = new PathFinder<>(grid, Node3D.createNeighborModel(), false, -1);
			pathFinder.findPath(start2, target2);
		}
		
		long start = System.currentTimeMillis();
		
		for (int i=0; i<100; i++) {
			Grid3D grid = new Grid3D(size,size, size ,0.7, start2, target2);
			PathFinder<Node3D> pathFinder = new PathFinder<>(grid, Node3D.createNeighborModel(), false, -1);
			pathFinder.findPath(start2, target2);
		}
		
		long end = System.currentTimeMillis();
		System.out.println(end - start + " ms");
		return (int)(end - start);
		
	}
	
}
