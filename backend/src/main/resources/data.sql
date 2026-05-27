-- Demo user is created/updated by DataInitializer.java at startup with proper bcrypt encoding.
-- This file only seeds demo system entities once the user exists.
-- Each INSERT is idempotent via WHERE NOT EXISTS — safe to run on every boot.

-- ===========================================================================
-- SYSTEM 1: Інформаційна система університету (RBAC, MEDIUM resilience)
-- ===========================================================================
INSERT INTO access_systems (name, description, model_type, owner_id, created_at, updated_at)
SELECT 'Інформаційна система університету',
       'RBAC схема університетської ІС: 4 ролі з ієрархією + 3 користувачі. Демонструє ланцюжок ескалації Курсант → Староста → Викладач та порушення SoD.',
       'RBAC',
       (SELECT id FROM users WHERE username = 'demo'),
       NOW(), NOW()
WHERE EXISTS (SELECT 1 FROM users WHERE username = 'demo')
  AND NOT EXISTS (SELECT 1 FROM access_systems
                  WHERE name = 'Інформаційна система університету'
                    AND owner_id = (SELECT id FROM users WHERE username = 'demo'));

-- Roles (must come before users that reference them)
INSERT INTO subjects (system_id, name, type, description, parent_role_id)
SELECT s.id, 'Адмін', 'ROLE', 'Системний адміністратор', NULL
FROM access_systems s
WHERE s.name = 'Інформаційна система університету'
  AND s.owner_id = (SELECT id FROM users WHERE username = 'demo')
  AND NOT EXISTS (SELECT 1 FROM subjects WHERE system_id = s.id AND name = 'Адмін');

INSERT INTO subjects (system_id, name, type, description, parent_role_id)
SELECT s.id, 'Завідувач кафедри', 'ROLE', 'Завідувач навчальної кафедри', NULL
FROM access_systems s
WHERE s.name = 'Інформаційна система університету'
  AND s.owner_id = (SELECT id FROM users WHERE username = 'demo')
  AND NOT EXISTS (SELECT 1 FROM subjects WHERE system_id = s.id AND name = 'Завідувач кафедри');

INSERT INTO subjects (system_id, name, type, description, parent_role_id)
SELECT s.id, 'Викладач', 'ROLE', 'Викладач кафедри',
       (SELECT id FROM subjects WHERE system_id = s.id AND name = 'Завідувач кафедри')
FROM access_systems s
WHERE s.name = 'Інформаційна система університету'
  AND s.owner_id = (SELECT id FROM users WHERE username = 'demo')
  AND NOT EXISTS (SELECT 1 FROM subjects WHERE system_id = s.id AND name = 'Викладач');

INSERT INTO subjects (system_id, name, type, description, parent_role_id)
SELECT s.id, 'Староста', 'ROLE', 'Староста групи',
       (SELECT id FROM subjects WHERE system_id = s.id AND name = 'Викладач')
FROM access_systems s
WHERE s.name = 'Інформаційна система університету'
  AND s.owner_id = (SELECT id FROM users WHERE username = 'demo')
  AND NOT EXISTS (SELECT 1 FROM subjects WHERE system_id = s.id AND name = 'Староста');

INSERT INTO subjects (system_id, name, type, description, parent_role_id)
SELECT s.id, 'Курсант', 'ROLE', 'Курсант', NULL
FROM access_systems s
WHERE s.name = 'Інформаційна система університету'
  AND s.owner_id = (SELECT id FROM users WHERE username = 'demo')
  AND NOT EXISTS (SELECT 1 FROM subjects WHERE system_id = s.id AND name = 'Курсант');

INSERT INTO subjects (system_id, name, type, description, parent_role_id)
SELECT s.id, 'user_ivanov', 'USER', 'Іванов І.І. — викладач',
       (SELECT id FROM subjects WHERE system_id = s.id AND name = 'Викладач')
FROM access_systems s
WHERE s.name = 'Інформаційна система університету'
  AND s.owner_id = (SELECT id FROM users WHERE username = 'demo')
  AND NOT EXISTS (SELECT 1 FROM subjects WHERE system_id = s.id AND name = 'user_ivanov');

INSERT INTO subjects (system_id, name, type, description, parent_role_id)
SELECT s.id, 'user_petrenko', 'USER', 'Петренко П.П. — староста',
       (SELECT id FROM subjects WHERE system_id = s.id AND name = 'Староста')
FROM access_systems s
WHERE s.name = 'Інформаційна система університету'
  AND s.owner_id = (SELECT id FROM users WHERE username = 'demo')
  AND NOT EXISTS (SELECT 1 FROM subjects WHERE system_id = s.id AND name = 'user_petrenko');

INSERT INTO subjects (system_id, name, type, description, parent_role_id)
SELECT s.id, 'user_savchuk', 'USER', 'Савчук С.С. — курсант',
       (SELECT id FROM subjects WHERE system_id = s.id AND name = 'Курсант')
FROM access_systems s
WHERE s.name = 'Інформаційна система університету'
  AND s.owner_id = (SELECT id FROM users WHERE username = 'demo')
  AND NOT EXISTS (SELECT 1 FROM subjects WHERE system_id = s.id AND name = 'user_savchuk');

-- Resources
INSERT INTO resources (system_id, name, description, criticality)
SELECT s.id, 'БД студентів', 'База персональних справ', 'CRITICAL'
FROM access_systems s
WHERE s.name = 'Інформаційна система університету'
  AND s.owner_id = (SELECT id FROM users WHERE username = 'demo')
  AND NOT EXISTS (SELECT 1 FROM resources WHERE system_id = s.id AND name = 'БД студентів');

INSERT INTO resources (system_id, name, description, criticality)
SELECT s.id, 'Модуль оцінок', 'Журнал успішності', 'HIGH'
FROM access_systems s
WHERE s.name = 'Інформаційна система університету'
  AND s.owner_id = (SELECT id FROM users WHERE username = 'demo')
  AND NOT EXISTS (SELECT 1 FROM resources WHERE system_id = s.id AND name = 'Модуль оцінок');

INSERT INTO resources (system_id, name, description, criticality)
SELECT s.id, 'Навчальні матеріали', 'Лекції та методички', 'MEDIUM'
FROM access_systems s
WHERE s.name = 'Інформаційна система університету'
  AND s.owner_id = (SELECT id FROM users WHERE username = 'demo')
  AND NOT EXISTS (SELECT 1 FROM resources WHERE system_id = s.id AND name = 'Навчальні матеріали');

INSERT INTO resources (system_id, name, description, criticality)
SELECT s.id, 'Особисті дані', 'Персональні дані співробітників', 'CRITICAL'
FROM access_systems s
WHERE s.name = 'Інформаційна система університету'
  AND s.owner_id = (SELECT id FROM users WHERE username = 'demo')
  AND NOT EXISTS (SELECT 1 FROM resources WHERE system_id = s.id AND name = 'Особисті дані');

INSERT INTO resources (system_id, name, description, criticality)
SELECT s.id, 'Розклад', 'Розклад занять', 'LOW'
FROM access_systems s
WHERE s.name = 'Інформаційна система університету'
  AND s.owner_id = (SELECT id FROM users WHERE username = 'demo')
  AND NOT EXISTS (SELECT 1 FROM resources WHERE system_id = s.id AND name = 'Розклад');

INSERT INTO resources (system_id, name, description, criticality)
SELECT s.id, 'Звіти', 'Звіти діяльності', 'MEDIUM'
FROM access_systems s
WHERE s.name = 'Інформаційна система університету'
  AND s.owner_id = (SELECT id FROM users WHERE username = 'demo')
  AND NOT EXISTS (SELECT 1 FROM resources WHERE system_id = s.id AND name = 'Звіти');

-- Permissions: Адмін → ADMIN over all (на бекенді M1+M6 виявлять надмірність)
INSERT INTO permissions (system_id, subject_id, resource_id, action, granted)
SELECT s.id,
       (SELECT id FROM subjects WHERE system_id = s.id AND name = 'Адмін'),
       r.id, 'ADMIN', true
FROM access_systems s
JOIN resources r ON r.system_id = s.id
WHERE s.name = 'Інформаційна система університету'
  AND s.owner_id = (SELECT id FROM users WHERE username = 'demo')
  AND NOT EXISTS (
    SELECT 1 FROM permissions p
    WHERE p.system_id = s.id
      AND p.subject_id = (SELECT id FROM subjects WHERE system_id = s.id AND name = 'Адмін')
      AND p.resource_id = r.id AND p.action = 'ADMIN');

-- Завідувач кафедри: ADMIN на Модуль оцінок (для тригеру SoD-конфлікту з Курсант→READ→Звіти через Старосту→Викладач→Завідувач)
INSERT INTO permissions (system_id, subject_id, resource_id, action, granted)
SELECT s.id,
       (SELECT id FROM subjects WHERE system_id = s.id AND name = 'Завідувач кафедри'),
       (SELECT id FROM resources WHERE system_id = s.id AND name = 'Модуль оцінок'),
       'ADMIN', true
FROM access_systems s
WHERE s.name = 'Інформаційна система університету'
  AND s.owner_id = (SELECT id FROM users WHERE username = 'demo')
  AND NOT EXISTS (
    SELECT 1 FROM permissions p
    WHERE p.system_id = s.id
      AND p.subject_id = (SELECT id FROM subjects WHERE system_id = s.id AND name = 'Завідувач кафедри')
      AND p.resource_id = (SELECT id FROM resources WHERE system_id = s.id AND name = 'Модуль оцінок')
      AND p.action = 'ADMIN');

INSERT INTO permissions (system_id, subject_id, resource_id, action, granted)
SELECT s.id,
       (SELECT id FROM subjects WHERE system_id = s.id AND name = 'Завідувач кафедри'),
       (SELECT id FROM resources WHERE system_id = s.id AND name = 'Звіти'),
       'WRITE', true
FROM access_systems s
WHERE s.name = 'Інформаційна система університету'
  AND s.owner_id = (SELECT id FROM users WHERE username = 'demo')
  AND NOT EXISTS (
    SELECT 1 FROM permissions p
    WHERE p.system_id = s.id
      AND p.subject_id = (SELECT id FROM subjects WHERE system_id = s.id AND name = 'Завідувач кафедри')
      AND p.resource_id = (SELECT id FROM resources WHERE system_id = s.id AND name = 'Звіти')
      AND p.action = 'WRITE');

-- Викладач: WRITE на БД студентів та Модуль оцінок, READ на матеріали і розклад
INSERT INTO permissions (system_id, subject_id, resource_id, action, granted)
SELECT s.id,
       (SELECT id FROM subjects WHERE system_id = s.id AND name = 'Викладач'),
       (SELECT id FROM resources WHERE system_id = s.id AND name = 'БД студентів'),
       'WRITE', true
FROM access_systems s
WHERE s.name = 'Інформаційна система університету'
  AND s.owner_id = (SELECT id FROM users WHERE username = 'demo')
  AND NOT EXISTS (
    SELECT 1 FROM permissions p
    WHERE p.system_id = s.id
      AND p.subject_id = (SELECT id FROM subjects WHERE system_id = s.id AND name = 'Викладач')
      AND p.resource_id = (SELECT id FROM resources WHERE system_id = s.id AND name = 'БД студентів')
      AND p.action = 'WRITE');

INSERT INTO permissions (system_id, subject_id, resource_id, action, granted)
SELECT s.id,
       (SELECT id FROM subjects WHERE system_id = s.id AND name = 'Викладач'),
       (SELECT id FROM resources WHERE system_id = s.id AND name = 'Модуль оцінок'),
       'WRITE', true
FROM access_systems s
WHERE s.name = 'Інформаційна система університету'
  AND s.owner_id = (SELECT id FROM users WHERE username = 'demo')
  AND NOT EXISTS (
    SELECT 1 FROM permissions p
    WHERE p.system_id = s.id
      AND p.subject_id = (SELECT id FROM subjects WHERE system_id = s.id AND name = 'Викладач')
      AND p.resource_id = (SELECT id FROM resources WHERE system_id = s.id AND name = 'Модуль оцінок')
      AND p.action = 'WRITE');

INSERT INTO permissions (system_id, subject_id, resource_id, action, granted)
SELECT s.id,
       (SELECT id FROM subjects WHERE system_id = s.id AND name = 'Викладач'),
       (SELECT id FROM resources WHERE system_id = s.id AND name = 'Модуль оцінок'),
       'DELETE', true
FROM access_systems s
WHERE s.name = 'Інформаційна система університету'
  AND s.owner_id = (SELECT id FROM users WHERE username = 'demo')
  AND NOT EXISTS (
    SELECT 1 FROM permissions p
    WHERE p.system_id = s.id
      AND p.subject_id = (SELECT id FROM subjects WHERE system_id = s.id AND name = 'Викладач')
      AND p.resource_id = (SELECT id FROM resources WHERE system_id = s.id AND name = 'Модуль оцінок')
      AND p.action = 'DELETE');

INSERT INTO permissions (system_id, subject_id, resource_id, action, granted)
SELECT s.id,
       (SELECT id FROM subjects WHERE system_id = s.id AND name = 'Викладач'),
       (SELECT id FROM resources WHERE system_id = s.id AND name = 'Навчальні матеріали'),
       'READ', true
FROM access_systems s
WHERE s.name = 'Інформаційна система університету'
  AND s.owner_id = (SELECT id FROM users WHERE username = 'demo')
  AND NOT EXISTS (
    SELECT 1 FROM permissions p
    WHERE p.system_id = s.id
      AND p.subject_id = (SELECT id FROM subjects WHERE system_id = s.id AND name = 'Викладач')
      AND p.resource_id = (SELECT id FROM resources WHERE system_id = s.id AND name = 'Навчальні матеріали')
      AND p.action = 'READ');

INSERT INTO permissions (system_id, subject_id, resource_id, action, granted)
SELECT s.id,
       (SELECT id FROM subjects WHERE system_id = s.id AND name = 'Викладач'),
       (SELECT id FROM resources WHERE system_id = s.id AND name = 'Розклад'),
       'READ', true
FROM access_systems s
WHERE s.name = 'Інформаційна система університету'
  AND s.owner_id = (SELECT id FROM users WHERE username = 'demo')
  AND NOT EXISTS (
    SELECT 1 FROM permissions p
    WHERE p.system_id = s.id
      AND p.subject_id = (SELECT id FROM subjects WHERE system_id = s.id AND name = 'Викладач')
      AND p.resource_id = (SELECT id FROM resources WHERE system_id = s.id AND name = 'Розклад')
      AND p.action = 'READ');

-- Староста: READ на матеріали + READ Звіти
INSERT INTO permissions (system_id, subject_id, resource_id, action, granted)
SELECT s.id,
       (SELECT id FROM subjects WHERE system_id = s.id AND name = 'Староста'),
       (SELECT id FROM resources WHERE system_id = s.id AND name = 'Звіти'),
       'READ', true
FROM access_systems s
WHERE s.name = 'Інформаційна система університету'
  AND s.owner_id = (SELECT id FROM users WHERE username = 'demo')
  AND NOT EXISTS (
    SELECT 1 FROM permissions p
    WHERE p.system_id = s.id
      AND p.subject_id = (SELECT id FROM subjects WHERE system_id = s.id AND name = 'Староста')
      AND p.resource_id = (SELECT id FROM resources WHERE system_id = s.id AND name = 'Звіти')
      AND p.action = 'READ');

-- Курсант: READ на матеріали, розклад, Модуль оцінок, Звіти
INSERT INTO permissions (system_id, subject_id, resource_id, action, granted)
SELECT s.id,
       (SELECT id FROM subjects WHERE system_id = s.id AND name = 'Курсант'),
       r.id, 'READ', true
FROM access_systems s
JOIN resources r ON r.system_id = s.id
WHERE s.name = 'Інформаційна система університету'
  AND s.owner_id = (SELECT id FROM users WHERE username = 'demo')
  AND r.name IN ('Навчальні матеріали','Розклад','Модуль оцінок','Звіти')
  AND NOT EXISTS (
    SELECT 1 FROM permissions p
    WHERE p.system_id = s.id
      AND p.subject_id = (SELECT id FROM subjects WHERE system_id = s.id AND name = 'Курсант')
      AND p.resource_id = r.id AND p.action = 'READ');

-- SoD конфлікти університету
INSERT INTO sod_conflicts (system_id, action_a, resource_a_id, action_b, resource_b_id, description)
SELECT s.id,
       'WRITE', (SELECT id FROM resources WHERE system_id = s.id AND name = 'БД студентів'),
       'DELETE', (SELECT id FROM resources WHERE system_id = s.id AND name = 'Особисті дані'),
       'Несумісно: одночасний доступ на запис до БД студентів та видалення особистих даних'
FROM access_systems s
WHERE s.name = 'Інформаційна система університету'
  AND s.owner_id = (SELECT id FROM users WHERE username = 'demo')
  AND NOT EXISTS (
    SELECT 1 FROM sod_conflicts c
    WHERE c.system_id = s.id
      AND c.action_a = 'WRITE' AND c.action_b = 'DELETE'
      AND c.resource_a_id = (SELECT id FROM resources WHERE system_id = s.id AND name = 'БД студентів')
      AND c.resource_b_id = (SELECT id FROM resources WHERE system_id = s.id AND name = 'Особисті дані'));

INSERT INTO sod_conflicts (system_id, action_a, resource_a_id, action_b, resource_b_id, description)
SELECT s.id,
       'ADMIN', (SELECT id FROM resources WHERE system_id = s.id AND name = 'Модуль оцінок'),
       'READ', (SELECT id FROM resources WHERE system_id = s.id AND name = 'Звіти'),
       'Несумісно: адміністрування оцінок одночасно з читанням звітів'
FROM access_systems s
WHERE s.name = 'Інформаційна система університету'
  AND s.owner_id = (SELECT id FROM users WHERE username = 'demo')
  AND NOT EXISTS (
    SELECT 1 FROM sod_conflicts c
    WHERE c.system_id = s.id
      AND c.action_a = 'ADMIN' AND c.action_b = 'READ'
      AND c.resource_a_id = (SELECT id FROM resources WHERE system_id = s.id AND name = 'Модуль оцінок')
      AND c.resource_b_id = (SELECT id FROM resources WHERE system_id = s.id AND name = 'Звіти'));

-- ===========================================================================
-- SYSTEM 2: Корпоративна CRM (RBAC, LOW resilience — навмисно погана)
-- Багато ADMIN, без ієрархії, порушення SoD
-- ===========================================================================
INSERT INTO access_systems (name, description, model_type, owner_id, created_at, updated_at)
SELECT 'Корпоративна CRM',
       'Велика корпоративна CRM з типовими помилками: надлишок адмінів, неконтрольовані DELETE-привілеї, порушення SoD. Очікується НИЗЬКА стійкість.',
       'RBAC',
       (SELECT id FROM users WHERE username = 'demo'),
       NOW(), NOW()
WHERE EXISTS (SELECT 1 FROM users WHERE username = 'demo')
  AND NOT EXISTS (SELECT 1 FROM access_systems
                  WHERE name = 'Корпоративна CRM'
                    AND owner_id = (SELECT id FROM users WHERE username = 'demo'));

INSERT INTO subjects (system_id, name, type, description, parent_role_id)
SELECT s.id, 'CRM_Admin', 'ROLE', 'Системний адміністратор CRM', NULL
FROM access_systems s
WHERE s.name = 'Корпоративна CRM' AND s.owner_id = (SELECT id FROM users WHERE username = 'demo')
  AND NOT EXISTS (SELECT 1 FROM subjects WHERE system_id = s.id AND name = 'CRM_Admin');

INSERT INTO subjects (system_id, name, type, description, parent_role_id)
SELECT s.id, 'SalesManager', 'ROLE', 'Менеджер з продажів', NULL
FROM access_systems s
WHERE s.name = 'Корпоративна CRM' AND s.owner_id = (SELECT id FROM users WHERE username = 'demo')
  AND NOT EXISTS (SELECT 1 FROM subjects WHERE system_id = s.id AND name = 'SalesManager');

INSERT INTO subjects (system_id, name, type, description, parent_role_id)
SELECT s.id, 'Accountant', 'ROLE', 'Бухгалтер', NULL
FROM access_systems s
WHERE s.name = 'Корпоративна CRM' AND s.owner_id = (SELECT id FROM users WHERE username = 'demo')
  AND NOT EXISTS (SELECT 1 FROM subjects WHERE system_id = s.id AND name = 'Accountant');

INSERT INTO subjects (system_id, name, type, description, parent_role_id)
SELECT s.id, 'Auditor', 'ROLE', 'Внутрішній аудитор', NULL
FROM access_systems s
WHERE s.name = 'Корпоративна CRM' AND s.owner_id = (SELECT id FROM users WHERE username = 'demo')
  AND NOT EXISTS (SELECT 1 FROM subjects WHERE system_id = s.id AND name = 'Auditor');

INSERT INTO subjects (system_id, name, type, description, parent_role_id)
SELECT s.id, 'crm_user_kovalenko', 'USER', 'Коваленко К. — менеджер',
       (SELECT id FROM subjects WHERE system_id = s.id AND name = 'SalesManager')
FROM access_systems s
WHERE s.name = 'Корпоративна CRM' AND s.owner_id = (SELECT id FROM users WHERE username = 'demo')
  AND NOT EXISTS (SELECT 1 FROM subjects WHERE system_id = s.id AND name = 'crm_user_kovalenko');

INSERT INTO subjects (system_id, name, type, description, parent_role_id)
SELECT s.id, 'crm_user_shevchenko', 'USER', 'Шевченко Ш. — менеджер',
       (SELECT id FROM subjects WHERE system_id = s.id AND name = 'SalesManager')
FROM access_systems s
WHERE s.name = 'Корпоративна CRM' AND s.owner_id = (SELECT id FROM users WHERE username = 'demo')
  AND NOT EXISTS (SELECT 1 FROM subjects WHERE system_id = s.id AND name = 'crm_user_shevchenko');

INSERT INTO subjects (system_id, name, type, description, parent_role_id)
SELECT s.id, 'crm_user_bondar', 'USER', 'Бондар Б. — бухгалтер',
       (SELECT id FROM subjects WHERE system_id = s.id AND name = 'Accountant')
FROM access_systems s
WHERE s.name = 'Корпоративна CRM' AND s.owner_id = (SELECT id FROM users WHERE username = 'demo')
  AND NOT EXISTS (SELECT 1 FROM subjects WHERE system_id = s.id AND name = 'crm_user_bondar');

INSERT INTO subjects (system_id, name, type, description, parent_role_id)
SELECT s.id, 'crm_user_root', 'USER', 'root — суперкористувач',
       (SELECT id FROM subjects WHERE system_id = s.id AND name = 'CRM_Admin')
FROM access_systems s
WHERE s.name = 'Корпоративна CRM' AND s.owner_id = (SELECT id FROM users WHERE username = 'demo')
  AND NOT EXISTS (SELECT 1 FROM subjects WHERE system_id = s.id AND name = 'crm_user_root');

-- Resources for CRM
INSERT INTO resources (system_id, name, description, criticality)
SELECT s.id, 'БД клієнтів', 'Персональні дані клієнтів', 'CRITICAL'
FROM access_systems s
WHERE s.name = 'Корпоративна CRM' AND s.owner_id = (SELECT id FROM users WHERE username = 'demo')
  AND NOT EXISTS (SELECT 1 FROM resources WHERE system_id = s.id AND name = 'БД клієнтів');

INSERT INTO resources (system_id, name, description, criticality)
SELECT s.id, 'Платежі', 'Платіжні транзакції', 'CRITICAL'
FROM access_systems s
WHERE s.name = 'Корпоративна CRM' AND s.owner_id = (SELECT id FROM users WHERE username = 'demo')
  AND NOT EXISTS (SELECT 1 FROM resources WHERE system_id = s.id AND name = 'Платежі');

INSERT INTO resources (system_id, name, description, criticality)
SELECT s.id, 'Договори', 'Шаблони та підписані договори', 'HIGH'
FROM access_systems s
WHERE s.name = 'Корпоративна CRM' AND s.owner_id = (SELECT id FROM users WHERE username = 'demo')
  AND NOT EXISTS (SELECT 1 FROM resources WHERE system_id = s.id AND name = 'Договори');

INSERT INTO resources (system_id, name, description, criticality)
SELECT s.id, 'Звіти продажів', 'Аналітичні звіти', 'MEDIUM'
FROM access_systems s
WHERE s.name = 'Корпоративна CRM' AND s.owner_id = (SELECT id FROM users WHERE username = 'demo')
  AND NOT EXISTS (SELECT 1 FROM resources WHERE system_id = s.id AND name = 'Звіти продажів');

INSERT INTO resources (system_id, name, description, criticality)
SELECT s.id, 'Журнал аудиту', 'Audit log', 'CRITICAL'
FROM access_systems s
WHERE s.name = 'Корпоративна CRM' AND s.owner_id = (SELECT id FROM users WHERE username = 'demo')
  AND NOT EXISTS (SELECT 1 FROM resources WHERE system_id = s.id AND name = 'Журнал аудиту');

INSERT INTO resources (system_id, name, description, criticality)
SELECT s.id, 'Каталог послуг', 'Перелік послуг компанії', 'LOW'
FROM access_systems s
WHERE s.name = 'Корпоративна CRM' AND s.owner_id = (SELECT id FROM users WHERE username = 'demo')
  AND NOT EXISTS (SELECT 1 FROM resources WHERE system_id = s.id AND name = 'Каталог послуг');

-- CRM_Admin: ADMIN всюди (M1+M6 будуть високі)
INSERT INTO permissions (system_id, subject_id, resource_id, action, granted)
SELECT s.id, (SELECT id FROM subjects WHERE system_id = s.id AND name = 'CRM_Admin'), r.id, 'ADMIN', true
FROM access_systems s
JOIN resources r ON r.system_id = s.id
WHERE s.name = 'Корпоративна CRM' AND s.owner_id = (SELECT id FROM users WHERE username = 'demo')
  AND NOT EXISTS (
    SELECT 1 FROM permissions p WHERE p.system_id = s.id
      AND p.subject_id = (SELECT id FROM subjects WHERE system_id = s.id AND name = 'CRM_Admin')
      AND p.resource_id = r.id AND p.action = 'ADMIN');

-- SalesManager: WRITE+DELETE на БД клієнтів, WRITE на Договори, READ на Звіти, WRITE на Платежі (← порушення SoD)
INSERT INTO permissions (system_id, subject_id, resource_id, action, granted)
SELECT s.id, (SELECT id FROM subjects WHERE system_id = s.id AND name = 'SalesManager'),
       (SELECT id FROM resources WHERE system_id = s.id AND name = 'БД клієнтів'), 'WRITE', true
FROM access_systems s
WHERE s.name = 'Корпоративна CRM' AND s.owner_id = (SELECT id FROM users WHERE username = 'demo')
  AND NOT EXISTS (SELECT 1 FROM permissions p WHERE p.system_id = s.id
      AND p.subject_id = (SELECT id FROM subjects WHERE system_id = s.id AND name = 'SalesManager')
      AND p.resource_id = (SELECT id FROM resources WHERE system_id = s.id AND name = 'БД клієнтів') AND p.action = 'WRITE');

INSERT INTO permissions (system_id, subject_id, resource_id, action, granted)
SELECT s.id, (SELECT id FROM subjects WHERE system_id = s.id AND name = 'SalesManager'),
       (SELECT id FROM resources WHERE system_id = s.id AND name = 'БД клієнтів'), 'DELETE', true
FROM access_systems s
WHERE s.name = 'Корпоративна CRM' AND s.owner_id = (SELECT id FROM users WHERE username = 'demo')
  AND NOT EXISTS (SELECT 1 FROM permissions p WHERE p.system_id = s.id
      AND p.subject_id = (SELECT id FROM subjects WHERE system_id = s.id AND name = 'SalesManager')
      AND p.resource_id = (SELECT id FROM resources WHERE system_id = s.id AND name = 'БД клієнтів') AND p.action = 'DELETE');

INSERT INTO permissions (system_id, subject_id, resource_id, action, granted)
SELECT s.id, (SELECT id FROM subjects WHERE system_id = s.id AND name = 'SalesManager'),
       (SELECT id FROM resources WHERE system_id = s.id AND name = 'Договори'), 'WRITE', true
FROM access_systems s
WHERE s.name = 'Корпоративна CRM' AND s.owner_id = (SELECT id FROM users WHERE username = 'demo')
  AND NOT EXISTS (SELECT 1 FROM permissions p WHERE p.system_id = s.id
      AND p.subject_id = (SELECT id FROM subjects WHERE system_id = s.id AND name = 'SalesManager')
      AND p.resource_id = (SELECT id FROM resources WHERE system_id = s.id AND name = 'Договори') AND p.action = 'WRITE');

INSERT INTO permissions (system_id, subject_id, resource_id, action, granted)
SELECT s.id, (SELECT id FROM subjects WHERE system_id = s.id AND name = 'SalesManager'),
       (SELECT id FROM resources WHERE system_id = s.id AND name = 'Платежі'), 'WRITE', true
FROM access_systems s
WHERE s.name = 'Корпоративна CRM' AND s.owner_id = (SELECT id FROM users WHERE username = 'demo')
  AND NOT EXISTS (SELECT 1 FROM permissions p WHERE p.system_id = s.id
      AND p.subject_id = (SELECT id FROM subjects WHERE system_id = s.id AND name = 'SalesManager')
      AND p.resource_id = (SELECT id FROM resources WHERE system_id = s.id AND name = 'Платежі') AND p.action = 'WRITE');

INSERT INTO permissions (system_id, subject_id, resource_id, action, granted)
SELECT s.id, (SELECT id FROM subjects WHERE system_id = s.id AND name = 'SalesManager'),
       (SELECT id FROM resources WHERE system_id = s.id AND name = 'Звіти продажів'), 'READ', true
FROM access_systems s
WHERE s.name = 'Корпоративна CRM' AND s.owner_id = (SELECT id FROM users WHERE username = 'demo')
  AND NOT EXISTS (SELECT 1 FROM permissions p WHERE p.system_id = s.id
      AND p.subject_id = (SELECT id FROM subjects WHERE system_id = s.id AND name = 'SalesManager')
      AND p.resource_id = (SELECT id FROM resources WHERE system_id = s.id AND name = 'Звіти продажів') AND p.action = 'READ');

-- Accountant: WRITE+DELETE на Платежі, WRITE на Договори (зайве — порушення SoD), READ на Звіти
INSERT INTO permissions (system_id, subject_id, resource_id, action, granted)
SELECT s.id, (SELECT id FROM subjects WHERE system_id = s.id AND name = 'Accountant'),
       (SELECT id FROM resources WHERE system_id = s.id AND name = 'Платежі'), 'WRITE', true
FROM access_systems s
WHERE s.name = 'Корпоративна CRM' AND s.owner_id = (SELECT id FROM users WHERE username = 'demo')
  AND NOT EXISTS (SELECT 1 FROM permissions p WHERE p.system_id = s.id
      AND p.subject_id = (SELECT id FROM subjects WHERE system_id = s.id AND name = 'Accountant')
      AND p.resource_id = (SELECT id FROM resources WHERE system_id = s.id AND name = 'Платежі') AND p.action = 'WRITE');

INSERT INTO permissions (system_id, subject_id, resource_id, action, granted)
SELECT s.id, (SELECT id FROM subjects WHERE system_id = s.id AND name = 'Accountant'),
       (SELECT id FROM resources WHERE system_id = s.id AND name = 'Платежі'), 'DELETE', true
FROM access_systems s
WHERE s.name = 'Корпоративна CRM' AND s.owner_id = (SELECT id FROM users WHERE username = 'demo')
  AND NOT EXISTS (SELECT 1 FROM permissions p WHERE p.system_id = s.id
      AND p.subject_id = (SELECT id FROM subjects WHERE system_id = s.id AND name = 'Accountant')
      AND p.resource_id = (SELECT id FROM resources WHERE system_id = s.id AND name = 'Платежі') AND p.action = 'DELETE');

INSERT INTO permissions (system_id, subject_id, resource_id, action, granted)
SELECT s.id, (SELECT id FROM subjects WHERE system_id = s.id AND name = 'Accountant'),
       (SELECT id FROM resources WHERE system_id = s.id AND name = 'Договори'), 'WRITE', true
FROM access_systems s
WHERE s.name = 'Корпоративна CRM' AND s.owner_id = (SELECT id FROM users WHERE username = 'demo')
  AND NOT EXISTS (SELECT 1 FROM permissions p WHERE p.system_id = s.id
      AND p.subject_id = (SELECT id FROM subjects WHERE system_id = s.id AND name = 'Accountant')
      AND p.resource_id = (SELECT id FROM resources WHERE system_id = s.id AND name = 'Договори') AND p.action = 'WRITE');

INSERT INTO permissions (system_id, subject_id, resource_id, action, granted)
SELECT s.id, (SELECT id FROM subjects WHERE system_id = s.id AND name = 'Accountant'),
       (SELECT id FROM resources WHERE system_id = s.id AND name = 'Звіти продажів'), 'READ', true
FROM access_systems s
WHERE s.name = 'Корпоративна CRM' AND s.owner_id = (SELECT id FROM users WHERE username = 'demo')
  AND NOT EXISTS (SELECT 1 FROM permissions p WHERE p.system_id = s.id
      AND p.subject_id = (SELECT id FROM subjects WHERE system_id = s.id AND name = 'Accountant')
      AND p.resource_id = (SELECT id FROM resources WHERE system_id = s.id AND name = 'Звіти продажів') AND p.action = 'READ');

-- Auditor: READ всюди + DELETE на журнал аудиту (явне порушення)
INSERT INTO permissions (system_id, subject_id, resource_id, action, granted)
SELECT s.id, (SELECT id FROM subjects WHERE system_id = s.id AND name = 'Auditor'), r.id, 'READ', true
FROM access_systems s
JOIN resources r ON r.system_id = s.id
WHERE s.name = 'Корпоративна CRM' AND s.owner_id = (SELECT id FROM users WHERE username = 'demo')
  AND NOT EXISTS (
    SELECT 1 FROM permissions p WHERE p.system_id = s.id
      AND p.subject_id = (SELECT id FROM subjects WHERE system_id = s.id AND name = 'Auditor')
      AND p.resource_id = r.id AND p.action = 'READ');

INSERT INTO permissions (system_id, subject_id, resource_id, action, granted)
SELECT s.id, (SELECT id FROM subjects WHERE system_id = s.id AND name = 'Auditor'),
       (SELECT id FROM resources WHERE system_id = s.id AND name = 'Журнал аудиту'), 'DELETE', true
FROM access_systems s
WHERE s.name = 'Корпоративна CRM' AND s.owner_id = (SELECT id FROM users WHERE username = 'demo')
  AND NOT EXISTS (SELECT 1 FROM permissions p WHERE p.system_id = s.id
      AND p.subject_id = (SELECT id FROM subjects WHERE system_id = s.id AND name = 'Auditor')
      AND p.resource_id = (SELECT id FROM resources WHERE system_id = s.id AND name = 'Журнал аудиту') AND p.action = 'DELETE');

-- SoD конфлікти CRM (їх має одразу порушити SalesManager та Accountant)
INSERT INTO sod_conflicts (system_id, action_a, resource_a_id, action_b, resource_b_id, description)
SELECT s.id,
       'WRITE', (SELECT id FROM resources WHERE system_id = s.id AND name = 'Договори'),
       'WRITE', (SELECT id FROM resources WHERE system_id = s.id AND name = 'Платежі'),
       'Несумісно: автор договору не повинен мати можливість самостійно виконувати платежі за ним'
FROM access_systems s
WHERE s.name = 'Корпоративна CRM' AND s.owner_id = (SELECT id FROM users WHERE username = 'demo')
  AND NOT EXISTS (
    SELECT 1 FROM sod_conflicts c WHERE c.system_id = s.id
      AND c.action_a = 'WRITE' AND c.action_b = 'WRITE'
      AND c.resource_a_id = (SELECT id FROM resources WHERE system_id = s.id AND name = 'Договори')
      AND c.resource_b_id = (SELECT id FROM resources WHERE system_id = s.id AND name = 'Платежі'));

INSERT INTO sod_conflicts (system_id, action_a, resource_a_id, action_b, resource_b_id, description)
SELECT s.id,
       'READ', (SELECT id FROM resources WHERE system_id = s.id AND name = 'Журнал аудиту'),
       'DELETE', (SELECT id FROM resources WHERE system_id = s.id AND name = 'Журнал аудиту'),
       'Несумісно: одна особа не може бути і читачем, і редактором журналу аудиту'
FROM access_systems s
WHERE s.name = 'Корпоративна CRM' AND s.owner_id = (SELECT id FROM users WHERE username = 'demo')
  AND NOT EXISTS (
    SELECT 1 FROM sod_conflicts c WHERE c.system_id = s.id
      AND c.action_a = 'READ' AND c.action_b = 'DELETE'
      AND c.resource_a_id = (SELECT id FROM resources WHERE system_id = s.id AND name = 'Журнал аудиту')
      AND c.resource_b_id = (SELECT id FROM resources WHERE system_id = s.id AND name = 'Журнал аудиту'));

INSERT INTO sod_conflicts (system_id, action_a, resource_a_id, action_b, resource_b_id, description)
SELECT s.id,
       'DELETE', (SELECT id FROM resources WHERE system_id = s.id AND name = 'БД клієнтів'),
       'WRITE', (SELECT id FROM resources WHERE system_id = s.id AND name = 'Платежі'),
       'Несумісно: видалення клієнта одночасно з можливістю проведення платежу'
FROM access_systems s
WHERE s.name = 'Корпоративна CRM' AND s.owner_id = (SELECT id FROM users WHERE username = 'demo')
  AND NOT EXISTS (
    SELECT 1 FROM sod_conflicts c WHERE c.system_id = s.id
      AND c.action_a = 'DELETE' AND c.action_b = 'WRITE'
      AND c.resource_a_id = (SELECT id FROM resources WHERE system_id = s.id AND name = 'БД клієнтів')
      AND c.resource_b_id = (SELECT id FROM resources WHERE system_id = s.id AND name = 'Платежі'));

-- ===========================================================================
-- SYSTEM 3: ІС обліку матеріально-технічних засобів (MAC, HIGH resilience)
-- Чіткі ролі, мінімум привілеїв, без SoD-конфліктів — еталон
-- ===========================================================================
INSERT INTO access_systems (name, description, model_type, owner_id, created_at, updated_at)
SELECT 'ІС обліку матеріальних засобів',
       'MAC-схема військової ІС обліку: чіткий розподіл ролей, мінімум привілеїв, відсутні порушення SoD. Очікується ВИСОКА стійкість.',
       'MAC',
       (SELECT id FROM users WHERE username = 'demo'),
       NOW(), NOW()
WHERE EXISTS (SELECT 1 FROM users WHERE username = 'demo')
  AND NOT EXISTS (SELECT 1 FROM access_systems
                  WHERE name = 'ІС обліку матеріальних засобів'
                    AND owner_id = (SELECT id FROM users WHERE username = 'demo'));

INSERT INTO subjects (system_id, name, type, description, parent_role_id)
SELECT s.id, 'Командир частини', 'ROLE', 'Командир військової частини', NULL
FROM access_systems s
WHERE s.name = 'ІС обліку матеріальних засобів' AND s.owner_id = (SELECT id FROM users WHERE username = 'demo')
  AND NOT EXISTS (SELECT 1 FROM subjects WHERE system_id = s.id AND name = 'Командир частини');

INSERT INTO subjects (system_id, name, type, description, parent_role_id)
SELECT s.id, 'Начальник служби', 'ROLE', 'Начальник служби забезпечення', NULL
FROM access_systems s
WHERE s.name = 'ІС обліку матеріальних засобів' AND s.owner_id = (SELECT id FROM users WHERE username = 'demo')
  AND NOT EXISTS (SELECT 1 FROM subjects WHERE system_id = s.id AND name = 'Начальник служби');

INSERT INTO subjects (system_id, name, type, description, parent_role_id)
SELECT s.id, 'Матеріально-відповідальний', 'ROLE', 'МВО — обліковець', NULL
FROM access_systems s
WHERE s.name = 'ІС обліку матеріальних засобів' AND s.owner_id = (SELECT id FROM users WHERE username = 'demo')
  AND NOT EXISTS (SELECT 1 FROM subjects WHERE system_id = s.id AND name = 'Матеріально-відповідальний');

INSERT INTO subjects (system_id, name, type, description, parent_role_id)
SELECT s.id, 'mts_user_1', 'USER', 'МВО — Гриценко Г.',
       (SELECT id FROM subjects WHERE system_id = s.id AND name = 'Матеріально-відповідальний')
FROM access_systems s
WHERE s.name = 'ІС обліку матеріальних засобів' AND s.owner_id = (SELECT id FROM users WHERE username = 'demo')
  AND NOT EXISTS (SELECT 1 FROM subjects WHERE system_id = s.id AND name = 'mts_user_1');

INSERT INTO subjects (system_id, name, type, description, parent_role_id)
SELECT s.id, 'mts_user_2', 'USER', 'НС — Олійник О.',
       (SELECT id FROM subjects WHERE system_id = s.id AND name = 'Начальник служби')
FROM access_systems s
WHERE s.name = 'ІС обліку матеріальних засобів' AND s.owner_id = (SELECT id FROM users WHERE username = 'demo')
  AND NOT EXISTS (SELECT 1 FROM subjects WHERE system_id = s.id AND name = 'mts_user_2');

-- Resources MTS
INSERT INTO resources (system_id, name, description, criticality)
SELECT s.id, 'Реєстр озброєння', 'Реєстр стрілецької зброї', 'CRITICAL'
FROM access_systems s
WHERE s.name = 'ІС обліку матеріальних засобів' AND s.owner_id = (SELECT id FROM users WHERE username = 'demo')
  AND NOT EXISTS (SELECT 1 FROM resources WHERE system_id = s.id AND name = 'Реєстр озброєння');

INSERT INTO resources (system_id, name, description, criticality)
SELECT s.id, 'Книга обліку', 'Книга обліку матцінностей', 'HIGH'
FROM access_systems s
WHERE s.name = 'ІС обліку матеріальних засобів' AND s.owner_id = (SELECT id FROM users WHERE username = 'demo')
  AND NOT EXISTS (SELECT 1 FROM resources WHERE system_id = s.id AND name = 'Книга обліку');

INSERT INTO resources (system_id, name, description, criticality)
SELECT s.id, 'Накладні', 'Накладні видачі/повернення', 'MEDIUM'
FROM access_systems s
WHERE s.name = 'ІС обліку матеріальних засобів' AND s.owner_id = (SELECT id FROM users WHERE username = 'demo')
  AND NOT EXISTS (SELECT 1 FROM resources WHERE system_id = s.id AND name = 'Накладні');

INSERT INTO resources (system_id, name, description, criticality)
SELECT s.id, 'Довідник номенклатури', 'Класифікатор', 'LOW'
FROM access_systems s
WHERE s.name = 'ІС обліку матеріальних засобів' AND s.owner_id = (SELECT id FROM users WHERE username = 'demo')
  AND NOT EXISTS (SELECT 1 FROM resources WHERE system_id = s.id AND name = 'Довідник номенклатури');

-- Permissions MTS — мінімум, чітко за рівнем
-- Командир частини: READ всі ресурси (тільки спостереження)
INSERT INTO permissions (system_id, subject_id, resource_id, action, granted)
SELECT s.id, (SELECT id FROM subjects WHERE system_id = s.id AND name = 'Командир частини'), r.id, 'READ', true
FROM access_systems s
JOIN resources r ON r.system_id = s.id
WHERE s.name = 'ІС обліку матеріальних засобів' AND s.owner_id = (SELECT id FROM users WHERE username = 'demo')
  AND NOT EXISTS (
    SELECT 1 FROM permissions p WHERE p.system_id = s.id
      AND p.subject_id = (SELECT id FROM subjects WHERE system_id = s.id AND name = 'Командир частини')
      AND p.resource_id = r.id AND p.action = 'READ');

-- Начальник служби: READ всі + WRITE на Накладні
INSERT INTO permissions (system_id, subject_id, resource_id, action, granted)
SELECT s.id, (SELECT id FROM subjects WHERE system_id = s.id AND name = 'Начальник служби'), r.id, 'READ', true
FROM access_systems s
JOIN resources r ON r.system_id = s.id
WHERE s.name = 'ІС обліку матеріальних засобів' AND s.owner_id = (SELECT id FROM users WHERE username = 'demo')
  AND r.name IN ('Книга обліку', 'Накладні', 'Довідник номенклатури')
  AND NOT EXISTS (
    SELECT 1 FROM permissions p WHERE p.system_id = s.id
      AND p.subject_id = (SELECT id FROM subjects WHERE system_id = s.id AND name = 'Начальник служби')
      AND p.resource_id = r.id AND p.action = 'READ');

INSERT INTO permissions (system_id, subject_id, resource_id, action, granted)
SELECT s.id, (SELECT id FROM subjects WHERE system_id = s.id AND name = 'Начальник служби'),
       (SELECT id FROM resources WHERE system_id = s.id AND name = 'Накладні'), 'WRITE', true
FROM access_systems s
WHERE s.name = 'ІС обліку матеріальних засобів' AND s.owner_id = (SELECT id FROM users WHERE username = 'demo')
  AND NOT EXISTS (SELECT 1 FROM permissions p WHERE p.system_id = s.id
      AND p.subject_id = (SELECT id FROM subjects WHERE system_id = s.id AND name = 'Начальник служби')
      AND p.resource_id = (SELECT id FROM resources WHERE system_id = s.id AND name = 'Накладні') AND p.action = 'WRITE');

-- МВО: READ Книги, WRITE Накладні, READ Довідник
INSERT INTO permissions (system_id, subject_id, resource_id, action, granted)
SELECT s.id, (SELECT id FROM subjects WHERE system_id = s.id AND name = 'Матеріально-відповідальний'),
       (SELECT id FROM resources WHERE system_id = s.id AND name = 'Книга обліку'), 'READ', true
FROM access_systems s
WHERE s.name = 'ІС обліку матеріальних засобів' AND s.owner_id = (SELECT id FROM users WHERE username = 'demo')
  AND NOT EXISTS (SELECT 1 FROM permissions p WHERE p.system_id = s.id
      AND p.subject_id = (SELECT id FROM subjects WHERE system_id = s.id AND name = 'Матеріально-відповідальний')
      AND p.resource_id = (SELECT id FROM resources WHERE system_id = s.id AND name = 'Книга обліку') AND p.action = 'READ');

INSERT INTO permissions (system_id, subject_id, resource_id, action, granted)
SELECT s.id, (SELECT id FROM subjects WHERE system_id = s.id AND name = 'Матеріально-відповідальний'),
       (SELECT id FROM resources WHERE system_id = s.id AND name = 'Накладні'), 'WRITE', true
FROM access_systems s
WHERE s.name = 'ІС обліку матеріальних засобів' AND s.owner_id = (SELECT id FROM users WHERE username = 'demo')
  AND NOT EXISTS (SELECT 1 FROM permissions p WHERE p.system_id = s.id
      AND p.subject_id = (SELECT id FROM subjects WHERE system_id = s.id AND name = 'Матеріально-відповідальний')
      AND p.resource_id = (SELECT id FROM resources WHERE system_id = s.id AND name = 'Накладні') AND p.action = 'WRITE');

INSERT INTO permissions (system_id, subject_id, resource_id, action, granted)
SELECT s.id, (SELECT id FROM subjects WHERE system_id = s.id AND name = 'Матеріально-відповідальний'),
       (SELECT id FROM resources WHERE system_id = s.id AND name = 'Довідник номенклатури'), 'READ', true
FROM access_systems s
WHERE s.name = 'ІС обліку матеріальних засобів' AND s.owner_id = (SELECT id FROM users WHERE username = 'demo')
  AND NOT EXISTS (SELECT 1 FROM permissions p WHERE p.system_id = s.id
      AND p.subject_id = (SELECT id FROM subjects WHERE system_id = s.id AND name = 'Матеріально-відповідальний')
      AND p.resource_id = (SELECT id FROM resources WHERE system_id = s.id AND name = 'Довідник номенклатури') AND p.action = 'READ');

-- SoD: WRITE Накладні vs WRITE Книга обліку (правило є, але не порушене — ніхто не має обох)
INSERT INTO sod_conflicts (system_id, action_a, resource_a_id, action_b, resource_b_id, description)
SELECT s.id,
       'WRITE', (SELECT id FROM resources WHERE system_id = s.id AND name = 'Накладні'),
       'WRITE', (SELECT id FROM resources WHERE system_id = s.id AND name = 'Книга обліку'),
       'Несумісно: МВО не повинен сам коригувати книгу обліку'
FROM access_systems s
WHERE s.name = 'ІС обліку матеріальних засобів' AND s.owner_id = (SELECT id FROM users WHERE username = 'demo')
  AND NOT EXISTS (
    SELECT 1 FROM sod_conflicts c WHERE c.system_id = s.id
      AND c.action_a = 'WRITE' AND c.action_b = 'WRITE'
      AND c.resource_a_id = (SELECT id FROM resources WHERE system_id = s.id AND name = 'Накладні')
      AND c.resource_b_id = (SELECT id FROM resources WHERE system_id = s.id AND name = 'Книга обліку'));
