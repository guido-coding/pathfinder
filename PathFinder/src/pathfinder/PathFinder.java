package pathfinder;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Future;
import java.util.concurrent.FutureTask;



/**
 * Pathfinding algorithm using A* algorithm
 * https://en.wikipedia.org/wiki/A*_search_algorithm
 * 
 * To implement custom Node types:
 * ValidMoveCheckable and NeighborModel need to use same type of Node (e.g. Node2D, Node3D or ConnectedNode from pathfinder package or any other type of Object that works the ValidMoveCheckable and NeighborModel such as for example java.awt.Point or javafx.util.Pair).
 * Therefore the following classes need to be created when implementing a new type of Node:
 * -Node
 * -NeighborModel
 * -ValidMoveCheckable
 * 
 * For node types included in the pathfinder package, NeighborModels can be created using Factory methods in Node2D, Node3D or ConnectedNode.
 *  
 * 
 * Last modified 12-jun-2026
 * version: 1.1.0
 * 
 * log:
 * -implemented generics for the node type specified (9-5-2026)
 * -added node3D and 3D neighbor models (10-5-2026)
 * -improved generics to include type matching for neighbormodels and pathtiles (10-5-2026)
 * -change to double instead of int for neighbormodel interface (13-5-2026)
 * -merge node and pathtile (13-5-2026)
 * -connected node neighbormodel and node (13-5-2026)
 * -print metrics (13-5-2026)
 * -options for maximum search duration and print metrics in constructor (16-5-2026)
 * -added neighbormodel in Grid3D without diagonals (12-6-2026)
 * 
 * TODO
 * 
 *  
 */
public final class PathFinder<T> { 
	

	private final ValidMoveCheckable<T> moveChecker; 
	private final NeighborModel<T> neighborModel;
	
	private final boolean SHOW_METRICS;
	private final long MAX_DURATION; //in ms


	/**
	 * 
	 * @param moveChecker
	 * @param neighborModel
	 * @param showMetrics
	 * @param maxDuration maximum duration to find a path. If no path is found within the duration and empty optional will be returned by the findPath method.
	 */
	public PathFinder(ValidMoveCheckable<T> moveChecker, NeighborModel<T> neighborModel, boolean showMetrics, long maxDuration) { 
		if (moveChecker == null) {
			throw new IllegalArgumentException("ValidMoveCheckable cannot be null");
		}
		if (neighborModel == null) {
			throw new IllegalArgumentException("NeighborModel cannot be null");
		}
		SHOW_METRICS = showMetrics;
		MAX_DURATION = maxDuration;
		
		this.moveChecker = moveChecker;
		this.neighborModel = neighborModel;
	}
	
	
	/**
	 * 
	 * @param moveChecker
	 * @param neighborModel
	 */
	public PathFinder(ValidMoveCheckable<T> moveChecker, NeighborModel<T> neighborModel) { 
		this(moveChecker, neighborModel, false, -1);
	}
	
	/**
	 * Implements a default moveChecker that allows all moves (always returns true).
	 * @param neighborModel
	 */
	public PathFinder(NeighborModel<T> neighborModel) {
		this((_) -> true, neighborModel);
	}
	
	
	
	
	
	
	/**
	 * 
	 * @param start The start Node form which pathfinding should start.
	 * @param target The target Node for pathfinding.
	 * @return Future for an Optional that is empty when no path can be found or an Optional containing a list of Node objects representing the parth from the start to the target destination. The start node itself is not included in the path.
	 */
	public Future<Optional<List<T>>> findPathAsync(T start, T target) { 
		FutureTask<Optional<List<T>>> future = new FutureTask<Optional<List<T>>>(() -> findPath(start, target)); 
		Thread.ofVirtual().start(future);
		return future;
	}
	
	
	
	

	/**
	 * 
	 * @param start The start Node form which pathfinding should start.
	 * @param target The target Node for pathfinding.
	 * @return Optional that is empty when no path can be found or an Optional containing a list of Node objects representing the parth from the start to the target destination. The start node itself is not included in the path.
	 */
	public Optional<List<T>> findPath(T start, T target) { 
		if (start == null || target == null) {
			throw new IllegalArgumentException("Start or target Node cannot be null");
		}
		
		//timing
		long startTime = System.currentTimeMillis();
		
		
		/*
		 * Algorithm procedure:
		 * -Create list with processed cells and to search cells.
		 * -For each processed cell, the distance to the start node is calculated, a link to the neighbor connecting it via the shortest path to the start node is tracked and the shortest possible distance to target (direct path) is calculated.
		 * Steps to be taken until destination is found or all cells are evaluated:
		 * 1: cells are sorted based on distance
		 * 2: cell with shortest potential distance is evaluated next.
		 * 3: if selected cell is at destination, return the path using the tracked neighbor connections to find the shortest path back to the start node. otherwise continue
		 * 4: a list of valid neighbor cells are created (eliminating cells that are not accessible or are processed before).
		 * 5: for each neighbor cell, the shortest distance to the start node is updated and the minimum distance to the target is updated.
		 * 6: repeat
		 *
		 */
		
		final PathTile<T> startTile = new PathTile<>(start);
		final PathTile<T> targetTile = new PathTile<>(target);
		final List<PathTile<T>> toSearch = new ArrayList<>(); //stored as list to allow sorting
		final Map<T, PathTile<T>> processed = new ConcurrentHashMap<T, PathTile<T>>(); //stored as map for quick lookup if present
		
		toSearch.add(startTile);
			
		while(!toSearch.isEmpty()) {
			//cancel task if thread is interupted
			if (Thread.interrupted()) {
				System.err.println("Pathfinding task cancelled");
				return Optional.empty();
			}
			if (MAX_DURATION > 0 && System.currentTimeMillis() - startTime > MAX_DURATION) {
				System.err.println("Pathfinding task cancelled. Max duration expired");
				return Optional.empty();
			}
			
			//Get tile to search next
			Collections.sort(toSearch, PathTile::compare);
			PathTile<T> current = toSearch.getFirst();
			
			//check if current equals target, return path if true
			if (current.getNode().equals(targetTile.getNode())) {
				printMetrics(startTime, processed.size(), toSearch.size());
				return createPath(current, startTile);
			}
			
			//Obtain list of all neighbors, filter out all neighbors that cannot be accessed or are already processed.
			List<PathTile<T>> neighbors = getValidNeighbors(current, processed, toSearch, targetTile);
			
			//evaluate all neighbors			
			evaluateNeighbors(neighbors, toSearch, current);
			
			//update processed tiles
			processed.put(current.getNode(), current);
			toSearch.remove(current);
		}
		
		

		printMetrics(startTime, processed.size(), toSearch.size());
		
		//all tiles evaluated but no path found
		return Optional.empty();
	}
	

	
	/**
	 * Obtain list of all neighbors, filter out all neighbors that cannot be accessed or are already processed.
	 * @param current
	 * @param processed
	 * @param toSearch
	 * @param targetTile
	 * @return
	 */
	private List<PathTile<T>> getValidNeighbors(PathTile<T> current, Map<T, PathTile<T>> processed, Collection<PathTile<T>> toSearch, PathTile<T> targetTile) {
		return neighborModel.getNeighbors(current.getNode())
			.stream()
			.filter(neighbor -> moveChecker.isValidMove(neighbor)) 
			.filter(neighbor -> !processed.containsKey(neighbor))
			.map(neighbor -> lookupOrCreatePathTile(neighbor, targetTile, toSearch))
			.toList();
	}
	
	
	private PathTile<T> lookupOrCreatePathTile(T node, PathTile<T> targetTile, Collection<PathTile<T>> toSearch) {	
		for (PathTile<T> tile : toSearch) {
			if (node.equals(tile.getNode())) {
				return tile;
			}
		}
		PathTile<T> tile = new PathTile<>(node);
		tile.setDistanceToGo(neighborModel.getDistance(node, targetTile.getNode()));
		return tile;
	}
	
	
	/**
	 * Evaluate all neighbor tiles and evaluate or update their shortest path to the start node.
	 * @param neighbors
	 * @param toSearch
	 * @param current
	 */
	private void evaluateNeighbors(List<PathTile<T>> neighbors, Collection<PathTile<T>> toSearch, PathTile<T> current) {
		neighbors.stream().forEach(neighbor -> {
			
			boolean inSearch = toSearch.contains(neighbor); //whether neighbor node is already added to search list
			double distanceCovered = current.getDistanceCovered() + neighborModel.getDistanceToNeighbor(current.getNode(), neighbor.getNode()); //distance from start node to neighbor 
			
			//in case node is not yet being searched or if path through current tile is shorter, initialize/update neighbor node
			if (!inSearch || distanceCovered < neighbor.getDistanceCovered()) {
				neighbor.setDistanceCovered(distanceCovered);
				neighbor.setConnection(current);
			} 
			//in case node was not yet in search list, add it to search list
			if (!inSearch) {
				toSearch.add(neighbor);
			}
			
		});
	}
	
	

	
	/**
	 * Calculate path if target node is reached
	 * @param current
	 * @param startTile
	 * @return
	 */
	private Optional<List<T>> createPath(PathTile<T> current, PathTile<T> startTile) { 
		PathTile<T> temp = current;
		List<T> path = new ArrayList<>();
		while (!temp.equals(startTile)) {
			path.add(temp.getNode()); 
			temp = temp.getConnection();
		}
		Collections.reverse(path);
		return Optional.of(path);
	}
	

	

	/**
	 * Prints the path (coordinates of each Node in the path) to the System.out output stream.
	 * @param path
	 */
	public static void printPath(List<?> path) { 
		System.out.println("---Calculated path:---");
		path.forEach(System.out::println); 
		System.out.println("---");
	}
	
	private void printMetrics(long startTime, int processed, int partProcessed) {
		//output metrics
		long endTime = System.currentTimeMillis();
		if (SHOW_METRICS) {
			System.out.println("Time elapsed: " + (endTime - startTime) + " ms.");
			System.out.println("Nodes evaluated: " + processed);
			System.out.println("Nodes partially evaluated: " + partProcessed);
		}
	}

	


}
