package com.bank.util;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Database backup and restore utility
 */
public class DatabaseBackup {
    private static final String DB_PATH = "bank.db";
    private static final String BACKUP_DIR = "backups";
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");
    
    /**
     * Create a backup of the database
     */
    public static String backup() throws IOException {
        // Create backup directory if it doesn't exist
        Path backupDir = Paths.get(BACKUP_DIR);
        if (!Files.exists(backupDir)) {
            Files.createDirectories(backupDir);
        }
        
        // Generate backup file name with timestamp
        String timestamp = LocalDateTime.now().format(FORMATTER);
        String backupFileName = "bank_backup_" + timestamp + ".db";
        Path backupPath = backupDir.resolve(backupFileName);
        
        // Copy database file
        File sourceFile = new File(DB_PATH);
        if (!sourceFile.exists()) {
            throw new IOException("Database file not found: " + DB_PATH);
        }
        
        try (FileInputStream fis = new FileInputStream(sourceFile);
             FileOutputStream fos = new FileOutputStream(backupPath.toFile())) {
            
            byte[] buffer = new byte[8192];
            int bytesRead;
            while ((bytesRead = fis.read(buffer)) != -1) {
                fos.write(buffer, 0, bytesRead);
            }
        }
        
        System.out.println("Database backed up to: " + backupPath.toAbsolutePath());
        return backupPath.toString();
    }
    
    /**
     * Restore database from backup file
     */
    public static boolean restore(String backupFilePath) throws IOException {
        File backupFile = new File(backupFilePath);
        if (!backupFile.exists()) {
            throw new IOException("Backup file not found: " + backupFilePath);
        }
        
        // Create a backup of current database before restoring
        try {
            String currentBackup = backup();
            System.out.println("Current database backed up to: " + currentBackup);
        } catch (IOException e) {
            System.err.println("Warning: Could not backup current database before restore: " + e.getMessage());
        }
        
        // Copy backup file to database location
        File targetFile = new File(DB_PATH);
        try (FileInputStream fis = new FileInputStream(backupFile);
             FileOutputStream fos = new FileOutputStream(targetFile)) {
            
            byte[] buffer = new byte[8192];
            int bytesRead;
            while ((bytesRead = fis.read(buffer)) != -1) {
                fos.write(buffer, 0, bytesRead);
            }
        }
        
        System.out.println("Database restored from: " + backupFilePath);
        return true;
    }
    
    /**
     * List all available backups
     */
    public static File[] listBackups() {
        File backupDir = new File(BACKUP_DIR);
        if (!backupDir.exists() || !backupDir.isDirectory()) {
            return new File[0];
        }
        
        return backupDir.listFiles((dir, name) -> name.startsWith("bank_backup_") && name.endsWith(".db"));
    }
    
    /**
     * Delete old backups (older than specified days)
     */
    public static int deleteOldBackups(int daysOld) {
        File[] backups = listBackups();
        if (backups == null || backups.length == 0) {
            return 0;
        }
        
        long cutoffTime = System.currentTimeMillis() - (daysOld * 24L * 60 * 60 * 1000);
        int deletedCount = 0;
        
        for (File backup : backups) {
            if (backup.lastModified() < cutoffTime) {
                if (backup.delete()) {
                    deletedCount++;
                    System.out.println("Deleted old backup: " + backup.getName());
                }
            }
        }
        
        return deletedCount;
    }
    
    /**
     * Get backup file size in MB
     */
    public static double getBackupSizeMB(String backupFilePath) {
        File backupFile = new File(backupFilePath);
        if (backupFile.exists()) {
            return backupFile.length() / (1024.0 * 1024.0);
        }
        return 0;
    }
}

