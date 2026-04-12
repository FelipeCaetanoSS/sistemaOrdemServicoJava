-- ============================================
-- Seed Data - Sistema de Ordem de Serviço
-- ============================================

-- Roles
INSERT INTO roles (name) VALUES ('TECNICO');
INSERT INTO roles (name) VALUES ('SOLICITANTE');

-- Técnicos (role_id = 1 = TECNICO)
INSERT INTO users (name, email, active, role_id) VALUES ('Carlos Silva', 'carlos.silva@empresa.com', true, 1);
INSERT INTO users (name, email, active, role_id) VALUES ('Ana Souza', 'ana.souza@empresa.com', true, 1);

-- Solicitante (role_id = 2 = SOLICITANTE)
INSERT INTO users (name, email, active, role_id) VALUES ('João Santos', 'joao.santos@empresa.com', true, 2);

-- Equipamentos
INSERT INTO equipments (name, serial_number, location, active) VALUES ('Impressora HP LaserJet', 'HP-LJ-2024-001', 'Sala 101 - Administrativo', true);
INSERT INTO equipments (name, serial_number, location, active) VALUES ('Notebook Dell Latitude', 'DELL-LAT-2024-042', 'Laboratório de TI', true);
