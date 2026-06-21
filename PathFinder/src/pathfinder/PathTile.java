package pathfinder;

import java.io.Serializable;

class PathTile<T> implements Serializable {

	private static final long serialVersionUID = 1L;
	
	private PathTile<T> connection;
	private double distanceCovered, distanceToGo;
	private final T node;
	
	PathTile(T node) {
		this.node = node;
	}
	
	T getNode() {
		return node;
	}
	
	synchronized void setConnection(PathTile<T> connection) {
		this.connection = connection;
	}
	
	synchronized PathTile<T> getConnection() {
		return connection;
	}
	
	synchronized void setDistanceCovered(double distance) {
		distanceCovered = distance;
	}
	
	synchronized double getDistanceCovered() {
		return distanceCovered;
	}
	
	synchronized void setDistanceToGo(double distance) {
		distanceToGo = distance;
	}
	
	synchronized double getDistanceToGo() {
		return distanceToGo;
	}
	
	synchronized double getTotalDistance() {
		return distanceCovered+distanceToGo;
	}
	
	
	static <T> int compare(PathTile<T> tile1, PathTile<T> tile2) {
		if (tile1.getTotalDistance() < tile2.getTotalDistance() || (tile1.getTotalDistance() == tile2.getTotalDistance() && tile1.getDistanceToGo() < tile2.getDistanceToGo())) {
			return -1;
		} else if (tile1.getTotalDistance() == tile2.getTotalDistance() && tile1.getDistanceToGo() == tile2.getDistanceToGo()) {
			return 0;
		} else {
			return 1;
		}
	}
	
	
}
