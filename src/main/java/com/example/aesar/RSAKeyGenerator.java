package com.example.aesar;

import java.math.BigInteger;

public class RSAKeyGenerator {

    public static class PublicKey {
        private final BigInteger n;
        private final BigInteger e;

        public PublicKey(BigInteger n, BigInteger e) {
            this.n = n;
            this.e = e;
        }

        public BigInteger getN() { return n; }
        public BigInteger getE() { return e; }
    }

    public static class PrivateKey {
        private final BigInteger n;
        private final BigInteger d;

        public PrivateKey(BigInteger n, BigInteger d) {
            this.n = n;
            this.d = d;
        }

        public BigInteger getN() { return n; }
        public BigInteger getD() { return d; }
    }

    public static class KeyPair {
        private final PublicKey publicKey;
        private final PrivateKey privateKey;

        public KeyPair(PublicKey publicKey, PrivateKey privateKey) {
            this.publicKey = publicKey;
            this.privateKey = privateKey;
        }

        public PublicKey getPublicKey() { return publicKey; }
        public PrivateKey getPrivateKey() { return privateKey; }
    }

    public static BigInteger[] extendedGCD(BigInteger a, BigInteger b) {
        if (b.equals(BigInteger.ZERO)) {
            return new BigInteger[]{a, BigInteger.ONE, BigInteger.ZERO};
        }

        BigInteger[] result = extendedGCD(b, a.mod(b));
        BigInteger gcd = result[0];
        BigInteger x = result[2];
        BigInteger y = result[1].subtract(a.divide(b).multiply(result[2]));

        return new BigInteger[]{gcd, x, y};
    }

    public static BigInteger modInverse(BigInteger a, BigInteger m) {
        BigInteger[] result = extendedGCD(a, m);
        BigInteger gcd = result[0];

        if (!gcd.equals(BigInteger.ONE)) {
            throw new ArithmeticException("Обратного элемента не существует");
        }

        BigInteger x = result[1];
        // Приводим к положительному значению
        return x.mod(m);
    }

    public static KeyPair generateKeys(int bitLength) {
        BigInteger p = PrimeGenerator.generatePrime(bitLength / 2);
        BigInteger q = PrimeGenerator.generatePrime(bitLength / 2);

        BigInteger n = p.multiply(q);

        BigInteger phi = p.subtract(BigInteger.ONE).multiply(q.subtract(BigInteger.ONE));

        BigInteger e = choosePublicExponent(phi);

        BigInteger d = modInverse(e, phi);

        return new KeyPair(
                new PublicKey(n, e),
                new PrivateKey(n, d)
        );
    }


    private static BigInteger choosePublicExponent(BigInteger phi) {
        BigInteger[] standardExponents = {
                BigInteger.valueOf(65537),
                BigInteger.valueOf(17),
                BigInteger.valueOf(3)
        };

        for (BigInteger e : standardExponents) {
            if (e.compareTo(phi) < 0 && e.gcd(phi).equals(BigInteger.ONE)) {
                return e;
            }
        }

        BigInteger e = BigInteger.valueOf(65537);
        while (!e.gcd(phi).equals(BigInteger.ONE)) {
            e = e.add(BigInteger.TWO);
        }
        return e;
    }
}
