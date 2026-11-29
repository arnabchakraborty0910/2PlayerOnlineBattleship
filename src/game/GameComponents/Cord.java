package game.GameComponents;

/*
 * This is the coordinates class
 * This is used because it stores a row, col, and a boolean for hit
 * This makes it so that I dont have to make 3 variables every time I want to store a coordinate
 *
 */
public class Cord {
    public int row;
    public int col;
    public boolean hit;

    public Cord(int row, int col) {
        this.row = row;
        this.col = col;
        this.hit = false;
    }
}