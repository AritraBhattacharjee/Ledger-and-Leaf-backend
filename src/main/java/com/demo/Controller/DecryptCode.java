package com.demo.Controller;
import org.jasypt.encryption.pbe.StandardPBEStringEncryptor;
import org.jasypt.encryption.pbe.config.EnvironmentStringPBEConfig;

public class DecryptCode {
	// Copy and paste this code into any online Java compiler

	public class Decrypt {
	    public static void main(String[] args) {
	        try {
	            StandardPBEStringEncryptor encryptor = new StandardPBEStringEncryptor();
	            
	            EnvironmentStringPBEConfig config = new EnvironmentStringPBEConfig();
	            config.setPassword("abcd1234");
	            config.setAlgorithm("PBEWithMD5AndTripleDES");
	            encryptor.setConfig(config);
	            
	            String encryptedPassword = "PDTTC3iQaHHpmyKEvO1F+W3KMNcV38Q7UsAo11yB1SY=";
	            String decryptedPassword = encryptor.decrypt(encryptedPassword);
	            
	            System.out.println("Decrypted password: " + decryptedPassword);
	        } catch (Exception e) {
	            System.out.println("Error: " + e.getMessage());
	        }
	        
	    }
	}
}