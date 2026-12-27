// Demo 1 : les trois manieres de creer un thread

// Methode 1 : heritage de la classe Thread
class MonThread extends Thread {
    public MonThread(String nom) {
        super(nom);
    }

    @Override
    public void run() {
        CreationThreads.travailler();
    }
}

// Methode 2 : implementation de l'interface Runnable
class MaTache implements Runnable {
    @Override
    public void run() {
        CreationThreads.travailler();
    }
}

public class CreationThreads {

    // Le meme travail pour les trois threads
    static void travailler() {
        String nom = Thread.currentThread().getName();
        for (int i = 1; i <= 3; i++) {
            System.out.println(nom + " : etape " + i);
            try {
                Thread.sleep(300);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        }
    }

    public static void main(String[] args) throws InterruptedException {
        Thread t1 = new MonThread("Heritage");

        Thread t2 = new Thread(new MaTache(), "Interface");

        // Methode 3 : expression lambda (Runnable est une interface fonctionnelle)
        Thread t3 = new Thread(() -> travailler(), "Lambda");

        // start() cree un nouveau thread ; run() s'executerait dans main
        t1.start();
        t2.start();
        t3.start();

        // main attend la fin des trois threads
        t1.join();
        t2.join();
        t3.join();

        System.out.println("Fin du programme principal");
    }
}