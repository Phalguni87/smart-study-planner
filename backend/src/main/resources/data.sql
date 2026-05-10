INSERT IGNORE INTO users (id, name, email, password) VALUES
(1, 'Demo Student', 'demo@smartstudy.dev', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy');

INSERT IGNORE INTO subjects (id, name, color, user_id) VALUES
(1, 'Data Structures', '#2563eb', 1),
(2, 'Operating Systems', '#16a34a', 1),
(3, 'Database Systems', '#f97316', 1),
(4, 'Discrete Math', '#9333ea', 1);

INSERT IGNORE INTO timetable (id, day_of_week, start_time, end_time, room, subject_id, user_id) VALUES
(1, 'MONDAY', '09:00:00', '10:00:00', 'A-201', 1, 1),
(2, 'TUESDAY', '11:00:00', '12:00:00', 'Lab-3', 3, 1),
(3, 'WEDNESDAY', '10:00:00', '11:00:00', 'B-102', 2, 1),
(4, 'FRIDAY', '14:00:00', '15:00:00', 'A-201', 4, 1);

INSERT IGNORE INTO assignments (id, title, description, due_date, priority, completed, subject_id, user_id) VALUES
(1, 'AVL tree worksheet', 'Practice rotations and complexity questions.', CURRENT_DATE + INTERVAL 2 DAY, 'HIGH', false, 1, 1),
(2, 'SQL normalization notes', 'Prepare 2NF and 3NF examples.', CURRENT_DATE + INTERVAL 5 DAY, 'MEDIUM', false, 3, 1),
(3, 'Deadlock case study', 'Summarize prevention strategies.', CURRENT_DATE - INTERVAL 1 DAY, 'LOW', true, 2, 1);

INSERT IGNORE INTO attendance (id, total_classes, attended_classes, subject_id, user_id) VALUES
(1, 24, 20, 1, 1),
(2, 22, 15, 2, 1),
(3, 18, 16, 3, 1),
(4, 20, 18, 4, 1);

INSERT IGNORE INTO study_goals (id, title, type, target_hours, completed_hours, target_date, completed, user_id) VALUES
(1, 'Revise graph algorithms', 'DAILY', 2.5, 1.25, CURRENT_DATE, false, 1),
(2, 'Finish OS module 4', 'WEEKLY', 8, 3, CURRENT_DATE + INTERVAL 4 DAY, false, 1),
(3, 'Mock database exam', 'DAILY', 2, 2, CURRENT_DATE - INTERVAL 1 DAY, true, 1);
