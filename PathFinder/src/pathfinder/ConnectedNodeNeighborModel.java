package pathfinder;

import java.util.List;

class ConnectedNodeNeighborModel implements NeighborModel<ConnectedNode> {

	@Override
	public double getDistance(ConnectedNode node1, ConnectedNode node2) {
		double deltaX = node2.x() - node1.x();
		double deltaY = node2.y() - node1.y();
		
		return Math.sqrt(deltaX*deltaX + deltaY*deltaY);
	}

	@Override
	public List<ConnectedNode> getNeighbors(ConnectedNode node) {
		return node.getNeighbors().stream().toList();
	}

	@Override
	public double getDistanceToNeighbor(ConnectedNode current, ConnectedNode neighbor) {
		return current.distanceTo(neighbor).distance();
	}


}
