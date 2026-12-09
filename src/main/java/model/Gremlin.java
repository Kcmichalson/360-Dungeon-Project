package model;

public class Gremlin extends Monster {

    public Gremlin() {
        super(70, 5, 15, 30, "Gremlin", 80, 20,40, 0.4F);
    }
    public Gremlin(int hp,
                   int speed,
                   int attackMin,
                   int attackMax,
                   String name,
                   double hitChance,
                   int healMin,
                   int healMax,
                   double healChance) {
        super(hp, speed, attackMin, attackMax, name, hitChance, healMin,healMax, healChance);
    }
}
