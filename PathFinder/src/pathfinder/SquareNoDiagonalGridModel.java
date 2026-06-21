package pathfinder;

import java.util.ArrayList;
import java.util.List;

class SquareNoDiagonalGridModel extends SquareGridModel {
	
	@Override
	public List<Node2D> getNeighbors(Node2D current) {
		//Identify neighbors
		ArrayList<Node2D> neighbors = new ArrayList<>();
		int x = current.x();
		int y = current.y();
		
		neighbors.add(new Node2D(x-1, y));
		neighbors.add(new Node2D(x+1, y));
		neighbors.add(new Node2D(x, y-1));
		neighbors.add(new Node2D(x, y+1));

		return neighbors;	
	}

}
