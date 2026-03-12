-- Inicialização do banco de dados
\connect microservices_db;

-- As tabelas são criadas automaticamente pelo Hibernate (ddl-auto: update)
-- Este script existe para extensões e configurações iniciais.

CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

DO $$
BEGIN
    RAISE NOTICE '✅ Banco microservices_db pronto. Aguardando microsserviços Java.';
END $$;
