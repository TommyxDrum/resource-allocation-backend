
-- DIREZIONI
INSERT INTO directions (code, name)
VALUES ('TEC', 'Tecnologia');

INSERT INTO directions (code, name)
VALUES ('HR', 'Risorse Umane');



--FUNZIONI
INSERT INTO functions (code, name, direction_id)
VALUES ('DEV',
        'Sviluppo',
       SELECT id FROM directions WHERE code = 'TEC');

INSERT INTO functions (code, name, direction_id)
VALUES ('INF',
       'Infrastrutture',
       SELECT id FROM directions WHERE code = 'TEC');

INSERT INTO functions (code, name, direction_id)
VALUES('REC',
    'Selezione',
    SELECT id FROM directions WHERE code = 'HR');



--RISORSE
INSERT INTO resources (
    employee_code, first_name, last_name, category, function_id
)
VALUES (
           'EMP001', 'Anna', 'Rossi', 'Categoria demo',
           (SELECT id FROM functions WHERE code = 'DEV')
       );

INSERT INTO resources (
    employee_code, first_name, last_name, category, function_id
)
VALUES (
           'EMP002', 'Luca', 'Bianchi', 'Categoria demo',
           (SELECT id FROM functions WHERE code = 'DEV')
       );

INSERT INTO resources (
    employee_code, first_name, last_name, category, function_id
)
VALUES (
           'EMP003', 'Sara', 'Verdi', 'Categoria demo',
           (SELECT id FROM functions WHERE code = 'INF')
       );

INSERT INTO resources (
    employee_code, first_name, last_name, category, function_id
)
VALUES(
        'EMP004', 'Monica', 'Gialla', 'Categoria demoo',
    SELECT id FROM functions WHERE code = 'REC'
);




--MACRO-PROCESSI / PROCESSI
INSERT INTO process_nodes (code, name, parent_id) VALUES
                                                      ('TEC', 'Tecnologia', NULL),
                                                      ('ORG', 'Organizzazione', NULL);

INSERT INTO process_nodes (code, name, parent_id) VALUES
                                                      ('DEV', 'Sviluppo software', (SELECT id FROM process_nodes WHERE code = 'TEC')),
                                                      ('INF', 'Infrastrutture',   (SELECT id FROM process_nodes WHERE code = 'TEC')),
                                                      ('FOR', 'Formazione',       (SELECT id FROM process_nodes WHERE code = 'ORG'));


--ATTIVITA'
INSERT INTO activities (code, name, description, process_node_id) VALUES
                                                                      ('ACT-001', 'Revisione del codice', 'Esame delle modifiche prima del rilascio.',
                                                                       (SELECT id FROM process_nodes WHERE code = 'DEV')),
                                                                      ('ACT-002', 'Scrittura dei test', 'Preparazione dei test automatici.',
                                                                       (SELECT id FROM process_nodes WHERE code = 'DEV')),
                                                                      ('ACT-003', 'Monitoraggio server', 'Verifica dello stato dei server.',
                                                                       (SELECT id FROM process_nodes WHERE code = 'INF')),
                                                                      ('ACT-004', 'Preparazione corsi', 'Preparazione del materiale didattico.',
                                                                       (SELECT id FROM process_nodes WHERE code = 'FOR'));

--TIME REPORT
-- Sviluppo
INSERT INTO time_reports (
    report_year,
    report_month,
    function_id,
    status
)
VALUES (
           2026,
           11,
           (SELECT id FROM functions WHERE code = 'DEV'),
           'DRAFT'
       );

-- Infrastrutture
INSERT INTO time_reports (
    report_year,
    report_month,
    function_id,
    status
)
VALUES (
           2026,
           11,
           (SELECT id FROM functions WHERE code = 'INF'),
           'DRAFT'
       );

-- Selezione
INSERT INTO time_reports (
    report_year,
    report_month,
    function_id,
    status
)
VALUES (
           2026,
           11,
           (SELECT id FROM functions WHERE code = 'REC'),
           'DRAFT'
       );

-- Sviluppo
INSERT INTO time_reports (
    report_year,
    report_month,
    function_id,
    status
)
VALUES (
           2026,
           12,
           (SELECT id FROM functions WHERE code = 'DEV'),
           'DRAFT'
       );

-- Infrastrutture
INSERT INTO time_reports (
    report_year,
    report_month,
    function_id,
    status
)
VALUES (
           2026,
           12,
           (SELECT id FROM functions WHERE code = 'INF'),
           'DRAFT'
       );

-- Selezione
INSERT INTO time_reports (
    report_year,
    report_month,
    function_id,
    status
)
VALUES (
           2026,
           12,
           (SELECT id FROM functions WHERE code = 'REC'),
           'DRAFT'
       );

-- Utenze Login
INSERT INTO user_accounts (username, password_hash, role, function_id)
VALUES
    (
        'resp.dev',
        '$2b$10$ghc406m7B8tnMtHWF4f2h.oqw9UvJ/GK4dvthLRFJC5Gj40yRK9nO',
        'RESPONSABILE_FUNZIONE',
        (SELECT id FROM functions WHERE code = 'DEV')
    ),
    (
        'resp.inf',
        '$2b$10$dEMwh5CXKlMeskV4hHw4t.ZxAzi324ueIJRvLfxqrUR9uS2WOCEIa',
        'RESPONSABILE_FUNZIONE',
        (SELECT id FROM functions WHERE code = 'INF')
    ),
    (
        'hro.demo',
        '$2b$10$.hv8Jb7rNkEx0rvcol4IweZSxt1Cbrv5Sgfb1RdLqTtVtGKTwhkVe',
        'HRO',
        NULL
    );
