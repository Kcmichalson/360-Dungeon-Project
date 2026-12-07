package model;

public class Skeleton extends Monster {
    public Skeleton() {
        super(100, 3, 30, 50, "Skeleton", 80, 30, 50, 0.3F);
    }
    public Skeleton(int hp,
                    int speed,
                    int attackMin,
                    int attackMax,
                    String name,
                    double hitChance,
                    int healMin,
                    int healMax,
                    double healChance) {
        super(hp, speed, attackMin, attackMax, name, hitChance, healMin, healMax, healChance);
    }
}
