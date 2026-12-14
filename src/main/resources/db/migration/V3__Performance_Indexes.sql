-- Performance Indexes for Analytics, Reconciliation, and Foreign Key Lookups

-- Composite index for High-Value Users CTE analytics (WHERE status = 'SUCCESS' GROUP BY user_id)
CREATE INDEX IF NOT EXISTS idx_transactions_status_user_amount
    ON transactions (status, user_id) INCLUDE (amount);

-- Composite index for EOD Settlement daily range queries (WHERE status = ? AND matched_at >= ? AND matched_at < ?)
CREATE INDEX IF NOT EXISTS idx_recon_results_status_matched_at
    ON recon_results (status, matched_at);

-- Foreign key indexes for faster journal/account joins
CREATE INDEX IF NOT EXISTS idx_ledger_entries_journal_id
    ON ledger_entries (journal_id);

CREATE INDEX IF NOT EXISTS idx_ledger_entries_account_id
    ON ledger_entries (account_id);
