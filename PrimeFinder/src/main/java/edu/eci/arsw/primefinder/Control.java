/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package edu.eci.arsw.primefinder;

import java.util.Scanner;

/**
 *
 */
public class Control extends Thread {
    
    private final static int NTHREADS = 3;
    private final static int MAXVALUE = 30000000;
    private final static int TMILISECONDS = 5000;
    private boolean stop = false;

    private final int NDATA = MAXVALUE / NTHREADS;

    private PrimeFinderThread pft[];
    
    private Control() {
        super();
        this.pft = new  PrimeFinderThread[NTHREADS];

        int i;
        for(i = 0;i < NTHREADS - 1; i++) {
            PrimeFinderThread elem = new PrimeFinderThread(i*NDATA, (i+1)*NDATA);
            pft[i] = elem;
        }
        pft[i] = new PrimeFinderThread(i*NDATA, MAXVALUE + 1);
    }
    
    public static Control newControl() {
        return new Control();
    }

    @Override
    public void run() {
        for(int i = 0;i < NTHREADS;i++ ) {
            pft[i].start();
        }

        try {
            while(true) {
                Thread.sleep(TMILISECONDS);
                pauseThreads();
                System.out.println("Total primes found: " + amountOfPrimes());
                System.out.println("Enter to continue");
                Scanner scanner = new Scanner(System.in);
                scanner.nextLine();
                resumeThreads();
        }
            
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        
    }

    public int amountOfPrimes() {
        int totalPrimes = 0;
        for(PrimeFinderThread pft1 : pft) {
            totalPrimes += pft1.getPrimes().size();
        }
        return totalPrimes;
    }

    public synchronized void pauseThreads() {
        stop = true;
    }

    public synchronized void resumeThreads() {
        stop = false;
        notifyAll();
    }

    public synchronized void checkPaused() {
        try {
            while(stop) {
                wait();
            }
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }
    
}
