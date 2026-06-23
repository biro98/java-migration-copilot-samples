-- Insert sample todo items
INSERT INTO todo_items (title, description, completed, priority, due_date, created_at, updated_at)
VALUES ('Complete project documentation', 'Write comprehensive documentation for the Todo API project', FALSE, 5, NOW() + INTERVAL '7 days', NOW(), NOW());

INSERT INTO todo_items (title, description, completed, priority, due_date, created_at, updated_at)
VALUES ('Fix UI bugs', 'Address the UI bugs reported in the frontend application', FALSE, 8, NOW() + INTERVAL '2 days', NOW(), NOW());

INSERT INTO todo_items (title, description, completed, priority, due_date, created_at, updated_at)
VALUES ('Review pull requests', 'Review and provide feedback on pending pull requests', TRUE, 7, NOW() - INTERVAL '1 day', NOW() - INTERVAL '2 days', NOW() - INTERVAL '1 day');

INSERT INTO todo_items (title, description, completed, priority, due_date, created_at, updated_at)
VALUES ('Prepare for demo', 'Prepare slides and setup environment for the upcoming demo', FALSE, 9, NOW() + INTERVAL '3 days', NOW(), NOW());

INSERT INTO todo_items (title, description, completed, priority, due_date, created_at, updated_at)
VALUES ('Update dependencies', 'Update project dependencies to the latest versions', TRUE, 4, NOW() - INTERVAL '3 days', NOW() - INTERVAL '4 days', NOW() - INTERVAL '3 days');

INSERT INTO todo_items (title, description, completed, priority, due_date, created_at, updated_at)
VALUES ('Implement search functionality', 'Add search functionality to the application', FALSE, 6, NOW() + INTERVAL '5 days', NOW(), NOW());

INSERT INTO todo_items (title, description, completed, priority, due_date, created_at, updated_at)
VALUES ('Write unit tests', 'Increase test coverage with additional unit tests', FALSE, 7, NOW() + INTERVAL '4 days', NOW(), NOW());

INSERT INTO todo_items (title, description, completed, priority, due_date, created_at, updated_at)
VALUES ('Deploy to production', 'Deploy the latest changes to the production environment', FALSE, 10, NOW() + INTERVAL '10 days', NOW(), NOW());

INSERT INTO todo_items (title, description, completed, priority, due_date, created_at, updated_at)
VALUES ('Create user documentation', 'Write user guides and API documentation', FALSE, 5, NOW() + INTERVAL '8 days', NOW(), NOW());

INSERT INTO todo_items (title, description, completed, priority, due_date, created_at, updated_at)
VALUES ('Code review', 'Perform code review for the recent changes', TRUE, 6, NOW() - INTERVAL '2 days', NOW() - INTERVAL '3 days', NOW() - INTERVAL '2 days');

COMMIT;
