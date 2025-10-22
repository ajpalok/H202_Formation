package com;

import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.Semaphore;

public class H2O2 {
    private final Object lock = new Object();
    private int hydrogenCount = 0;
    private int oxygenCount = 0;

    private final Semaphore hSem = new Semaphore(0);
    private final Semaphore oSem = new Semaphore(0);

    // Barrier ensures exactly 4 threads bond together before next group
    private final CyclicBarrier barrier = new CyclicBarrier(4);

    public H2O2() {}

    public void hydrogen(Runnable releaseHydrogen) throws InterruptedException {
        synchronized (lock) {
            hydrogenCount++;
            if (hydrogenCount >= 2 && oxygenCount >= 2) {
                // Enough atoms to form one H2O2 molecule
                hydrogenCount -= 2;
                oxygenCount -= 2;
                hSem.release(2);
                oSem.release(2);
            }
        }

        hSem.acquire(); // wait until molecule is ready
        releaseHydrogen.run(); // bond hydrogen

        try {
            barrier.await(); // wait for all 4 atoms
        } catch (Exception ignored) {}
    }

    public void oxygen(Runnable releaseOxygen) throws InterruptedException {
        synchronized (lock) {
            oxygenCount++;
            if (hydrogenCount >= 2 && oxygenCount >= 2) {
                hydrogenCount -= 2;
                oxygenCount -= 2;
                hSem.release(2);
                oSem.release(2);
            }
        }

        oSem.acquire(); // wait until molecule is ready
        releaseOxygen.run(); // bond oxygen

        try {
            barrier.await(); // wait for all 4 atoms
        } catch (Exception ignored) {}
    }
}