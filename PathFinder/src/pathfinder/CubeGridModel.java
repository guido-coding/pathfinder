package pathfinder;

import java.util.ArrayList;
import java.util.List;


class CubeGridModel implements NeighborModel<Node3D> {

	@Override
	public double getDistance(Node3D a, Node3D b) {	
		int deltaX = a.x() - b.x();
		int deltaY = a.y() - b.y();
		int deltaZ = a.z() - b.z();
		
		return Math.sqrt(deltaX*deltaX + deltaY*deltaY + deltaZ*deltaZ);
	}

	@Override
	public List<Node3D> getNeighbors(Node3D tile) {
		
		//Identify neighbors
		ArrayList<Node3D> neighbors = new ArrayList<>();
		int x = tile.x();
		int y = tile.y();
		int z = tile.z();
		
		for (int i=-1; i<=1;i++) {
			for (int j=-1; j<=1;j++) {
				for (int k=-1; k<=1; k++) {					
					if (i==0 && j==0 && k==0) {
						continue;
					}
					int xNeighbor = x+i;
					int yNeighbor = y+j;
					int zNeighbor = z+k;
					Node3D neighbor = new Node3D(xNeighbor, yNeighbor, zNeighbor);
					neighbors.add(neighbor);
				}
			}
		}
		return neighbors;	
	}

	@Override
	public double getDistanceToNeighbor(Node3D current, Node3D neighbor) {
		return getDistance(current, neighbor);
	}
	

}

class CubeGridModelNoDiagonal implements NeighborModel<Node3D> {
	
	@Override
	public double getDistance(Node3D a, Node3D b) {	
		int deltaX = a.x() - b.x();
		int deltaY = a.y() - b.y();
		int deltaZ = a.z() - b.z();
		
		return Math.abs(deltaX) + Math.abs(deltaY) + Math.abs(deltaZ);
	}
	
	@Override
	public List<Node3D> getNeighbors(Node3D tile) {
		
		//Identify neighbors
		ArrayList<Node3D> neighbors = new ArrayList<>();
		int x = tile.x();
		int y = tile.y();
		int z = tile.z();
		
		neighbors.add(new Node3D(x-1, y, z));
		neighbors.add(new Node3D(x, y-1, z));
		neighbors.add(new Node3D(x+1, y, z));
		neighbors.add(new Node3D(x, y+1, z));
		neighbors.add(new Node3D(x, y, z-1));	
		neighbors.add(new Node3D(x, y, z+1));	
		
		//System.out.println(neighbors.size());
		return neighbors;	
	}

	@Override
	public double getDistanceToNeighbor(Node3D current, Node3D neighbor) {
		return getDistance(current, neighbor);
	}
	
}
