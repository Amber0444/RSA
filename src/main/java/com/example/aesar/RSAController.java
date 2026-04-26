package com.example.aesar;

import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigInteger;


@Controller
public class RSAController {

    @Autowired
    private HttpSession session;

    @GetMapping("/")
    public String index() {
        return "page";
    }

    @PostMapping("/getKeyPair")
    public String getKeyPair(Model model, HttpSession session) {
        RSAKeyGenerator.KeyPair keyPair = RSAKeyGenerator.generateKeys(256);
        BigInteger publicKeyN = keyPair.getPublicKey().getN();
        BigInteger publicKeyE = keyPair.getPublicKey().getE();
        BigInteger privateKeyD = keyPair.getPrivateKey().getD();

        model.addAttribute("publicKeyN", publicKeyN.toString());
        model.addAttribute("publicKeyE", publicKeyE.toString());
        model.addAttribute("privateKeyD", privateKeyD.toString());

        session.setAttribute("publicKeyN", publicKeyN);
        session.setAttribute("publicKeyE", publicKeyE);
        session.setAttribute("privateKeyD", privateKeyD);

        return "page";
    }

    @PostMapping("/encrypt")
    public String caesar(@RequestParam String message,
                         @RequestParam String encryptPublicKeyE,
                         @RequestParam String encryptPublicKeyN,
                         Model model, HttpSession session) {

        try {
            BigInteger e = new BigInteger(encryptPublicKeyE);
            BigInteger n = new BigInteger(encryptPublicKeyN);

            BigInteger m = new BigInteger(1, message.getBytes());

            BigInteger encrypted = m.modPow(e, n);

            model.addAttribute("encryptedMessage", encrypted.toString());
            model.addAttribute("encryptSuccess", true);

        } catch (Exception ex) {
            model.addAttribute("encryptError", "Ошибка шифрования: " + ex.getMessage());
        }

        model.addAttribute("publicKeyN", session.getAttribute("publicKeyN"));
        model.addAttribute("publicKeyE", session.getAttribute("publicKeyE"));
        model.addAttribute("privateKeyD", session.getAttribute("privateKeyD"));

        return "page";
    }

    @PostMapping("/decrypt")
    public String decryptCaesar(@RequestParam String decryptMessage,
                                @RequestParam String decryptPrivateKeyD,
                                @RequestParam String decryptPublicKeyN,
                                Model model) {

        BigInteger d = new BigInteger(decryptPrivateKeyD);
        BigInteger n = new BigInteger(decryptPublicKeyN);

        BigInteger encrypted = new BigInteger(decryptMessage);

        BigInteger decrypted = encrypted.modPow(d, n);

        byte[] bytes = decrypted.toByteArray();
        if (bytes[0] == 0) {
            byte[] temp = new byte[bytes.length - 1];
            System.arraycopy(bytes, 1, temp, 0, temp.length);
            bytes = temp;
        }
        String message = new String(bytes);

        model.addAttribute("decryptedText", message);
        model.addAttribute("cryptogram", decryptMessage);

        model.addAttribute("publicKeyN", session.getAttribute("publicKeyN"));
        model.addAttribute("publicKeyE", session.getAttribute("publicKeyE"));
        model.addAttribute("privateKeyD", session.getAttribute("privateKeyD"));

        return "page";
    }
}
