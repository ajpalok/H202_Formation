package com;

import java.util.*;

public class Main {
    public static void main(String[] args) throws InterruptedException {
        Scanner sc = new Scanner(System.in);
        System.out.print("Enter sequence of H and O: ");
        String input = sc.nextLine().trim();
        sc.close();

        H2O2 h2o2 = new H2O2();
        StringBuilder output = new StringBuilder();
        Object outLock = new Object();

        List<Thread> threads = new ArrayList<>();

        for (char c : input.toCharArray()) {
            if (c == 'H') {
                threads.add(new Thread(() -> {
                    try {
                        h2o2.hydrogen(() -> {
                            synchronized (outLock) {
                                output.append('H');
                            }
                        });
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                }));
            } else if (c == 'O') {
                threads.add(new Thread(() -> {
                    try {
                        h2o2.oxygen(() -> {
                            synchronized (outLock) {
                                output.append('O');
                            }
                        });
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                }));
            }
        }

        // Start and join all threads
        for (Thread t : threads) t.start();
        for (Thread t : threads) t.join();

        System.out.println("Input : " + input);
        System.out.println("Output: " + output.toString());
    }
}