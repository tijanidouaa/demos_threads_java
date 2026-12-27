// Demo 2 : les six etats d'un thread
public class CycleDeVieThread {

    private static final Object verrou = new Object();
    private static boolean signal = false;

    public static void main(String[] args) throws InterruptedException {

        Thread t = new Thread(() -> {
            afficher(Thread.currentThread(), "il execute run()");

            synchronized (verrou) {          // BLOCKED : main detient le verrou
                while (!signal) {
                    try {
                        verrou.wait();       // WAITING : libere le verrou et attend
                    } catch (InterruptedException e) {
                        return;
                    }
                }
            }

            afficher(Thread.currentThread(), "il a repris le verrou");

            try {
                Thread.sleep(2000);          // TIMED_WAITING
            } catch (InterruptedException e) {
                return;
            }
        }, "Worker");

        afficher(t, "cree, pas encore demarre");

        synchronized (verrou) {
            System.out.println("\n> main prend le verrou puis appelle start()");
            t.start();
            attendreEtat(t, Thread.State.BLOCKED);
            afficher(t, "il attend le verrou detenu par main");
            System.out.println("\n> main libere le verrou");
        }

        attendreEtat(t, Thread.State.WAITING);
        afficher(t, "il a appele wait()");

        synchronized (verrou) {
            System.out.println("\n> main appelle notify()");
            signal = true;
            verrou.notify();
            attendreEtat(t, Thread.State.BLOCKED);
            afficher(t, "reveille, mais main detient encore le verrou");
            System.out.println("\n> main libere le verrou");
        }

        attendreEtat(t, Thread.State.TIMED_WAITING);
        afficher(t, "il a appele sleep(2000)");

        t.join();
        afficher(t, "run() est termine");
    }

    static void afficher(Thread t, String explication) {
        System.out.printf("%-14s <- %s%n", t.getState(), explication);
    }

    // Attend que le thread atteigne l'etat voulu (resultat fiable pour la demo)
    static void attendreEtat(Thread t, Thread.State etat) throws InterruptedException {
        while (t.getState() != etat) {
            Thread.sleep(10);
        }
    }
}