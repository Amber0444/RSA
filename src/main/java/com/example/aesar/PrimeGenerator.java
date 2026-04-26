package com.example.aesar;

import java.math.BigInteger;
import java.util.Random;

public class PrimeGenerator {

    private static final Random random = new Random();

    public static boolean isPrimeTrialDivision(BigInteger n) {
        if (n.compareTo(BigInteger.ONE) <= 0) return false;
        if (n.equals(BigInteger.TWO)) return true;
        if (n.mod(BigInteger.TWO).equals(BigInteger.ZERO)) return false;

        // Проверяем нечетные делители до sqrt(n)
        BigInteger sqrt = n.sqrt();
        for (BigInteger i = BigInteger.valueOf(3);
             i.compareTo(sqrt) <= 0;
             i = i.add(BigInteger.TWO)) {
            if (n.mod(i).equals(BigInteger.ZERO)) {
                return false;
            }
        }
        return true;
    }

    public static boolean millerRabinTest(BigInteger n, int iterations) {
        if (n.compareTo(BigInteger.ONE) <= 0) return false;
        if (n.equals(BigInteger.TWO)) return true;
        if (n.mod(BigInteger.TWO).equals(BigInteger.ZERO)) return false;

        // n - 1 = 2^s * d
        BigInteger d = n.subtract(BigInteger.ONE);
        int s = 0;
        while (d.mod(BigInteger.TWO).equals(BigInteger.ZERO)) {
            d = d.divide(BigInteger.TWO);
            s++;
        }

        for (int i = 0; i < iterations; i++) {
            BigInteger a = getRandomBase(n);
            BigInteger x = a.modPow(d, n);

            if (x.equals(BigInteger.ONE) || x.equals(n.subtract(BigInteger.ONE))) {
                continue;
            }

            boolean composite = true;
            for (int r = 0; r < s - 1; r++) {
                x = x.modPow(BigInteger.TWO, n);
                if (x.equals(n.subtract(BigInteger.ONE))) {
                    composite = false;
                    break;
                }
            }

            if (composite) return false;
        }
        return true;
    }

    private static BigInteger getRandomBase(BigInteger n) {
        BigInteger a;
        do {
            a = new BigInteger(n.bitLength(), random);
        } while (a.compareTo(BigInteger.ONE) <= 0 ||
                a.compareTo(n.subtract(BigInteger.ONE)) >= 0);
        return a;
    }

    public static BigInteger generatePrime(int bitLength) {
        BigInteger prime;
        int attempts = 0;

        do {
            prime = new BigInteger(bitLength, random);
            if (prime.mod(BigInteger.TWO).equals(BigInteger.ZERO)) {
                prime = prime.add(BigInteger.ONE);
            }

            attempts++;

            if (!isPrimeTrialDivisionSimple(prime)) {
                continue;
            }

        } while (!millerRabinTest(prime, 40));

        return prime;
    }

    private static boolean isPrimeTrialDivisionSimple(BigInteger n) {
        // Проверяем делимость на маленькие простые числа
        int[] smallPrimes = {2, 3, 5, 7, 11, 13, 17, 19, 23, 29, 31, 37, 41, 43, 47};

        for (int prime : smallPrimes) {
            if (n.equals(BigInteger.valueOf(prime))) return true;
            if (n.mod(BigInteger.valueOf(prime)).equals(BigInteger.ZERO)) return false;
        }
        return true;
    }
}
