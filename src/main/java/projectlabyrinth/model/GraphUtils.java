package projectlabyrinth.model;

import java.util.ArrayList;
import java.util.ArrayDeque;

public final class GraphUtils {
    
    
    
    public static ArrayList<Point> edgePositions(int[][] mazeTiles)
    {
        ArrayList<Point> edgePositions = new ArrayList<>();
        for(int i = 0; i < mazeTiles.length; ++i)
        {
            for(int j = 0; j < mazeTiles[0].length; ++j)
            {
                if(i==0 || i==mazeTiles.length-1 || j==0 || j==mazeTiles[0].length-1)
                {
                    edgePositions.add(new Point(i,j));
                }
            }
        }
        return edgePositions;
    }
    
        
    public static Point getNextPointInDir(Point point, Direction dir)
    {
        return new Point(point.x() + dir.getDx(), point.y() + dir.getDy());
    }
    
    //két pont közti irány (ha egy sorban vagy egy oszlopban vannak)
    public static Direction directionTo (Point from, Point to) 
    {
        if (from.x() == to.x()) 
        {
            if (to.y() < from.y()) return Direction.NORTH;
            if (to.y() > from.y()) return Direction.SOUTH;
        }
        
        if (from.y() == to.y()) 
        {
            if (to.x() < from.x()) return Direction.WEST;
            if (to.x() > from.x()) return Direction.EAST;
        }
        
        return null;
}
    
    //vissza adja azokat az irányokat amerre lehet menni egy adott pontból
    public static ArrayList<Direction> openDirections(Point point, int pointValue)
    {
        ArrayList<Direction> directions = new ArrayList<>();
        for(Direction dir : Direction.values())
            {
                if((dir.getWallBit() & pointValue) == 0)
                {
                    directions.add(dir);
                }
            }
        return directions;
    }
    
    public static ArrayList<Neighbour> openNeighbours(Point point, ArrayList<Direction> directions)
    {
        ArrayList<Neighbour> openNeighbours = new ArrayList<>();
        for(Direction dir: directions)
        {
            Point neighbour = getNextPointInDir(point, dir);
            openNeighbours.add(new Neighbour(neighbour.x(), neighbour.y(), dir));
        }
        
        return openNeighbours;
    }
     
    public static ArrayList<Direction> closedDirections(Point point, int pointValue, int mazeWidth, int mazeHeight)
    {
        ArrayList<Direction> directions = new ArrayList<>();
        for(Direction dir : Direction.values())
            {
                if((dir.getWallBit() & pointValue) != 0)
                {
                    Point nextPoint = getNextPointInDir(point, dir);
                    if(!(nextPoint.x() >= mazeWidth || nextPoint.x() < 0 || nextPoint.y() >= mazeHeight || nextPoint.y() < 0))
                    {
                        directions.add(dir);
                    }
                }
            }
        return directions;
    }
    
    //kiszámoljuk a kulcsok súlypontját, amihez a legtávolabbi külső pont lesz az exit
    public static Point calculateCentroid(ArrayList<Point> points)
    {
        int xSum = 0;
        int ySum = 0;
        for(Point point : points)
        {
            xSum += point.x();
            ySum += point.y();
        }
        
        return new Point(xSum/points.size(), ySum/points.size());
    }
    
    
    public static int closestDist(Point from, Point to, int[][] mazeTiles)
    {
        if (from.equals(to)) 
        {
           return 0;
        }
        // a bfs során kigyűjtött parentek
        Point[][] parents = new Point[mazeTiles.length][mazeTiles[0].length];
        ArrayDeque<Point> points = new ArrayDeque<Point>();
        
        Point currentPoint = from;
        points.add(currentPoint);
        //parents from(a kezdő elemünk) elemét önmagára állítjuk így a ciklus nem fog a null érték miatt a végtelenségig futni
        parents[from.x()][from.y()] = from;
        
        while(!points.isEmpty())
        {
            currentPoint = points.poll();
            ArrayList<Neighbour> openNeighbours = openNeighbours(currentPoint, openDirections(currentPoint, mazeTiles[currentPoint.x()][currentPoint.y()]));
            for(Neighbour neighbour : openNeighbours)
            {
                if(parents[neighbour.x()][neighbour.y()] == null)
                {
                    points.add(new Point(neighbour.x(), neighbour.y()));
                    parents[neighbour.x()][neighbour.y()] = new Point(currentPoint.x(), currentPoint.y());
                    if(neighbour.x() == to.x() && neighbour.y() == to.y())
                    {
                        int dist = calculateDistance(parents, from, to);
                        return dist;
                    }
                }
            }
        }       
        return -1;
    }
    
    //vissza lépkedek a keresett ponttól a parent tömb alapján
    private static int calculateDistance(Point[][] parents, Point from, Point to)
    {
        int dist = 0;
        Point currentPoint = to;
        while(!currentPoint.equals(from))
        {
            currentPoint = parents[currentPoint.x()][currentPoint.y()];
            dist += 1;
        }
        return dist;
    }
}
