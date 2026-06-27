# Pathfinder

Implementation of (A* algorithm) for finding the shortest path between 2 points. Different node objects can be used. For example for 2D or 3D grid systems. Different neighbor models can be used. Custom node objects and neighbor models can also be added.

## Code examples
Code can be called as:
```
PathFinder<Node2D> pathFinder = new PathFinder<>((_) -> true, Node2D.createDefaultNeighborModel());
Node2D start = new Node2D(0,0);
Node2D target = new Node2D(3,3);
pathFinder.findPath(start, target).ifPresentOrElse(
        PathFinder::printPath, 
        () -> System.out.println("No path found")
    );
```
Any object can be used as a node. A function needs to be provided that accepts an object of the node class and returns a boolean whether or not the move is valid.

