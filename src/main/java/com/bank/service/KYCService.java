package com.bank.service;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.List;
import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;

import com.bank.dao.KYCVerificationDAO;
import com.bank.dao.UserDAO;
import com.bank.model.KYCVerification;
import com.bank.model.User;
import com.bank.security.EncryptionUtil;

public class KYCService {
    private static final String ALGORITHM = "AES";
    private static final String SECRET_KEY = "BankSecretKey123"; // Use same key as EncryptionUtil
    private static final String KYC_STORAGE_DIR = "kyc_documents";
    
    private final KYCVerificationDAO kycDAO;
    private final UserDAO userDAO;
    
    public KYCService() {
        this.kycDAO = new KYCVerificationDAO();
        this.userDAO = new UserDAO();
        
        // Create storage directory if it doesn't exist
        try {
            Path storagePath = Paths.get(KYC_STORAGE_DIR);
            if (!Files.exists(storagePath)) {
                Files.createDirectories(storagePath);
            }
        } catch (IOException e) {
            System.err.println("Error creating KYC storage directory: " + e.getMessage());
        }
    }
    
    /**
     * Upload and encrypt a KYC document
     */
    public KYCVerification uploadDocument(int userId, String documentType, String documentNumber,
                                          File documentFile) throws IOException {
        User user = userDAO.findById(userId);
        if (user == null) {
            return null;
        }
        
        // Generate encrypted file name
        String originalFileName = documentFile.getName();
        String encryptedFileName = encryptFileName(originalFileName, userId);
        String fileExtension = getFileExtension(originalFileName);
        
        // Store encrypted file
        Path storagePath = Paths.get(KYC_STORAGE_DIR, encryptedFileName + fileExtension);
        Files.copy(documentFile.toPath(), storagePath, StandardCopyOption.REPLACE_EXISTING);
        
        // Encrypt the file content
        encryptFile(storagePath);
        
        // Create KYC verification record
        KYCVerification kyc = new KYCVerification();
        kyc.setUserId(userId);
        kyc.setDocumentType(documentType);
        kyc.setDocumentNumber(documentNumber);
        kyc.setDocumentFilePath(storagePath.toString());
        kyc.setEncryptedFileName(encryptedFileName + fileExtension);
        kyc.setStatus("PENDING");
        kyc.setUploadedAt(LocalDateTime.now());
        
        if (kycDAO.create(kyc)) {
            return kycDAO.findByUserId(userId);
        }
        
        return null;
    }
    
    /**
     * Encrypt file content using AES
     */
    private void encryptFile(Path filePath) throws IOException {
        try {
            byte[] fileContent = Files.readAllBytes(filePath);
            SecretKeySpec secretKey = new SecretKeySpec(SECRET_KEY.getBytes(StandardCharsets.UTF_8), ALGORITHM);
            Cipher cipher = Cipher.getInstance(ALGORITHM);
            cipher.init(Cipher.ENCRYPT_MODE, secretKey);
            byte[] encryptedContent = cipher.doFinal(fileContent);
            Files.write(filePath, encryptedContent);
        } catch (Exception e) {
            throw new IOException("Error encrypting file: " + e.getMessage(), e);
        }
    }
    
    /**
     * Decrypt file content
     */
    public byte[] decryptFile(Path filePath) throws IOException {
        try {
            byte[] encryptedContent = Files.readAllBytes(filePath);
            SecretKeySpec secretKey = new SecretKeySpec(SECRET_KEY.getBytes(StandardCharsets.UTF_8), ALGORITHM);
            Cipher cipher = Cipher.getInstance(ALGORITHM);
            cipher.init(Cipher.DECRYPT_MODE, secretKey);
            return cipher.doFinal(encryptedContent);
        } catch (Exception e) {
            throw new IOException("Error decrypting file: " + e.getMessage(), e);
        }
    }
    
    /**
     * Encrypt file name
     */
    private String encryptFileName(String fileName, int userId) {
        String toEncrypt = userId + "_" + fileName + "_" + System.currentTimeMillis();
        String encrypted = EncryptionUtil.encrypt(toEncrypt);
        // Make filename safe
        return encrypted.replaceAll("[^a-zA-Z0-9]", "_").substring(0, Math.min(50, encrypted.length()));
    }
    
    /**
     * Get file extension
     */
    private String getFileExtension(String fileName) {
        int lastDot = fileName.lastIndexOf('.');
        return lastDot > 0 ? fileName.substring(lastDot) : "";
    }
    
    /**
     * Verify KYC document (Admin only)
     */
    public boolean verifyDocument(int kycId, String verifiedBy, String status, String notes) {
        KYCVerification kyc = kycDAO.findById(kycId);
        if (kyc == null) {
            return false;
        }
        
        kyc.setVerifiedAt(LocalDateTime.now());
        kyc.setVerifiedBy(verifiedBy);
        kyc.setStatus(status); // VERIFIED, REJECTED
        kyc.setNotes(notes);
        
        return kycDAO.update(kyc);
    }
    
    /**
     * Get KYC verification for a user
     */
    public KYCVerification getKYCByUserId(int userId) {
        return kycDAO.findByUserId(userId);
    }
    
    /**
     * Get all pending KYC verifications
     */
    public List<KYCVerification> getPendingVerifications() {
        return kycDAO.findByStatus("PENDING");
    }
    
    /**
     * Get all KYC verifications
     */
    public List<KYCVerification> getAllVerifications() {
        return kycDAO.findAll();
    }
    
    /**
     * Download decrypted document (Admin only, for verification)
     */
    public byte[] downloadDocument(int kycId) throws IOException {
        KYCVerification kyc = kycDAO.findById(kycId);
        if (kyc == null || kyc.getDocumentFilePath() == null) {
            return null;
        }
        
        Path filePath = Paths.get(kyc.getDocumentFilePath());
        if (!Files.exists(filePath)) {
            return null;
        }
        
        return decryptFile(filePath);
    }
}

