-- This file allow to write SQL commands that will be emitted in test and dev.
-- The commands are commented as their support depends of the database
-- insert into myentity (id, field) values(1, 'field-1');
-- insert into myentity (id, field) values(2, 'field-2');
-- insert into myentity (id, field) values(3, 'field-3');
-- alter sequence myentity_seq restart with 4;

INSERT INTO APP_USER (username) values ('chantal');
INSERT INTO APP_USER (username) values ('jannes');


-- Mock Tags:
--INSERT INTO TAG (tagInhalt) values ('Urlaub');
--INSERT INTO TAG (tagInhalt) values ('Sommer');
--INSERT INTO TAG (tagInhalt) values ('Strand');