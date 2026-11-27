-- Somente consulta. Revisar os resultados com o administrador antes de iniciar
-- a aplicação com a V2. Não excluir nem mesclar cadastros automaticamente.
SELECT regexp_replace(phone, '[^0-9]', '', 'g') AS phone_normalized,
       count(*) AS occurrences, array_agg(id ORDER BY id) AS customer_ids
FROM customer
GROUP BY regexp_replace(phone, '[^0-9]', '', 'g')
HAVING count(*) > 1;

SELECT lower(btrim(email)) AS email_normalized,
       count(*) AS occurrences, array_agg(id ORDER BY id) AS customer_ids
FROM customer
WHERE btrim(email) <> ''
GROUP BY lower(btrim(email))
HAVING count(*) > 1;
