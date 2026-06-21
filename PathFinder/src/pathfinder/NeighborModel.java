package pathfinder;

import java.util.List;

public interface NeighborModel<T> {
	
	double getDistance(T a, T b);
	
	List<T> getNeighbors(T tile);
	
	double getDistanceToNeighbor(T current, T neighbor);


}
