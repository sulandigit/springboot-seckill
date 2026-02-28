package com.jesper.seckill.util;

import org.apache.commons.codec.digest.DigestUtils;

/**
 * MD5 Utility class for password encryption.
 * Uses two-phase MD5 hashing to enhance password security:
 * 1. First hash: Client-side encryption before network transmission
 * 2. Second hash: Server-side encryption before database storage
 *
 * Created by jiangyunxiong on 2018/5/21.
 */
public class MD5Util {

    /**
     * Computes the MD5 hash of the given string.
     *
     * @param src the source string to be hashed
     * @return the MD5 hash in hexadecimal format
     */
    public static String md5(String src){
        return DigestUtils.md5Hex(src);
    }

    /** Fixed salt used for client-side password encryption */
    private static final String salt = "1a2b3c4d";

    /**
     * First MD5 encryption phase for network transmission.
     * Scrambles the password with salt before hashing to prevent
     * password recovery if intercepted during transmission.
     *
     * @param inputPass the original plain text password from user input
     * @return the MD5 hashed password for form submission
     */
    public static String inputPassToFormPass(String inputPass){
        // Scramble password with salt characters before MD5 to prevent reverse engineering
        String str = "" + salt.charAt(0) + salt.charAt(2) + inputPass + salt.charAt(5) + salt.charAt(4);
        return md5(str);
    }

    /**
     * Second MD5 encryption phase for database storage.
     * Applies additional hashing with user-specific salt before storing in database.
     *
     * @param formPass the password already hashed by first phase
     * @param salt the user-specific salt retrieved from database
     * @return the final MD5 hashed password for database storage
     */
    public static String formPassToDBPass(String formPass, String salt) {
        String str = ""+salt.charAt(0)+salt.charAt(2) + formPass +salt.charAt(5) + salt.charAt(4);
        return md5(str);
    }

    /**
     * Combines both encryption phases to convert plain text password to database password.
     * This is a convenience method that chains inputPassToFormPass and formPassToDBPass.
     *
     * @param input the original plain text password from user input
     * @param saltDB the user-specific salt from database
     * @return the final encrypted password ready for database storage
     */
    public static String inputPassToDbPass(String input, String saltDB){
        String formPass = inputPassToFormPass(input);
        String dbPass = formPassToDBPass(formPass, saltDB);
        return dbPass;
    }

    /**
     * Test method to verify the encryption process.
     *
     * @param args command line arguments (not used)
     */
    public static void main(String[] args) {
        System.out.println(inputPassToDbPass("123456","1a2b3c4d"));

    }

}
