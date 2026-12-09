package model;

public class Ogre extends Monster {

    public Ogre(){
        super(200, 2, 30, 60, "Ogre", 60, 30, 60, 0.1F);
    }

    public Ogre(int hp,
                int speed,
                int attackMin,
                int attackMax,
                String name,
                double hitChance,
                int healMin,
                int healMax,
                double healChance) {

        super(hp, speed, attackMin, attackMax, name,
                hitChance, healMin, healMax, healChance);
    }
}

