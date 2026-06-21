package pathfinder;

import java.util.Collection;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ConnectedNode {
	
	private final double x, y;
	private final Map<ConnectedNode, ConnectedNodeDistance> neighbors;
	
	public ConnectedNode(double x, double y) {
		this.x = x;
		this.y = y;
		neighbors = new ConcurrentHashMap<>();
	}
	
	public double x() {
		return x;
	}
	
	public double y() {
		return y;
	}
	
	void addNeighbor(ConnectedNode node, ConnectedNodeDistance distance) {
		neighbors.put(node, distance);
	}
	
	Collection<ConnectedNode> getNeighbors() {
		return neighbors.keySet();
	}
	
	ConnectedNodeDistance distanceTo(ConnectedNode node) {
		ConnectedNodeDistance dist = neighbors.get(node);
		if (dist == null) throw new IllegalStateException("Neighbor does not exist");
		return dist;
	}
	
	
	public static NeighborModel<ConnectedNode> createNeighborModel() {
		return new ConnectedNodeNeighborModel();
	}


}

record ConnectedNodeDistance(double distance) {
	
}
