package pathfinder;

import java.util.ArrayList;
import java.util.List;

class HexGridModel implements NeighborModel<Node2D> {

	@Override
	public double getDistance(Node2D a, Node2D b) {
		int deltaX = Math.abs(a.x()-b.x());
		int deltaY = Math.abs(a.y()-b.y());
		if (deltaX < deltaY) {
			return deltaX*10 + (deltaY-deltaX)*10;
		} else {
			return deltaY*10 + (deltaX-deltaY)*10;
		}
	}

	@Override
	public List<Node2D> getNeighbors(Node2D current) {
		//Identify neighbors
		ArrayList<Node2D> neighbors = new ArrayList<>();
		int x = current.x();
		int y = current.y();
		for (int i=-1; i<=1;i++) {
			for (int j=-1; j<=1;j++) {
				if (i==0 && j==0) {
					continue;
				}
				if (current.y()%2 == 1) {
					if (j != 0 && i == -1) {
						continue;
					}
				} else {
					if ( j != 0 && i == 1) {
						continue;
					}
				}
				int xNeighbor = x+i;
				int yNeighbor = y+j;
				Node2D neighbor = new Node2D(xNeighbor, yNeighbor);
				neighbors.add(neighbor);
			}
		}
		return neighbors;	
	}
	
	@Override
	public double getDistanceToNeighbor(Node2D current, Node2D neighbor) {
		return 10;
	}

	


	
}
