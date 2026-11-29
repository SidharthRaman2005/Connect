-- Keep the production tag catalog as versioned data so production has no
-- ApplicationRunner writes on startup.
INSERT INTO tags (category, name, status, created_at, updated_at)
SELECT catalog.category, catalog.name, 'APPROVED', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
FROM (VALUES
    ('SKILL', 'Java'), ('SKILL', 'Python'), ('SKILL', 'C'), ('SKILL', 'C++'),
    ('SKILL', 'JavaScript'), ('SKILL', 'TypeScript'), ('SKILL', 'HTML/CSS'),
    ('SKILL', 'React'), ('SKILL', 'Angular'), ('SKILL', 'Node.js'), ('SKILL', 'Spring Boot'),
    ('SKILL', 'Flutter'), ('SKILL', 'Android'), ('SKILL', 'Machine Learning'),
    ('SKILL', 'Data Science'), ('SKILL', 'SQL'), ('SKILL', 'Cloud Computing'),
    ('SKILL', 'DevOps'), ('SKILL', 'Cybersecurity'), ('SKILL', 'Git'),
    ('SKILL', 'UI/UX Design'), ('SKILL', 'Graphic Design'), ('SKILL', 'Video Editing'),
    ('SKILL', 'Photography'), ('SKILL', 'Photo Editing'), ('SKILL', 'Content Writing'),
    ('SKILL', 'Public Speaking'), ('SKILL', 'Singing'), ('SKILL', 'Guitar'), ('SKILL', 'Piano'),
    ('SKILL', 'Dancing'), ('SKILL', 'Painting'), ('SKILL', 'Sketching'), ('SKILL', 'Chess'),
    ('SKILL', 'Cooking'), ('SKILL', 'Leadership'), ('SKILL', 'Project Management'),
    ('INTEREST', 'Web Development'), ('INTEREST', 'App Development'),
    ('INTEREST', 'Artificial Intelligence'), ('INTEREST', 'Competitive Programming'),
    ('INTEREST', 'Open Source'), ('INTEREST', 'Robotics'), ('INTEREST', 'Internet of Things'),
    ('INTEREST', 'Blockchain'), ('INTEREST', 'Game Development'), ('INTEREST', 'Data Analytics'),
    ('INTEREST', 'Product Design'), ('INTEREST', 'Research'), ('INTEREST', 'Entrepreneurship'),
    ('INTEREST', 'Startups'), ('INTEREST', 'Finance & Investing'), ('INTEREST', 'Music'),
    ('INTEREST', 'Dance'), ('INTEREST', 'Drama & Theatre'), ('INTEREST', 'Photography'),
    ('INTEREST', 'Film & Cinema'), ('INTEREST', 'Painting & Art'), ('INTEREST', 'Creative Writing'),
    ('INTEREST', 'Reading'), ('INTEREST', 'Sports'), ('INTEREST', 'Cricket'), ('INTEREST', 'Football'),
    ('INTEREST', 'Basketball'), ('INTEREST', 'Badminton'), ('INTEREST', 'Table Tennis'),
    ('INTEREST', 'Fitness & Gym'), ('INTEREST', 'Yoga'), ('INTEREST', 'Travel'),
    ('INTEREST', 'Gaming'), ('INTEREST', 'Cooking'), ('INTEREST', 'Volunteering'),
    ('INTEREST', 'Environment & Sustainability'), ('INTEREST', 'Astronomy'),
    ('CLUB', 'Coding Club'), ('CLUB', 'Google Developer Student Club'), ('CLUB', 'IEEE'),
    ('CLUB', 'Robotics Club'), ('CLUB', 'Entrepreneurship Cell'), ('CLUB', 'Cultural Club'),
    ('CLUB', 'Music Club'), ('CLUB', 'Dance Club'), ('CLUB', 'Drama & Theatre Club'),
    ('CLUB', 'Photography Club'), ('CLUB', 'Film Club'), ('CLUB', 'Fine Arts Club'),
    ('CLUB', 'Literary Club'), ('CLUB', 'Debate Society'), ('CLUB', 'Quiz Club'),
    ('CLUB', 'Sports Club'), ('CLUB', 'Fitness Club'), ('CLUB', 'NSS'), ('CLUB', 'NCC'),
    ('CLUB', 'Social Service Club')
) AS catalog(category, name)
ON CONFLICT (category, name) DO NOTHING;
