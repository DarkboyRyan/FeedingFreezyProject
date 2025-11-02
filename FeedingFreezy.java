import tester.*;
import javalib.funworld.*;
import javalib.worldimages.*;
import java.awt.Color;
import java.util.Random;

// Represent the fish class
class Fish {
  Posn pos;
  int size;
  boolean isPlayer;
  Color color;
  double velX;
  double velY;

  Fish(Posn pos, int size, boolean isPlayer, Color color, double velX, double velY) {
    this.pos = pos;
    this.size = size;
    this.isPlayer = isPlayer;
    this.color = color;
    this.velX = velX;
    this.velY = velY;
  }
  /*
   * CLASS TEMPLATE:
   * 
   * FIELDS:
   * ... this.pos ...        -- Posn
   * ... this.size ...       -- int
   * ... this.isPlayer ...   -- boolean
   * ... this.color ...      -- Color
   * ... this.velX ...       -- double
   * ... this.velY ...       -- double
   * 
   * METHODS:
   * ... this.move(int, int) ...                   -- Fish
   * ... this.moveByKey(String, int, int) ...      -- Fish
   * ... this.collidesWith(Fish) ...               -- boolean
   * ... this.canEat(Fish) ...                     -- boolean
   * ... this.grow(Fish) ...                       -- Fish
   * ... this.drawOn(WorldScene) ...               -- WorldScene
   * ... this.randomEnemy(int, int, Random) ...    -- Fish
   *
   * METHODS ON FIELDS:
   * ... this.pos.x ...                            -- int
   * ... this.pos.y ...                            -- int
   */

  //the movement of fish
  Fish move(int w, int h) {
    int newX = (int)((this.pos.x + this.velX + w) % w);
    int newY = (int)((this.pos.y + this.velY + h) % h);

    double newVX = this.velX * 0.95;
    double newVY = this.velY * 0.95;

    return new Fish(new Posn(newX, newY), this.size, this.isPlayer, this.color, newVX, newVY);
  }

  //control the fish by key
  Fish moveByKey(String key) {
    double acc = 1.0 / (this.size / 10.0);
    double dx = this.velX;
    double dy = this.velY;

    if (key.equals("up")) {
      dy = dy - acc;
    }
    else if (key.equals("down")) {
      dy = dy + acc;
    }
    else if (key.equals("left")) {
      dx = dx - acc;
    }
    else if (key.equals("right")) {
      dx = dx + acc;
    }

    return new Fish(this.pos, this.size, true, this.color, dx, dy);
  }

  //draw the background
  WorldScene drawOn(WorldScene scene) {
    WorldImage img = new RectangleImage(this.size, this.size / 2, "solid", this.color);
    return scene.placeImageXY(img, this.pos.x, this.pos.y);
  }

  //check whether the player collide with the enemy fish
  boolean collidesWith(Fish other) {
    int dx = this.pos.x - other.pos.x;
    int dy = this.pos.y - other.pos.y;
    double dist = Math.sqrt(dx * dx + dy * dy);
    return dist < (this.size / 2.0 + other.size / 2.0);
  }

  //check whether the player is bigger than the target fish
  boolean canEat(Fish other) {
    return this.size > other.size;
  }

  //Fish grow by eating enemy fish
  Fish grow(Fish eaten) {
    return new Fish(this.pos, this.size + eaten.size / 4, true, this.color, this.velX, this.velY);
  }

  //generate random enemy
  Fish randomEnemy(int w, int h, Random rand) {
    int size = 10 + rand.nextInt(15);
    int y = rand.nextInt(h);
    int speed = 2 + rand.nextInt(3);
    int dir;
    if (rand.nextBoolean()) {
      dir = 1;
    } else {
      dir = -1;
    }

    int x;
    if (dir == 1) {
      x = 0;
    } else {
      x = w;
    }
    Color randomColor = new Color(rand.nextInt(255), rand.nextInt(255), rand.nextInt(255));
    return new Fish(new Posn(x, y), size, false, randomColor, dir * speed, 0);
  }
}

// Represent the List of fish
interface ILoFish {
  //draw the background
  WorldScene draw(WorldScene s);

  //move all the fishes
  ILoFish moveAll(int w, int h);

  //remove the fish that been eaten
  ILoFish removeEaten(Fish player);

  //to check whether the enemy is being eaten
  boolean isEaten(Fish player);

  //to check if the player is bigger than the target fish
  boolean anyBiggerThan(Fish player);

  //finds and returns the first fish in the list that the given player fish can eat
  Fish getFirstEdible(Fish player);
}

//represent the empty list
class MtLoFish implements ILoFish {

  //draw the background
  public WorldScene draw(WorldScene s) { 
    return s;
  }


  //move all the fishes
  public ILoFish moveAll(int w, int h) {
    return this; 
  }

  //remove the fish that been eaten
  public ILoFish removeEaten(Fish p) { 
    return this;
  }

  //to check whether the enemy is being eaten
  public boolean isEaten(Fish p) {
    return false; 
  }

  //to check if the player is bigger than the target fish
  public boolean anyBiggerThan(Fish p) { 
    return false; 
  }

  //finds and returns the first fish in the list that the given player fish can eat
  public Fish getFirstEdible(Fish p) { 
    return null; 
  }
}

//Represent the list of Fish
class ConsLoFish implements ILoFish {
  Fish first;
  ILoFish rest;

  ConsLoFish(Fish first, ILoFish rest) {
    this.first = first;
    this.rest = rest;
  }
  /*
   * CLASS TEMPLATE:
   * 
   * FIELDS:
   * ... this.first ...                            -- Fish
   * ... this.rest ...                             -- ILoFish
   * 
   * METHODS:
   * ... this.draw(WorldScene) ...                 -- WorldScene
   * ... this.moveAll(int, int) ...                -- ILoFish
   * ... this.removeEaten(Fish) ...                -- ILoFish
   * ... this.isEaten(Fish) ...                    -- boolean
   * ... this.anyBiggerThan(Fish) ...              -- boolean
   * ... this.getFirstEdible(Fish) ...             -- Fish
   * 
   * METHODS ON FIELDS:
   * ... this.first.move(...) ...                  -- Fish
   * ... this.rest.draw(...) ...                   -- WorldScene
   * ... etc.
   */


  //draw the background  
  public WorldScene draw(WorldScene s) {
    return this.rest.draw(this.first.drawOn(s));
  }

  //move all the fishes
  public ILoFish moveAll(int w, int h) {
    return new ConsLoFish(this.first.move(w, h), this.rest.moveAll(w, h));
  }

  //remove the fish that been eaten
  public ILoFish removeEaten(Fish p) {
    if (p.collidesWith(this.first) && p.canEat(this.first)) {
      return this.rest.removeEaten(p);
    }
    return new ConsLoFish(this.first, this.rest.removeEaten(p));
  }

  //to check whether the enemy is being eaten
  public boolean isEaten(Fish p) {
    return (this.first.collidesWith(p) && this.first.size > p.size) || this.rest.isEaten(p);
  }

  //to check if the player is bigger than the target fish
  public boolean anyBiggerThan(Fish p) {
    return this.first.size > p.size || this.rest.anyBiggerThan(p);
  }

  //finds and returns the first fish in the list that the given player fish can eat
  public Fish getFirstEdible(Fish p) {
    if (p.collidesWith(this.first) && p.canEat(this.first)) {
      return this.first;
    }
    return this.rest.getFirstEdible(p);
  }
}

// Represent the snack class
class Snack {
  Posn pos;
  String type;

  Snack(Posn pos, String type) {
    this.pos = pos;
    this.type = type;
  }
  /*
   * CLASS TEMPLATE:
   * 
   * FIELDS:
   * ... this.pos ...                              -- Posn
   * ... this.type ...                             -- String
   * ... this.duration ...                         -- int
   * 
   * METHODS:
   * ... this.drawOn(WorldScene) ...               -- WorldScene
   * ... this.collides(Fish) ...                   -- boolean
   */


  //draw on the background
  WorldScene drawOn(WorldScene s) {
    WorldImage img;

    if (this.type.equals("size")) {
      img = new RectangleImage(10, 5, "solid", Color.MAGENTA);
    } else {
      img = new CircleImage(8, "solid", Color.ORANGE);
    }

    return s.placeImageXY(img, this.pos.x, this.pos.y);
  }

  //to check whether it collide with the player
  boolean collides(Fish f) {
    int dx = this.pos.x - f.pos.x;
    int dy = this.pos.y - f.pos.y;
    double dist = Math.sqrt(dx * dx + dy * dy);
    return dist < (f.size / 2.0 + 8);
  }
}

//Represent the list of snack
interface ILoSnack {
  //draw the snack
  WorldScene draw(WorldScene s);

  //remove the snack while collide
  ILoSnack removeCollided(Fish f);

  //finds and returns the first fish in the list that the given player fish can eat
  Snack getFirst(Fish f);
}

//Represent the empty list of snack
class MtLoSnack implements ILoSnack {

  //draw the snack
  public WorldScene draw(WorldScene s) { 
    return s; 
  }

  //remove the snack while collide
  public ILoSnack removeCollided(Fish f) {
    return this; 
  }

  //finds and returns the first fish in the list that the given player fish can eat
  public Snack getFirst(Fish f) {
    return null;
  }
}


//Represent the list of snack
class ConsLoSnack implements ILoSnack {
  Snack first;
  ILoSnack rest;

  ConsLoSnack(Snack first, ILoSnack rest) {
    this.first = first;
    this.rest = rest;
  }
  /*
   * CLASS TEMPLATE:
   * 
   * FIELDS:
   * ... this.first ...                            -- Snack
   * ... this.rest ...                             -- ILoSnack
   * 
   * METHODS:
   * ... this.draw(WorldScene) ...                 -- WorldScene
   * ... this.removeCollided(Fish) ...             -- ILoSnack
   * ... this.containsCollided(Fish) ...           -- boolean
   * ... this.getFirst(Fish) ...                   -- Snack
   * 
   * METHODS FOR FIELDS:
   * ... this.first.drawOn(WorldScene) ...         -- WorldScene
   * ... this.first.collides(Fish) ...             -- boolean
   * ... this.rest.draw(WorldScene) ...            -- WorldScene
   * ... this.rest.removeCollided(Fish) ...        -- ILoSnack
   * ... this.rest.containsCollided(Fish) ...      -- boolean
   * ... this.rest.getFirst(Fish) ...              -- Snack
   */


  //draw the snack
  public WorldScene draw(WorldScene s) {
    return this.rest.draw(this.first.drawOn(s));
  }

  //remove the snack while collide
  public ILoSnack removeCollided(Fish f) {
    if (this.first.collides(f)) {
      return this.rest.removeCollided(f);
    }
    return new ConsLoSnack(this.first, this.rest.removeCollided(f));
  }

  //finds and returns the first fish in the list that the given player fish can eat
  public Snack getFirst(Fish f) {
    if (this.first.collides(f)) {
      return this.first;
    }
    return this.rest.getFirst(f);
  }
}

// Represent the world in bigbang
class FeedingFreezyWorld extends World {
  Fish player;
  ILoFish enemies;
  Random rand;
  int tick;
  int score;
  int lives;
  ILoSnack snacks;

  FeedingFreezyWorld() {
    Random r = new Random(0);
    ILoFish enemies = new ConsLoFish(
        new Fish(new Posn(800, 100), 25, false, Color.RED, -3, 0),
        new ConsLoFish(
            new Fish(new Posn(800, 300), 30, false, Color.MAGENTA, -2, 0),
            new MtLoFish()));
    this.player = new Fish(new Posn(100, 300), 20, true, Color.BLUE, 0, 0);
    this.enemies = enemies;
    this.rand = r;
    this.tick = 0;
    this.score = 0;
    this.lives = 3;
    this.snacks = new MtLoSnack();
  }


  FeedingFreezyWorld(Fish p, ILoFish e, Random r, int tick, int score, int lives, ILoSnack s) {
    this.player = p;
    this.enemies = e;
    this.rand = r;
    this.tick = tick;
    this.score = score;
    this.lives = lives;
    this.snacks = s;
  }
  /*
   * CLASS TEMPLATE:
   * 
   * FIELDS:
   * ... this.player ...                           -- Fish
   * ... this.enemies ...                          -- ILoFish
   * ... this.rand ...                             -- Random
   * ... this.tick ...                             -- int
   * ... this.score ...                            -- int
   * ... this.lives ...                            -- int
   * ... this.speedBoost ...                       -- int
   * ... this.dx ...                               -- int
   * ... this.dy ...                               -- int
   * ... this.snacks ...                           -- ILoSnack
   * 
   * METHODS:
   * ... this.makeScene() ...                      -- WorldScene
   * ... this.onKeyEvent(String) ...               -- World
   * ... this.onTick() ...                         -- World
   * 
   * METHODS ON FIELDS:
   * ... this.player.move(...) ...                 -- Fish
   * ... this.enemies.moveAll(...) ...             -- ILoFish
   * ... this.snacks.draw(...) ...                 -- WorldScene
   */



  //draw the background
  public WorldScene makeScene() {
    WorldScene s = new WorldScene(800, 600);
    s = this.enemies.draw(s);
    s = this.snacks.draw(s);
    s = this.player.drawOn(s);

    String hud = "Score: " + this.score + "  Lives: "
        + this.lives + "  Time: " + (this.tick / 20) + "s";
    return s.placeImageXY(new TextImage(hud, 16, Color.BLACK), 150, 20);
  }

  //to check the movement key
  public World onKeyEvent(String key) {
    return new FeedingFreezyWorld(this.player.moveByKey(key), this.enemies, this.rand,
        this.tick, this.score, this.lives, this.snacks);
  }

  //move the fish on the sceen, add enemy fish per second
  public World onTick() {
    Fish movedPlayer = this.player.move(800, 600);

    Snack snack = this.snacks.getFirst(movedPlayer);
    int newSize = movedPlayer.size;
    if (snack != null) {
      if (snack.type.equals("size")) {
        newSize += 5;
      }
    }
    Fish finalPlayer = new Fish(movedPlayer.pos, newSize, true, movedPlayer.color,
        movedPlayer.velX, movedPlayer.velY);
    ILoSnack remainingSnacks = this.snacks.removeCollided(finalPlayer);

    ILoFish movedEnemies = this.enemies.moveAll(800, 600);
    if (this.tick % 30 == 0) {
      Fish newEnemy = finalPlayer.randomEnemy(800, 600, this.rand);
      movedEnemies = new ConsLoFish(newEnemy, movedEnemies);
    }

    if (this.tick % 100 == 0) {
      Posn pos = new Posn(this.rand.nextInt(800), this.rand.nextInt(600));
      String type;

      if (this.rand.nextBoolean()) {
        type = "size";
      } else {
        type = "speed";
      }

      Snack newSnack = new Snack(pos, type);
      remainingSnacks = new ConsLoSnack(newSnack, remainingSnacks);
    }

    if (movedEnemies.isEaten(finalPlayer)) {
      if (this.lives > 1) {
        return new FeedingFreezyWorld(new Fish(new Posn(100, 300), 20, true, Color.BLUE, 0, 0),
            movedEnemies, this.rand, this.tick + 1,
            this.score, this.lives - 1, remainingSnacks);
      } else {
        return new EndFreezyWorld(finalPlayer, movedEnemies, false, this.score);
      }
    }

    Fish edible = movedEnemies.getFirstEdible(finalPlayer);
    Fish grown;
    int addedScore;

    if (edible != null) {
      grown = finalPlayer.grow(edible);
      addedScore = edible.size;
    } else {
      grown = finalPlayer;
      addedScore = 0;
    }

    ILoFish remaining = movedEnemies.removeEaten(finalPlayer);

    if (remaining != new MtLoFish() && !remaining.anyBiggerThan(grown)) {
      return new EndFreezyWorld(grown, remaining, true, this.score + addedScore);
    }

    return new FeedingFreezyWorld(grown, remaining, this.rand, this.tick + 1,
        this.score + addedScore, this.lives, remainingSnacks);
  }
}

// Represent the result page
class EndFreezyWorld extends World {
  Fish player;
  ILoFish enemies;
  boolean win;
  int score;

  EndFreezyWorld(Fish p, ILoFish e, boolean win, int score) {
    this.player = p;
    this.enemies = e;
    this.win = win;
    this.score = score;
  }

  //draw the gameover page and winning page
  public WorldScene makeScene() {
    WorldScene s = new WorldScene(800, 600);
    s = this.enemies.draw(this.player.drawOn(s));
    String msg;
    Color color;

    if (this.win) {
      msg = "You Win!";
      color = Color.GREEN;
    } else {
      msg = "Game Over!";
      color = Color.RED;
    }

    s = s.placeImageXY(new TextImage(msg, 40, color), 400, 300);
    s = s.placeImageXY(new TextImage("Final Score: " + this.score, 20, Color.BLACK), 400, 340);
    return s;
  }
}

// The exmaple classes
class ExamplesFreezy {

  Fish p1 = new Fish(new Posn(100, 100), 20, true, Color.BLUE, 0, 0);
  Fish small = new Fish(new Posn(105, 100), 10, false, Color.RED, 0, 0);
  Fish big = new Fish(new Posn(105, 100), 40, false, Color.RED, 0, 0);
  Fish far = new Fish(new Posn(300, 300), 10, false, Color.RED, 0, 0);

  ILoFish empty = new MtLoFish();
  ILoFish one = new ConsLoFish(small, empty);
  ILoFish many = new ConsLoFish(big, one);

  // Test the canEat method
  boolean testCanEat(Tester t) {
    return t.checkExpect(p1.canEat(small), true)
        && t.checkExpect(p1.canEat(big), false)
        && t.checkExpect(big.canEat(small), true);
  }

  // test the collideswith method
  boolean testCollidesWith(Tester t) {
    return t.checkExpect(p1.collidesWith(small), true)
        && t.checkExpect(p1.collidesWith(far), false)
        && t.checkExpect(big.collidesWith(p1), true);
  }

  // test the grow method
  boolean testGrow(Tester t) {
    return t.checkExpect(p1.grow(small).size, 22)
        && t.checkExpect(p1.grow(big).size, 30)
        && t.checkExpect(p1.grow(p1).size, 25);
  }

  // test the move method
  boolean testMoveFish(Tester t) {
    Fish movingLeft = new Fish(new Posn(5, 100), 20, false, Color.RED, -10, 0);
    Fish moved = movingLeft.move(800, 600);
    return t.checkExpect(moved.pos.x, 795)
        && t.checkExpect(moved.pos.y, 100)
        && t.checkExpect(p1.move(800, 600), p1);  
  }

  // test the remove eaten method
  boolean testRemoveEaten(Tester t) {
    return t.checkExpect(one.removeEaten(p1), new MtLoFish())
        && t.checkExpect(many.removeEaten(p1), new ConsLoFish(big, new MtLoFish()))
        && t.checkExpect(empty.removeEaten(p1), new MtLoFish());
  }

  // test the isEaten method
  boolean testIsEaten(Tester t) {
    return t.checkExpect(one.isEaten(p1), false)
        && t.checkExpect(many.isEaten(p1), true)
        && t.checkExpect(empty.isEaten(p1), false);
  }

  // test the anybigger method
  boolean testAnyBiggerThan(Tester t) {
    return t.checkExpect(one.anyBiggerThan(p1), false)
        && t.checkExpect(many.anyBiggerThan(p1), true)
        && t.checkExpect(empty.anyBiggerThan(p1), false);
  }

  // test the getfirstEdible method
  boolean testGetFirstEdible(Tester t) {
    return t.checkExpect(one.getFirstEdible(p1), small)
        && t.checkExpect(many.getFirstEdible(p1), small)
        && t.checkExpect(empty.getFirstEdible(p1), null);
  }

  // run the game
  boolean testBigBang(Tester t) {
    return new FeedingFreezyWorld().bigBang(800, 600, 0.05);
  }
}

