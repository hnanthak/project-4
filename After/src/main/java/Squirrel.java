import java.util.List;
import java.util.Optional;
import processing.core.PImage;
import java.util.Queue;
import java.util.LinkedList;
import java.util.Map;
import java.util.HashMap;

public class Squirrel extends Movable {
    public Squirrel(String id, Point position, List<PImage> images, double actionPeriod, double animationPeriod) {
        super(id, position, images, actionPeriod, animationPeriod);
        for(PImage image : images) {
            image.resize(80, 80);
        }
    }

    //looks for the nearest tree for the squirrel to run to
    @Override
    public void executeActivity(WorldModel world, ImageStore imageStore, EventScheduler scheduler) {
        Optional<Entity> target = world.findNearest(
                getPosition(), List.of(Tree.class));
        if (target.isPresent()) {
            moveTo(world, target.get(), scheduler);
        }
        scheduler.scheduleEvent(this, new Activity(this, world, imageStore), getActionPeriod());
    }

    @Override
    public boolean moveTo(WorldModel world, Entity target, EventScheduler scheduler) {
        if (getPosition().adjacent(target.getPosition())) {
            Tree tree = (Tree) target;
            if (tree.getHealth() > 0) {
                tree.decreaseHealth();
                if (tree.getHealth() == 0) {
                    world.increaseScore();
                }
            }
            return true;
        } else {
            Point nextPos = nextPosition(world, target.getPosition());
            if (!getPosition().equals(nextPos)) {
                world.moveEntity(scheduler, this, nextPos);
            }
            return false;
        }
    }

    @Override
    public Point nextPosition(WorldModel world, Point destPos) {
        Point start = getPosition();
        Queue<Point> queue = new LinkedList<>();
        Map<Point, Point> previous = new HashMap<>();
        queue.add(start);
        previous.put(start, null);
        while(!queue.isEmpty()) {
            Point current = queue.poll();
            if(current.adjacent(destPos)) {
                while(previous.get(current) != null && !previous.get(current).equals(start)) {                    current = previous.get(current);
                }
                return current;
            }
            for(Point p : List.of(
                    new Point(current.x+1, current.y),
                    new Point(current.x-1, current.y),
                    new Point(current.x, current.y+1),
                    new Point(current.x, current.y-1))) {
                if(world.withinBounds(p) && !world.isOccupied(p) && !previous.containsKey(p)) {
                    queue.add(p);
                    previous.put(p, current);
                }
            }
        }
        return start;
    }
}
