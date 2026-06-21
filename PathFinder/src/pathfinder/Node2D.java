package pathfinder;

public final record Node2D(int x, int y) {

	
	public enum NeighborModels {
		SQUARE,
		SQUARE_NO_DIAGONAL,
		HEXAGONAL,
	}
	
	public static NeighborModel<Node2D> createNeighborModel(NeighborModels model) {
		
		return switch(model) {
		case SQUARE -> new SquareGridModel();
		case SQUARE_NO_DIAGONAL -> new SquareNoDiagonalGridModel();
		case HEXAGONAL -> new HexGridModel();
		};
	}
	
	public static NeighborModel<Node2D> createDefaultNeighborModel() {
		return new SquareGridModel();
	}


}
