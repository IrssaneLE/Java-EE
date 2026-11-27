package com.example.philosophes;


public class Fourchettes {

    private final int n;
    private final boolean[] prise;

    private final boolean verrou;

    private final long pause;

    public Fourchettes(int n, boolean verrou, long pause) {
        this.n = n;
        this.verrou = verrou;
        this.pause = pause;
        this.prise = new boolean[n];
    }



    public boolean disponible(int f) {
        if (verrou) {
            synchronized (this) {
                return !prise[f];
            }
        }
        return !prise[f];
    }

    public boolean prendre(int f) {
        if (verrou) {
            synchronized (this) {
                return essayerDePrendre(f);
            }
        }
        return essayerDePrendre(f);
    }



    private boolean essayerDePrendre(int f) {
        if (prise[f]) {
            return false;
        }
        dormir(pause);
        prise[f] = true;
        return true;
    }

    public void rendre(int f) {
        if (verrou) {
            synchronized (this) {
                prise[f] = false;
            }
        } else {
            prise[f] = false;
        }
    }



    public synchronized boolean prendreDeux(int philosophe) {
        int gauche = philosophe;
        int droite = (philosophe + 1) % n;
        if (prise[gauche] || prise[droite]) {
            return false;
        }
        prise[gauche] = true;
        prise[droite] = true;
        return true;
    }

    public synchronized void rendreDeux(int philosophe) {
        prise[philosophe] = false;
        prise[(philosophe + 1) % n] = false;
    }

    private void dormir(long ms) {
        if (ms > 0) {
            try {
                Thread.sleep(ms);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }
}
