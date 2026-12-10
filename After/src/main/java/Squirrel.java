import java.util.List;
import java.util.Optional;
import processing.core.PImage;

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
        int horiz = Integer.signum(destPos.x - getPosition().x);
        Point newPos = new Point(getPosition().x + horiz, getPosition().y);
        if (horiz == 0 || world.isOccupied(newPos)) {
            int vert = Integer.signum(destPos.y - getPosition().y);

            newPos = new Point(getPosition().x, getPosition().y + vert);
            if (vert == 0 || world.isOccupied(newPos)) {
                newPos = getPosition();
            }
        }
        return newPos;
    }
}
