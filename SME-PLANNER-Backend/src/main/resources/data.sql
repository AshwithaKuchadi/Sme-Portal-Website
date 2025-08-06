

-- Activities (unchanged)
INSERT IGNORE INTO activity (name,category) VALUES ('Lateral Calendar Training Full Day','Calendar Training');
INSERT IGNORE INTO activity (name,category) VALUES ('Lateral Calendar Training Half Day','Calendar Training');
INSERT IGNORE INTO activity (name,category) VALUES ('Blended Training','Blended');
INSERT IGNORE INTO activity (name,category) VALUES ('Adhoc Training','Adhoc Training');
INSERT IGNORE INTO activity (name,category) VALUES ('Content Development','Content Development');
INSERT IGNORE INTO activity (name,category) VALUES ('Public Hoilday','Time Off');
INSERT IGNORE INTO activity (name,category) VALUES ('Leave','Time Off');
INSERT IGNORE INTO activity (name,category) VALUES ('Evaluation','Evaluation');
INSERT IGNORE INTO activity (name,category) VALUES ('Skill Upgrade','Skill Upgrade');
INSERT IGNORE INTO activity (name,category) VALUES ('Program and Session Planning','Management');
INSERT IGNORE INTO activity (name,category) VALUES ('Others','Miscellaneous');

-- Supervisors with custom IDs
INSERT IGNORE INTO supervisor (id, name, email, password) VALUES (101, 'Koushik', 'koushik@gmail.com', '123456');
INSERT IGNORE INTO supervisor (id, name, email, password) VALUES (102, 'Krishanth', 'krish@gmail.com', '12345');
INSERT IGNORE INTO supervisor (id, name, email, password) VALUES (103, 'Neelima', 'neel@gmail.com', '123');
INSERT IGNORE INTO supervisor (id, name, email, password) VALUES (104, 'Swapna', 'swapna@gamil.com', '1234');
INSERT IGNORE INTO supervisor (id, name, email, password) VALUES (105, 'Sunil Rao', 'sunil@gmail.com', '1233');


ALTER TABLE supervisor AUTO_INCREMENT = 106;
