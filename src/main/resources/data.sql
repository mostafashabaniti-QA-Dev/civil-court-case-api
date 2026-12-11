-- Synthetic demo data. Every name, case and decision below is invented for the demo.
-- All seeded accounts share the same demo password: Demo#2026!  (see README)

INSERT INTO app_user (username, password_hash, full_name, role, enabled, created_at) VALUES
 ('demo.admin',    '$2a$10$ElVXY9QTkj3S5Uz5IeYt2OSQbkO1JPTi2r74OxaWK.hqZ0dZOzZCi', 'Demo Administrator', 'ADMIN',       TRUE, TIMESTAMP '2026-10-01 08:00:00'),
 ('demo.clerk',    '$2a$10$.XSsY/CoGbSvv1UYvCvgEOCBBgImVw0qr1.nQrvkSD246eFryaB.q', 'Demo Court Clerk',   'COURT_CLERK', TRUE, TIMESTAMP '2026-10-01 08:05:00'),
 ('demo.citizen1', '$2a$10$8egrZhG/b3gZGd2k9UKOuObf7lJPsVy4cIRAjvi2dm8maGJupKPbi', 'Demo Citizen One',   'CITIZEN',     TRUE, TIMESTAMP '2026-10-02 10:00:00'),
 ('demo.citizen2', '$2a$10$f1G1H5fx/y.SYdG235cW2ePa8E4wl6esIeo7p.c7XVhqfDRpJQ26.', 'Demo Citizen Two',   'CITIZEN',     TRUE, TIMESTAMP '2026-10-02 10:10:00'),
 ('demo.judge1',   '$2a$10$MjBnswYSpmCj.4EiGgCZDuJCs2GBljeow5ZygglE2kuxUeX0ilwFa', 'Demo Judge One',     'JUDGE',       TRUE, TIMESTAMP '2026-10-03 09:00:00'),
 ('demo.judge2',   '$2a$10$091Rdwo0QGbQDcj2FenPLu/mgdZRm4pAC2bFd0ZufYY5ioELbxi9a', 'Demo Judge Two',     'JUDGE',       TRUE, TIMESTAMP '2026-10-03 09:05:00');

INSERT INTO court_case (case_number, subject, plaintiff_name, defendant_name, status,
                        assigned_judge_id, created_by_id, created_at, updated_at)
SELECT 'CC-2026-000101', 'Demo dispute over an unpaid invoice', 'Demo Plaintiff A', 'Demo Defendant B',
       'SUBMITTED', NULL, u.id, TIMESTAMP '2026-11-02 09:15:00', TIMESTAMP '2026-11-02 09:15:00'
FROM app_user u WHERE u.username = 'demo.citizen1';

INSERT INTO court_case (case_number, subject, plaintiff_name, defendant_name, status,
                        assigned_judge_id, created_by_id, created_at, updated_at)
SELECT 'CC-2026-000102', 'Demo dispute over a rental deposit', 'Demo Plaintiff A', 'Demo Defendant C',
       'SCHEDULED', j.id, u.id, TIMESTAMP '2026-11-04 11:40:00', TIMESTAMP '2026-11-20 13:00:00'
FROM app_user u, app_user j
WHERE u.username = 'demo.citizen1' AND j.username = 'demo.judge1';

INSERT INTO court_case (case_number, subject, plaintiff_name, defendant_name, status,
                        assigned_judge_id, created_by_id, created_at, updated_at)
SELECT 'CC-2026-000103', 'Demo dispute over a damaged delivery', 'Demo Plaintiff D', 'Demo Defendant E',
       'SUBMITTED', NULL, u.id, TIMESTAMP '2026-11-09 16:05:00', TIMESTAMP '2026-11-09 16:05:00'
FROM app_user u WHERE u.username = 'demo.citizen2';

INSERT INTO court_case (case_number, subject, plaintiff_name, defendant_name, status,
                        assigned_judge_id, created_by_id, created_at, updated_at)
SELECT 'CC-2026-000104', 'Demo dispute over a service contract', 'Demo Plaintiff D', 'Demo Defendant F',
       'DECIDED', j.id, u.id, TIMESTAMP '2026-10-20 08:30:00', TIMESTAMP '2026-11-20 12:00:00'
FROM app_user u, app_user j
WHERE u.username = 'demo.citizen2' AND j.username = 'demo.judge1';

INSERT INTO court_case (case_number, subject, plaintiff_name, defendant_name, status,
                        assigned_judge_id, created_by_id, created_at, updated_at)
SELECT 'CC-2026-000105', 'Demo dispute over a shared property boundary', 'Demo Plaintiff G', 'Demo Defendant H',
       'SCHEDULED', j.id, u.id, TIMESTAMP '2026-11-25 09:00:00', TIMESTAMP '2026-11-26 10:15:00'
FROM app_user u, app_user j
WHERE u.username = 'demo.citizen2' AND j.username = 'demo.judge2';

INSERT INTO hearing (case_id, hearing_date, courtroom, notes, scheduled_by_id, created_at)
SELECT c.id, TIMESTAMP '2026-11-05 09:30:00', 'Courtroom 2', 'First session, both parties present.', u.id,
       TIMESTAMP '2026-10-25 10:00:00'
FROM court_case c, app_user u
WHERE c.case_number = 'CC-2026-000104' AND u.username = 'demo.clerk';

INSERT INTO hearing (case_id, hearing_date, courtroom, notes, scheduled_by_id, created_at)
SELECT c.id, TIMESTAMP '2027-01-28 11:00:00', 'Courtroom 1', 'Evidence review.', u.id,
       TIMESTAMP '2026-11-26 10:15:00'
FROM court_case c, app_user u
WHERE c.case_number = 'CC-2026-000105' AND u.username = 'demo.clerk';

INSERT INTO hearing (case_id, hearing_date, courtroom, notes, scheduled_by_id, created_at)
SELECT c.id, TIMESTAMP '2027-02-10 09:30:00', 'Courtroom 3', 'Witness hearing.', u.id,
       TIMESTAMP '2026-11-20 13:00:00'
FROM court_case c, app_user u
WHERE c.case_number = 'CC-2026-000102' AND u.username = 'demo.clerk';

INSERT INTO decision (case_id, judge_id, summary, decided_at)
SELECT c.id, j.id,
       'Demo decision: the contract is terminated and the defendant pays the demo amount stated in the file. Synthetic text for the demo only.',
       TIMESTAMP '2026-11-20 12:00:00'
FROM court_case c, app_user j
WHERE c.case_number = 'CC-2026-000104' AND j.username = 'demo.judge1';

INSERT INTO audit_log (actor_username, actor_role, action, entity_type, entity_id, details, created_at)
SELECT 'demo.citizen1', 'CITIZEN', 'CASE_CREATED', 'CASE', c.id,
       'Case CC-2026-000101 filed by demo.citizen1', TIMESTAMP '2026-11-02 09:15:00'
FROM court_case c WHERE c.case_number = 'CC-2026-000101';

INSERT INTO audit_log (actor_username, actor_role, action, entity_type, entity_id, details, created_at)
SELECT 'demo.judge1', 'JUDGE', 'DECISION_RECORDED', 'CASE', c.id,
       'Decision recorded by demo.judge1', TIMESTAMP '2026-11-20 12:00:00'
FROM court_case c WHERE c.case_number = 'CC-2026-000104';
