INSERT INTO accounts (id, customer_id, account_number, account_type, balance, currency, status) VALUES
  (1, 'CUST1001', 'ACC10001', 'SAVINGS', 10000.00, 'INR', 'ACTIVE'),
  (2, 'CUST1001', 'ACC10002', 'CHECKING', 5000.00, 'INR', 'ACTIVE'),
  (3, 'CUST1002', 'ACC20001', 'SAVINGS', 8000.00, 'INR', 'ACTIVE');

INSERT INTO credit_cards (id, customer_id, card_number, available_limit, outstanding_bill, due_date, status) VALUES
  (1, 'CUST1001', '4111111111111111', 50000.00, 1200.00, '2026-05-15', 'ACTIVE'),
  (2, 'CUST1002', '4222222222222222', 60000.00, 2200.00, '2026-05-20', 'ACTIVE');
