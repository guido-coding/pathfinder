package pathfinder;

public final record Node3D(int x, int y, int z) {
	
	public enum NeighborModels {
		NO_DIAGONAL,
		ALL,
	}
	
	public static NeighborModel<Node3D> createNeighborModel() {
		return new CubeGridModel();
	}
	
	public static NeighborModel<Node3D> createNeighborModel(NeighborModels model) {
		return switch(model) {
		case NO_DIAGONAL -> new CubeGridModelNoDiagonal();
		case ALL -> new CubeGridModel();
		};
	}



}
