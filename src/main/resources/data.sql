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