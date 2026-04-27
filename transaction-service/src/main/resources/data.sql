INSERT INTO transactions (id, reference_number, customer_id, transaction_type, source_account_number, target_account_number, amount, remarks, status, created_at) VALUES
  (1, 'TXN-SEED001', 'CUST1001', 'TRANSFER', 'ACC10001', 'ACC20001', 500.00, 'Initial seeded transfer', 'SUCCESS', CURRENT_TIMESTAMP());
