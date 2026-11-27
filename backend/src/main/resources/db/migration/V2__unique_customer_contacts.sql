-- Antes de atualizar um banco existente, revisar scripts/check_customer_duplicates.sql.
-- Os índices incluem clientes arquivados e também protegem gravações concorrentes.
CREATE UNIQUE INDEX customer_phone_unique
    ON customer ((regexp_replace(phone, '[^0-9]', '', 'g')));

CREATE UNIQUE INDEX customer_email_unique
    ON customer ((lower(btrim(email))))
    WHERE btrim(email) <> '';
