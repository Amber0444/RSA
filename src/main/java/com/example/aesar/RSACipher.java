package com.example.aesar;

import java.math.BigInteger;

public class RSACipher {
    public static BigInteger stringToBigInteger(String message) {
        byte[] bytes = message.getBytes();
        // Добавляем ведущий байт 0x01 для корректного восстановления
        byte[] paddedBytes = new byte[bytes.length + 1];
        paddedBytes[0] = 0x01;
        System.arraycopy(bytes, 0, paddedBytes, 1, bytes.length);
        return new BigInteger(paddedBytes);
    }

    public static String bigIntegerToString(BigInteger number) {
        byte[] bytes = number.toByteArray();
        // Пропускаем ведущий знаковый байт и наш маркер 0x01
        int startIndex = 0;
        if (bytes[0] == 0x00) startIndex++; // Пропускаем знаковый байт
        if (startIndex < bytes.length && bytes[startIndex] == 0x01) startIndex++;

        byte[] messageBytes = new byte[bytes.length - startIndex];
        System.arraycopy(bytes, startIndex, messageBytes, 0, messageBytes.length);
        return new String(messageBytes);
    }

    public static BigInteger encrypt(String message, RSAKeyGenerator.PublicKey publicKey) {
        BigInteger m = stringToBigInteger(message);

        // Проверка, что сообщение меньше модуля n
        if (m.compareTo(publicKey.getN()) >= 0) {
            throw new IllegalArgumentException(
                    "Сообщение слишком длинное. Максимальная длина: " +
                            (publicKey.getN().bitLength() / 8 - 2) + " байт"
            );
        }

        // C = M^e mod n
        return m.modPow(publicKey.getE(), publicKey.getN());
    }

    public static String decrypt(BigInteger ciphertext, RSAKeyGenerator.PrivateKey privateKey) {
        // M = C^d mod n
        BigInteger m = ciphertext.modPow(privateKey.getD(), privateKey.getN());
        return bigIntegerToString(m);
    }

    public static String encryptLong(String message, RSAKeyGenerator.PublicKey publicKey) {
        int maxBlockSize = publicKey.getN().bitLength() / 8 - 2;
        byte[] messageBytes = message.getBytes();

        StringBuilder encrypted = new StringBuilder();

        for (int i = 0; i < messageBytes.length; i += maxBlockSize) {
            int blockLength = Math.min(maxBlockSize, messageBytes.length - i);
            byte[] block = new byte[blockLength];
            System.arraycopy(messageBytes, i, block, 0, blockLength);

            String blockStr = new String(block);
            BigInteger encryptedBlock = encrypt(blockStr, publicKey);

            if (encrypted.length() > 0) {
                encrypted.append("|");
            }
            encrypted.append(encryptedBlock.toString(16)); // HEX для компактности
        }

        return encrypted.toString();
    }

    public static String decryptLong(String encryptedMessage, RSAKeyGenerator.PrivateKey privateKey) {
        String[] blocks = encryptedMessage.split("\\|");
        StringBuilder decrypted = new StringBuilder();

        for (String hexBlock : blocks) {
            BigInteger encryptedBlock = new BigInteger(hexBlock, 16);
            String decryptedBlock = decrypt(encryptedBlock, privateKey);
            decrypted.append(decryptedBlock);
        }

        return decrypted.toString();
    }
}
