package com.bank.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseConnection {
    private static final String DB_URL = "jdbc:sqlite:bank.db";
    private static DatabaseConnection instance;
    private Connection connection;

    private DatabaseConnection() {
        try {
            connection = DriverManager.getConnection(DB_URL);
            initializeDatabase();
        } catch (SQLException e) {
            System.err.println("Error connecting to database: " + e.getMessage());
        }
    }

    public static synchronized DatabaseConnection getInstance() {
        if (instance == null) {
            instance = new DatabaseConnection();
        }
        return instance;
    }

    public Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                connection = DriverManager.getConnection(DB_URL);
            }
        } catch (SQLException e) {
            System.err.println("Error getting database connection: " + e.getMessage());
        }
        return connection;
    }

    private void initializeDatabase() {
        try (Statement stmt = connection.createStatement()) {
            // Users table
            stmt.execute("CREATE TABLE IF NOT EXISTS users (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "username TEXT UNIQUE NOT NULL," +
                    "password_hash TEXT NOT NULL," +
                    "role TEXT NOT NULL," +
                    "full_name TEXT NOT NULL," +
                    "email TEXT NOT NULL," +
                    "phone TEXT NOT NULL," +
                    "is_active INTEGER DEFAULT 1," +
                    "created_at DATETIME DEFAULT CURRENT_TIMESTAMP" +
                    ")");

            // Accounts table
            stmt.execute("CREATE TABLE IF NOT EXISTS accounts (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "account_number TEXT UNIQUE NOT NULL," +
                    "user_id INTEGER NOT NULL," +
                    "account_type TEXT NOT NULL," +
                    "balance DECIMAL(15,2) DEFAULT 0.00," +
                    "interest_rate DECIMAL(5,4) DEFAULT 0.0000," +
                    "created_at DATETIME DEFAULT CURRENT_TIMESTAMP," +
                    "last_interest_calculation DATETIME DEFAULT CURRENT_TIMESTAMP," +
                    "is_active INTEGER DEFAULT 1," +
                    "FOREIGN KEY (user_id) REFERENCES users(id)" +
                    ")");

            // Transactions table (updated with new fields)
            stmt.execute("CREATE TABLE IF NOT EXISTS transactions (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "transaction_id TEXT UNIQUE NOT NULL," +
                    "account_id INTEGER NOT NULL," +
                    "to_account_number TEXT," +
                    "transaction_type TEXT NOT NULL," +
                    "amount DECIMAL(15,2) NOT NULL," +
                    "fee DECIMAL(15,2) DEFAULT 0.00," +
                    "currency TEXT DEFAULT 'VND'," +
                    "exchange_rate DECIMAL(10,4) DEFAULT 1.0000," +
                    "balance_before DECIMAL(15,2) NOT NULL," +
                    "balance_after DECIMAL(15,2) NOT NULL," +
                    "description TEXT," +
                    "transaction_date DATETIME DEFAULT CURRENT_TIMESTAMP," +
                    "status TEXT DEFAULT 'PENDING'," +
                    "reversed_transaction_id TEXT," +
                    "original_transaction_id TEXT," +
                    "is_reversible INTEGER DEFAULT 1," +
                    "FOREIGN KEY (account_id) REFERENCES accounts(id)" +
                    ")");

            // Migrate existing transactions table to add new columns if needed
            migrateTransactionsTable(stmt);

            // Loan Accounts table
            stmt.execute("CREATE TABLE IF NOT EXISTS loan_accounts (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "account_id INTEGER NOT NULL," +
                    "principal_amount DECIMAL(15,2) NOT NULL," +
                    "outstanding_balance DECIMAL(15,2) NOT NULL," +
                    "interest_rate DECIMAL(5,4) NOT NULL," +
                    "term_months INTEGER NOT NULL," +
                    "start_date DATE NOT NULL," +
                    "maturity_date DATE NOT NULL," +
                    "next_payment_date DATE," +
                    "monthly_payment DECIMAL(15,2) NOT NULL," +
                    "total_paid DECIMAL(15,2) DEFAULT 0.00," +
                    "status TEXT DEFAULT 'ACTIVE'," +
                    "created_at DATETIME DEFAULT CURRENT_TIMESTAMP," +
                    "last_payment_date DATETIME," +
                    "FOREIGN KEY (account_id) REFERENCES accounts(id)" +
                    ")");

            // Fixed Deposit Accounts table
            stmt.execute("CREATE TABLE IF NOT EXISTS fixed_deposit_accounts (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "account_id INTEGER NOT NULL," +
                    "principal_amount DECIMAL(15,2) NOT NULL," +
                    "interest_rate DECIMAL(5,4) NOT NULL," +
                    "term_months INTEGER NOT NULL," +
                    "start_date DATE NOT NULL," +
                    "maturity_date DATE NOT NULL," +
                    "maturity_amount DECIMAL(15,2)," +
                    "early_withdrawal_penalty DECIMAL(5,4) DEFAULT 0.02," +
                    "status TEXT DEFAULT 'ACTIVE'," +
                    "created_at DATETIME DEFAULT CURRENT_TIMESTAMP," +
                    "withdrawn_at DATETIME," +
                    "FOREIGN KEY (account_id) REFERENCES accounts(id)" +
                    ")");

            // Credit Accounts table
            stmt.execute("CREATE TABLE IF NOT EXISTS credit_accounts (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "account_id INTEGER NOT NULL," +
                    "credit_limit DECIMAL(15,2) NOT NULL," +
                    "available_credit DECIMAL(15,2) NOT NULL," +
                    "outstanding_balance DECIMAL(15,2) DEFAULT 0.00," +
                    "interest_rate DECIMAL(5,4) NOT NULL," +
                    "statement_date DATE," +
                    "due_date DATE," +
                    "minimum_payment DECIMAL(15,2) DEFAULT 0.00," +
                    "total_charges_this_month DECIMAL(15,2) DEFAULT 0.00," +
                    "status TEXT DEFAULT 'ACTIVE'," +
                    "created_at DATETIME DEFAULT CURRENT_TIMESTAMP," +
                    "last_statement_date DATETIME," +
                    "FOREIGN KEY (account_id) REFERENCES accounts(id)" +
                    ")");

            // Joint Accounts table
            stmt.execute("CREATE TABLE IF NOT EXISTS joint_accounts (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "account_id INTEGER NOT NULL," +
                    "owner_user_ids TEXT NOT NULL," +
                    "account_type TEXT DEFAULT 'PRIMARY'," +
                    "status TEXT DEFAULT 'ACTIVE'," +
                    "created_at DATETIME DEFAULT CURRENT_TIMESTAMP," +
                    "FOREIGN KEY (account_id) REFERENCES accounts(id)" +
                    ")");

            // Scheduled Transfers table
            stmt.execute("CREATE TABLE IF NOT EXISTS scheduled_transfers (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "from_account_id INTEGER NOT NULL," +
                    "to_account_number TEXT NOT NULL," +
                    "amount DECIMAL(15,2) NOT NULL," +
                    "currency TEXT DEFAULT 'VND'," +
                    "scheduled_date DATETIME NOT NULL," +
                    "frequency TEXT DEFAULT 'ONCE'," +
                    "end_date DATETIME," +
                    "description TEXT," +
                    "status TEXT DEFAULT 'PENDING'," +
                    "created_at DATETIME DEFAULT CURRENT_TIMESTAMP," +
                    "last_executed_date DATETIME," +
                    "execution_count INTEGER DEFAULT 0," +
                    "max_executions INTEGER DEFAULT -1," +
                    "FOREIGN KEY (from_account_id) REFERENCES accounts(id)" +
                    ")");

            // Standing Orders table
            stmt.execute("CREATE TABLE IF NOT EXISTS standing_orders (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "from_account_id INTEGER NOT NULL," +
                    "to_account_number TEXT NOT NULL," +
                    "amount DECIMAL(15,2) NOT NULL," +
                    "currency TEXT DEFAULT 'VND'," +
                    "frequency TEXT DEFAULT 'MONTHLY'," +
                    "day_of_month INTEGER," +
                    "day_of_week TEXT," +
                    "start_date DATETIME NOT NULL," +
                    "end_date DATETIME," +
                    "description TEXT," +
                    "status TEXT DEFAULT 'ACTIVE'," +
                    "created_at DATETIME DEFAULT CURRENT_TIMESTAMP," +
                    "last_executed_date DATETIME," +
                    "execution_count INTEGER DEFAULT 0," +
                    "max_executions INTEGER DEFAULT -1," +
                    "FOREIGN KEY (from_account_id) REFERENCES accounts(id)" +
                    ")");

            // KYC Verifications table
            stmt.execute("CREATE TABLE IF NOT EXISTS kyc_verifications (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "user_id INTEGER NOT NULL," +
                    "document_type TEXT NOT NULL," +
                    "document_number TEXT NOT NULL," +
                    "document_file_path TEXT," +
                    "encrypted_file_name TEXT," +
                    "uploaded_at DATETIME DEFAULT CURRENT_TIMESTAMP," +
                    "verified_at DATETIME," +
                    "verified_by TEXT," +
                    "status TEXT DEFAULT 'PENDING'," +
                    "notes TEXT," +
                    "FOREIGN KEY (user_id) REFERENCES users(id)" +
                    ")");

            // Audit Logs table
            stmt.execute("CREATE TABLE IF NOT EXISTS audit_logs (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "action TEXT NOT NULL," +
                    "table_name TEXT NOT NULL," +
                    "record_id INTEGER," +
                    "old_value TEXT," +
                    "new_value TEXT," +
                    "username TEXT NOT NULL," +
                    "user_role TEXT NOT NULL," +
                    "timestamp DATETIME DEFAULT CURRENT_TIMESTAMP," +
                    "ip_address TEXT," +
                    "description TEXT" +
                    ")");

            // User Daily Transfer Limits table
            stmt.execute("CREATE TABLE IF NOT EXISTS user_daily_limits (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "user_id INTEGER NOT NULL UNIQUE," +
                    "daily_transfer_limit DECIMAL(15,2) DEFAULT 100000000.00," +
                    "daily_transfer_amount DECIMAL(15,2) DEFAULT 0.00," +
                    "last_reset_date DATE DEFAULT CURRENT_DATE," +
                    "FOREIGN KEY (user_id) REFERENCES users(id)" +
                    ")");

            // OTP table
            stmt.execute("CREATE TABLE IF NOT EXISTS otps (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "code TEXT NOT NULL," +
                    "username TEXT NOT NULL," +
                    "created_at DATETIME DEFAULT CURRENT_TIMESTAMP," +
                    "expires_at DATETIME NOT NULL," +
                    "used INTEGER DEFAULT 0" +
                    ")");

            // Create indexes
            stmt.execute("CREATE INDEX IF NOT EXISTS idx_accounts_user_id ON accounts(user_id)");
            stmt.execute("CREATE INDEX IF NOT EXISTS idx_transactions_account_id ON transactions(account_id)");
            stmt.execute("CREATE INDEX IF NOT EXISTS idx_transactions_date ON transactions(transaction_date)");
            stmt.execute("CREATE INDEX IF NOT EXISTS idx_transactions_status ON transactions(status)");
            stmt.execute("CREATE INDEX IF NOT EXISTS idx_loan_accounts_account_id ON loan_accounts(account_id)");
            stmt.execute("CREATE INDEX IF NOT EXISTS idx_fixed_deposit_accounts_account_id ON fixed_deposit_accounts(account_id)");
            stmt.execute("CREATE INDEX IF NOT EXISTS idx_credit_accounts_account_id ON credit_accounts(account_id)");
            stmt.execute("CREATE INDEX IF NOT EXISTS idx_joint_accounts_account_id ON joint_accounts(account_id)");
            stmt.execute("CREATE INDEX IF NOT EXISTS idx_scheduled_transfers_from_account ON scheduled_transfers(from_account_id)");
            stmt.execute("CREATE INDEX IF NOT EXISTS idx_scheduled_transfers_status ON scheduled_transfers(status)");
            stmt.execute("CREATE INDEX IF NOT EXISTS idx_standing_orders_from_account ON standing_orders(from_account_id)");
            stmt.execute("CREATE INDEX IF NOT EXISTS idx_standing_orders_status ON standing_orders(status)");
            stmt.execute("CREATE INDEX IF NOT EXISTS idx_kyc_verifications_user_id ON kyc_verifications(user_id)");
            stmt.execute("CREATE INDEX IF NOT EXISTS idx_audit_logs_username ON audit_logs(username)");
            stmt.execute("CREATE INDEX IF NOT EXISTS idx_audit_logs_timestamp ON audit_logs(timestamp)");
            stmt.execute("CREATE INDEX IF NOT EXISTS idx_otps_username ON otps(username)");

        } catch (SQLException e) {
            System.err.println("Error initializing database: " + e.getMessage());
        }
    }

    /**
     * Migrate transactions table to add new columns if they don't exist
     */
    private void migrateTransactionsTable(Statement stmt) {
        try {
            // Check if table exists and add missing columns
            java.util.Set<String> existingColumns = new java.util.HashSet<>();
            try (java.sql.ResultSet rs = connection.getMetaData().getColumns(null, null, "transactions", null)) {
                while (rs.next()) {
                    existingColumns.add(rs.getString("COLUMN_NAME").toUpperCase());
                }
            }

            // Add fee column if not exists
            if (!existingColumns.contains("FEE")) {
                stmt.execute("ALTER TABLE transactions ADD COLUMN fee DECIMAL(15,2) DEFAULT 0.00");
                System.out.println("Added 'fee' column to transactions table");
            }

            // Add currency column if not exists
            if (!existingColumns.contains("CURRENCY")) {
                stmt.execute("ALTER TABLE transactions ADD COLUMN currency TEXT DEFAULT 'VND'");
                System.out.println("Added 'currency' column to transactions table");
            }

            // Add exchange_rate column if not exists
            if (!existingColumns.contains("EXCHANGE_RATE")) {
                stmt.execute("ALTER TABLE transactions ADD COLUMN exchange_rate DECIMAL(10,4) DEFAULT 1.0000");
                System.out.println("Added 'exchange_rate' column to transactions table");
            }

            // Add status column if not exists
            if (!existingColumns.contains("STATUS")) {
                stmt.execute("ALTER TABLE transactions ADD COLUMN status TEXT DEFAULT 'PENDING'");
                System.out.println("Added 'status' column to transactions table");
            }

            // Add reversed_transaction_id column if not exists
            if (!existingColumns.contains("REVERSED_TRANSACTION_ID")) {
                stmt.execute("ALTER TABLE transactions ADD COLUMN reversed_transaction_id TEXT");
                System.out.println("Added 'reversed_transaction_id' column to transactions table");
            }

            // Add original_transaction_id column if not exists
            if (!existingColumns.contains("ORIGINAL_TRANSACTION_ID")) {
                stmt.execute("ALTER TABLE transactions ADD COLUMN original_transaction_id TEXT");
                System.out.println("Added 'original_transaction_id' column to transactions table");
            }

            // Add is_reversible column if not exists
            if (!existingColumns.contains("IS_REVERSIBLE")) {
                stmt.execute("ALTER TABLE transactions ADD COLUMN is_reversible INTEGER DEFAULT 1");
                System.out.println("Added 'is_reversible' column to transactions table");
            }

        } catch (SQLException e) {
            System.err.println("Error migrating transactions table: " + e.getMessage());
            // Continue execution even if migration fails
        }
    }

    public void close() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            System.err.println("Error closing database connection: " + e.getMessage());
        }
    }
}

