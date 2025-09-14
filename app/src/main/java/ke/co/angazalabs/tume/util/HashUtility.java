package ke.co.angazalabs.tume.util;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.security.Provider;
import java.security.SecureRandom;
import java.security.Security;

public class HashUtility {
    public static String getSecurePin(String pinToHash,
                                            String salt) {
        String generatedPin = null;
        try {
            // Create MessageDigest instance for MD5
            MessageDigest md = MessageDigest.getInstance("MD5");

            // Add password bytes to digest
            md.update(salt.getBytes());

            // Get the hash's bytes
            byte[] bytes = md.digest(pinToHash.getBytes());

            // This bytes[] has bytes in decimal format;
            // Convert it to hexadecimal format
            StringBuilder sb = new StringBuilder();

            for (int i = 0; i < bytes.length; i++) {
                sb.append(Integer.toString((bytes[i] & 0xff) + 0x100, 16)
                        .substring(1));
            }

            // Get complete hashed password in hex format
            generatedPin = sb.toString();
        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
        }
        return generatedPin;
    }

    // Add salt
    public static String getSalt()
            throws NoSuchAlgorithmException, NoSuchProviderException{
        return "[B@85Oi-c4";
    }
    public static String getSaltv2()
            throws NoSuchAlgorithmException, NoSuchProviderException
    {
        // Always use a SecureRandom generator
        Provider[] secureRandomProviders = Security.getProviders("SecureRandom.SHA1PRNG");
        SecureRandom sr = SecureRandom.getInstance("SHA1PRNG", secureRandomProviders[0].getName());

        // Create array for salt
        byte[] salt = new byte[16];

        // Get a random salt
        sr.nextBytes(salt);
        String _salt =  salt.toString();
        // return salt
        return _salt;
    }

}
