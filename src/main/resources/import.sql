-- This file allow to write SQL commands that will be emitted in test and dev.
-- The commands are commented as their support depends of the database
-- insert into myentity (id, field) values(1, 'field-1');
-- insert into myentity (id, field) values(2, 'field-2');
-- insert into myentity (id, field) values(3, 'field-3');
-- alter sequence myentity_seq restart with 4;

INSERT INTO APP_USER (username) values ('chantal');
INSERT INTO APP_USER (username) values ('jannes');

INSERT INTO APP_USER (username) values ('merlin');

INSERT INTO FILEDATA (inGallery, shared, filename, filepath, filetype, owner_username) values (true, false, 'tier.jpg', 'merlin/gallery/','.jpg' ,'merlin');
    /* (false, false, '', 'jannes/files/','' ,'jannes'),
    (false, false, 'testfile.txt', 'jannes/files/','.txt' ,'jannes'),
    (false, false, '', 'jannes/files/folder1/','' ,'jannes'),
    (false, false, 'testfile2.txt', 'jannes/files/folder1/','.txt' ,'jannes'),
    (false, false, '', 'jannes/files/folder1/folder1x2/','' ,'jannes'),
    (false, false, '', 'jannes/gallery/','' ,'jannes'),
    (true, false, 'Berlin.jpg', 'jannes/gallery/','.jpg' ,'jannes');*/
    

-- Mock Tags:
INSERT INTO TAG (tagInhalt) values ('Hund');
INSERT INTO TAG (tagInhalt) values ('Katze');
--INSERT INTO TAG (tagInhalt) values ('Strand');