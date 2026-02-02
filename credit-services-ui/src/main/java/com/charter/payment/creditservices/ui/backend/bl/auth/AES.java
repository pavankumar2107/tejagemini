package com.charter.payment.creditservices.ui.backend.bl.auth;

import com.charter.payment.creditservices.ui.backend.bl.auth.sso.OAuth2AccessToken;
import com.charter.payment.creditservices.ui.backend.bl.auth.sso.OAuth2AuthenticationToken;
import com.charter.payment.creditservices.ui.backend.bl.auth.sso.User;
import lombok.extern.slf4j.Slf4j;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;
import java.util.Base64;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;

@Slf4j
public class AES {
    private static SecretKeySpec secretKey;

    public static void setKey(String keyString)
    {
        MessageDigest sha = null;
        try {
            byte[] key = keyString.getBytes(StandardCharsets.UTF_8);
            sha = MessageDigest.getInstance("SHA-1");
            key = sha.digest(key);
            key = Arrays.copyOf(key, 16);
            secretKey = new SecretKeySpec(key, "AES");
        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
        }
    }

    public static String encrypt(String strToEncrypt)
    {
        try
        {
            Cipher cipher = Cipher.getInstance("AES/ECB/PKCS5Padding");
            cipher.init(Cipher.ENCRYPT_MODE, secretKey);
            return Base64.getEncoder().encodeToString(cipher.doFinal(strToEncrypt.getBytes(StandardCharsets.UTF_8)));
        }
        catch (Exception e)
        {
            log.info("Error while encrypting: " + e.toString());
        }
        return null;
    }

    public static String encrypt(User user, String accessToken) {
        String hashBasis = CreditServicesAuthenticationHandler.getHashBasis(user, accessToken);
        return encrypt(hashBasis);
    }
    public static String encrypt(User user, OAuth2AccessToken token) { return encrypt(user, token.getToken()); }
    public static String encrypt(User user, OAuth2AuthenticationToken token) { return encrypt(user, token.getAccessToken()); }

    public static String decrypt(String strToDecrypt)
    {
        try
        {
            Cipher cipher = Cipher.getInstance("AES/ECB/PKCS5PADDING");
            cipher.init(Cipher.DECRYPT_MODE, secretKey);
            return new String(cipher.doFinal(Base64.getDecoder().decode(strToDecrypt)));
        }
        catch (Exception e)
        {
            log.info("Error while decrypting: " + e.toString());
        }
        return null;
    }
}

