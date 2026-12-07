
package diningphilosophers;

import java.util.Random;
import java.util.logging.Level;
import java.util.logging.Logger;

public class Philosopher extends Thread {

    private final static int delai = 1000;

    private final ChopStick myLeftStick;
    private final ChopStick myRightStick;

    private volatile boolean running = true;

    public Philosopher(String name, ChopStick left, ChopStick right) {
        super(name);
        myLeftStick = left;
        myRightStick = right;
    }

    private void think() throws InterruptedException {
        System.out.println("M." + getName() + " pense...");
        sleep(delai + new Random().nextInt(delai + 1));
        System.out.println("M." + getName() + " arrête de penser");
    }

    private void eat() throws InterruptedException {
        System.out.println("M." + getName() + " mange...");
        sleep(delai + new Random().nextInt(delai + 1));
        System.out.println("M." + getName() + " arrête de manger");
    }

    @Override
    public void run() {

        // Tous les philosophes prennent les baguettes
        // dans le même ordre : numéro le plus petit d'abord.

        ChopStick firstStick;
        ChopStick secondStick;

        if (myLeftStick.getNumber() < myRightStick.getNumber()) {
            firstStick = myLeftStick;
            secondStick = myRightStick;
        } else {
            firstStick = myRightStick;
            secondStick = myLeftStick;
        }

        while (running) {

            boolean firstTaken = false;
            boolean secondTaken = false;

            try {
                // Phase 1 : acquisition des deux baguettes
                think();

                firstStick.take();
                firstTaken = true;

                secondStick.take();
                secondTaken = true;

                // Le philosophe possède les deux baguettes
                eat();

            } catch (InterruptedException ex) {

                running = false;

                Logger.getLogger("Table").log(
                    Level.INFO,
                    "{0} Interrupted",
                    getName()
                );

            } finally {

                // Phase 2 : libération des baguettes

                if (secondTaken) {
                    secondStick.release();
                }

                if (firstTaken) {
                    firstStick.release();
                }
            }
        }
    }

    // Arrêter le philosophe
    public void leaveTable() {
        running = false;
        interrupt();
    }
}
