package com.example.philosophes;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;


class FourchettesTest {

    private static void dormir(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private boolean[] deuxDemandesEnMemeTemps(Fourchettes f) throws Exception {
        boolean[] resultat = new boolean[2];
        Thread t1 = new Thread(() -> resultat[0] = f.prendre(0));
        Thread t2 = new Thread(() -> resultat[1] = f.prendre(0));
        t1.start();
        t2.start();
        t1.join();
        t2.join();
        return resultat;
    }


    @Test
    void faille1_sansVerrou_laMemeFourchetteEstDonneeDeuxFois() throws Exception {
        Fourchettes f = new Fourchettes(5, false, 50);
        boolean[] r = deuxDemandesEnMemeTemps(f);
        assertTrue(r[0]);
        assertTrue(r[1]);
    }

    @Test
    void faille2_interblocage_chacunTientSaGaucheEtAttendLaDroite() throws Exception {
        Fourchettes f = new Fourchettes(5, true, 0);
        AtomicInteger ontMange = new AtomicInteger();
        Thread[] philosophes = new Thread[5];

        for (int i = 0; i < 5; i++) {
            final int id = i;
            philosophes[i] = new Thread(() -> {
                f.prendre(id);
                dormir(200);
                long fin = System.currentTimeMillis() + 1000;
                while (System.currentTimeMillis() < fin) {
                    if (f.prendre((id + 1) % 5)) {
                        ontMange.incrementAndGet();
                        return;
                    }
                    dormir(10);
                }
            });
            philosophes[i].start();
        }
        for (Thread t : philosophes) {
            t.join();
        }
        assertEquals(0, ontMange.get());
    }

    @Test
    void faille3_nImporteQuiPeutRendreUneFourchette() {
        Fourchettes f = new Fourchettes(5, false, 0);
        f.prendre(0);
        f.rendre(0);
        assertTrue(f.disponible(0));
    }



    @Test
    void avecVerrou_laFourchetteEstDonneeUneSeuleFois() throws Exception {
        Fourchettes f = new Fourchettes(5, true, 50);
        boolean[] r = deuxDemandesEnMemeTemps(f);
        assertTrue(r[0] != r[1]);
    }

    @Test
    void deuxFourchettes_siLesDeuxSontLibresOnLesReserve() {
        Fourchettes f = new Fourchettes(5, true, 0);
        assertTrue(f.prendreDeux(0));
        assertFalse(f.disponible(0));
        assertFalse(f.disponible(1));
    }

    @Test
    void deuxFourchettes_siUneEstPriseOnRefuseEtOnNeReserveRien() {
        Fourchettes f = new Fourchettes(5, true, 0);
        f.prendreDeux(0);
        assertFalse(f.prendreDeux(1));
        assertTrue(f.disponible(2));
    }

    @Test
    void deuxFourchettes_pasDInterblocage_toutLeMondeMange() throws Exception {
        Fourchettes f = new Fourchettes(5, true, 0);
        AtomicInteger repas = new AtomicInteger();
        Thread[] philosophes = new Thread[5];

        for (int i = 0; i < 5; i++) {
            final int id = i;
            philosophes[i] = new Thread(() -> {
                for (int k = 0; k < 20; k++) {
                    while (!f.prendreDeux(id)) {
                        dormir(1);
                    }
                    repas.incrementAndGet();
                    dormir(1);
                    f.rendreDeux(id);
                }
            });
            philosophes[i].start();
        }
        for (Thread t : philosophes) {
            t.join(10_000);
            assertFalse(t.isAlive());
        }
        assertEquals(100, repas.get()); // 5 philosophes x 20 repas
    }
}
