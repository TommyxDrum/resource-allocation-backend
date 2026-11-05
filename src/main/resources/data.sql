INSERT INTO directions (code, name)
VALUES ('TEC', 'Tecnologia');

INSERT INTO directions (code, name)
VALUES ('HR', 'Risorse Umane');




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