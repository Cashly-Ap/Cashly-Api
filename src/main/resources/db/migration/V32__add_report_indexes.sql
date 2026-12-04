-- Reporting indexes for sales by customer and best-selling products.

SET @idx_exists = (SELECT COUNT(*) FROM information_schema.statistics
    WHERE table_schema = DATABASE() AND table_name = 'invoices'
    AND index_name = 'idx_invoices_issue_date');
SET @sql = IF(@idx_exists = 0,
    'ALTER TABLE invoices ADD INDEX idx_invoices_issue_date (issue_date)',
    'SELECT 1');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @idx_exists = (SELECT COUNT(*) FROM information_schema.statistics
    WHERE table_schema = DATABASE() AND table_name = 'invoices'
    AND index_name = 'idx_invoices_status_issue');
SET @sql = IF(@idx_exists = 0,
    'ALTER TABLE invoices ADD INDEX idx_invoices_status_issue (status, issue_date)',
    'SELECT 1');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;
