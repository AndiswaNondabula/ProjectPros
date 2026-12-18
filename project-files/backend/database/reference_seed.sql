-- Coursework reference content only: careers, courses, universities, requirements and quizzes.
-- This is sample project data, not a current admissions authority.
-- Original accounts, passwords, reset tokens, marks, reports and personal selections are omitted.
SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;
START TRANSACTION;

INSERT INTO `career_options` (`careerID`, `careerOptTitle`, `careerOptDescr`) VALUES
(1, 'Mechatronics Engineer', 'Designs intelligent machines, robotics, and smart systems'),
(2, 'Civil Engineering', 'A civil engineer designs, constructs, and maintains infrastructure projects such as roads, bridges, buildings, and water systems. They ensure these structures are safe, efficient, and sustainable for public use.'),
(3, 'Computer Science', 'A computer scientist studies the theory, design, and development of computer systems and software. They solve complex problems by creating algorithms, programming, and advancing computing technologies.'),
(6, 'Studio Artist', 'You are the visionary and the creator. You design and fabricate unique pieces—such as sculptures, vessels, installations, or jewelry—in your own studio. This involves the entire process, from sketching concepts to firing the kiln or blowing the glass, and finally, marketing and selling your work through galleries, art fairs, online shops, or commissions.'),
(7, 'Architectural Glass Artist', 'You design, fabricate, and often install glass elements for architectural settings. This can include stained glass windows for churches, fused glass backlit walls for hotels, laminated glass partitions for corporate lobbies, or decorative glass tiles. The work is typically commission-based and involves collaborating with architects, designers, and builders.'),
(8, 'Production Glassblower or Gaffer', 'You work as part of a team to reproduce specific designs, often in large quantities. You might be part of a \"hot shop\" crew, taking instructions from a gaffer (the lead glassblower) to gather glass, blow, and shape pieces according to precise specifications. This is common in companies that make high-end drinkware, scientific glassware, or decorative items.'),
(9, 'Mechanical Engineering', 'Focuses on designing and building mechanical systems — from engines and machines to robotics and energy systems.'),
(10, 'Software Development', 'Involves designing, coding, and maintaining applications and systems that power businesses and everyday technology.'),
(12, 'Data Science', 'Combines programming, statistics, and machine learning to analyze data and help organizations make smarter decisions.'),
(13, 'Software Developer', 'Designs, codes, and tests software applications for desktop, web, or mobile platforms. Works with programming languages like Java, Python, or C# to build efficient systems.'),
(14, 'Data Scientist', 'Analyzes and interprets large data sets to uncover insights, build predictive models, and support business decisions using statistics, Python, and machine learning techniques.'),
(15, 'Cybersecurity Analyst', 'Protects computer systems and networks from cyber threats. Monitors activity, investigates breaches, and implements security measures to safeguard information.'),
(16, 'Machine Learning Engineer', 'Builds intelligent systems and predictive models that learn from data. Combines computer science, mathematics, and data analysis to solve real-world problems.'),
(17, 'Web Developer', 'Creates and maintains websites and web applications using front-end technologies like HTML, CSS, and JavaScript, and back-end frameworks like Node.js or Django.'),
(18, 'Cloud Engineer', 'Designs, builds, and maintains cloud-based infrastructure and services using platforms such as AWS, Microsoft Azure, or Google Cloud.'),
(19, 'Marketing Manager', 'Oversees overall marketing strategies, campaigns, and budges.'),
(20, 'Product Marketing Manager', 'Connects product development with customer needs and market trends'),
(21, 'Psychologist', 'Psychologists study how people think, feel, and behave in different situations. They observe, interpret, and record how individuals relate to one another and to their environments. Many psychologists also help people manage mental health issues, improve their well-being, and make positive changes in their lives.'),
(22, 'Therapist', 'A therapist helps people understand themselves.');

INSERT INTO `course` (`courseID`, `courseCode`, `degreeType`, `courseName`) VALUES
(1, 'ENG-BEng-CIVIL', 'BEng', 'Civil Engineering'),
(12, 'SCI-BSC-APM', 'Bsc', 'Applied Mathematics'),
(14, 'SCI-BSC-EE', 'BSc', 'Electrical Engineering'),
(15, 'BA-LAW', 'BA', 'Law'),
(16, 'CS101', 'BSc', 'Computer Science'),
(17, 'SCI-BSC-AP', 'Bsc', 'Applied Mathematics'),
(19, 'BA-ARTS', 'BA', 'Glass Arts'),
(20, 'SCI-BSC-CS', 'BSc', 'Computer Science'),
(21, 'ENG-BENG-MECH', 'BEng', 'Mechanical Engineering'),
(22, 'COM-BCOM-MKT', 'Bcom', 'Marketing Management'),
(23, 'BA-PSYCH', 'BA', 'Psychology'),
(24, 'BMED-PSHYC', 'BMED', 'Psychiatry');

INSERT INTO `course_aps` (`id`, `courseID`, `uniID`, `minAPS`) VALUES
(3, 1, 3, 36);

INSERT INTO `course_bursary` (`id`, `courseID`, `url`) VALUES
(1, 1, 'https://exampl.org/bursary/abc'),
(2, 1, 'https://exampl.org/bursary/abc'),
(13, 14, 'https://www.engineeringbursary.org'),
(14, 14, 'https://www.examplebursary.co.za'),
(15, 15, 'law.co.za'),
(16, 16, 'https://example.org/bursary-a'),
(17, 16, 'https://example.org/bursary-b'),
(18, 17, 'svsgthezt'),
(19, 17, 'aefeff'),
(23, 19, 'https://contemporaryglassart.org/legacy-bursary/'),
(24, 19, 'https://www.visionintransparency-guild.org/for-students/vit-award-application'),
(25, 20, 'https://studytrust.org.za/bursaries/'),
(26, 20, 'https://bbdsoftware.com/jobs/bursary-beyond-programme/'),
(27, 20, 'https://www.csir.co.za/bursaries'),
(28, 20, 'https://www.sasolbursaries.com/welcome/'),
(29, 21, 'https://www.zabursaries.co.za/engineering-bursaries-south-africa/   '),
(30, 21, 'https://www.zabursaries.co.za/science-bursaries-south-africa/'),
(31, 22, 'https://www.nstf.org.za/available-bursaries-undergraduates/ '),
(32, 23, 'https://studentgrowthfoundation.org.za/bursary2025'),
(33, 23, 'https://studentgrowthfoundation.org.za/bursary2025'),
(34, 23, 'https://www.nextgenbursary.co.za/register'),
(35, 24, 'wjirfwj');

INSERT INTO `course_career` (`courseID`, `careerID`) VALUES
(16, 1),
(16, 2),
(16, 3),
(17, 2),
(19, 6),
(19, 7),
(19, 8),
(20, 13),
(20, 15),
(20, 16),
(20, 17),
(20, 18),
(21, 9),
(22, 19),
(22, 20),
(23, 21),
(24, 21),
(24, 22);

INSERT INTO `course_required_subjects` (`courseID`, `subject`, `hasMinimum`, `subjectMinMark`) VALUES
(12, 'Mathematics', 1, 5),
(1, 'Mathematics', 1, 5),
(1, 'English Home Language', 1, 5),
(19, 'Visual Arts', 1, 4),
(22, 'English Home Language', 1, 5),
(20, 'Mathematics', 1, 5),
(20, 'Physical Sciences', 1, 5),
(20, 'English Home Language', 1, 5),
(1, 'Physical Sciences', 1, 5),
(19, 'English Home Language', 0, NULL),
(23, 'English Home Language', 1, 5),
(24, 'English Home Language', 0, NULL);

INSERT INTO `course_requirements` (`uniID`, `courseID`, `minAPS`) VALUES
(3, 1, 28),
(5, 19, 35),
(5, 20, 35),
(7, 19, 35),
(7, 20, 30),
(8, 12, 30),
(8, 19, 35),
(8, 22, 25),
(8, 24, 28),
(9, 22, 30),
(11, 20, 30),
(16, 23, 28);

INSERT INTO `course_university` (`courseID`, `uniID`) VALUES
(1, 3),
(12, 7),
(12, 8),
(14, 5),
(14, 11),
(14, 12),
(14, 14),
(15, 3),
(15, 5),
(15, 8),
(16, 3),
(16, 5),
(17, 3),
(17, 5),
(19, 5),
(19, 8),
(20, 3),
(20, 5),
(20, 7),
(20, 11),
(21, 3),
(21, 9),
(21, 10),
(22, 5),
(22, 8),
(22, 9),
(22, 11),
(23, 16),
(24, 5),
(24, 14);

INSERT INTO `quiz` (`quizID`, `quizTitle`, `quizDescr`, `attemptNo`) VALUES
(1, 'Career Quiz -Aug', 'Andiswas quiz', 1),
(2, 'Career Aptitude Quiz', 'Andiswas Quiz', 1);

INSERT INTO `quiz_question` (`questionID`, `quizID`, `questionText`, `traitMeasured`, `orderIndex`) VALUES
(2, 1, 'I enjoy solving logical puzzles and math problems.', 'Realistic (Hands-On / Technical)', NULL),
(72, 2, 'I like using tools, machines, or equipment to get tasks done.', 'Realistic (Hands-On / Technical)', 2),
(73, 2, 'I feel satisfied when I can see a practical, physical result of my work.', 'Realistic (Hands-On / Technical)', 3),
(75, 2, 'I enjoy figuring out how things work through research or experiments.', 'Investigative (Scientific / Analytical)', 5),
(76, 2, 'I like analyzing data to find patterns or answers.', 'Investigative (Scientific / Analytical)', 6),
(77, 2, 'I am motivated by solving complex problems with logic.', 'Investigative (Scientific / Analytical)', 7),
(78, 2, 'I enjoy creating designs, stories, music, or visual ideas.', 'Artistic (Creative / Design)', 8),
(79, 2, 'I prefer work that allows freedom to try new creative approaches.', 'Artistic (Creative / Design)', 9),
(80, 2, 'I like turning ideas into something original that others can experience.', 'Artistic (Creative / Design)', 10),
(81, 2, 'I feel energized when I help people learn, improve, or feel supported.', 'Social (Helping / Teaching)', 11),
(82, 2, 'I am good at listening and understanding people’s needs.', 'Social (Helping / Teaching)', 12),
(83, 2, 'I enjoy working in roles that make a positive difference in my community.', 'Social (Helping / Teaching)', 13),
(85, 2, 'I enjoy persuading people toward a goal or idea.', 'Enterprising (Business / Leadership)', 15),
(86, 2, 'I feel confident taking the lead on projects or initiatives.', 'Enterprising (Business / Leadership)', 16),
(87, 2, 'I like setting ambitious goals and working with others to achieve them.', 'Enterprising (Business / Leadership)', 17),
(88, 2, 'I keep information, files, or tasks organized and easy to find.', 'Conventional (Organized / Detail-Oriented)', 18),
(89, 2, 'I like following clear procedures to ensure accurate results.', 'Conventional (Organized / Detail-Oriented)', 19),
(90, 2, 'I enjoy planning schedules or checklists to track progress.', 'Conventional (Organized / Detail-Oriented)', 20);

INSERT INTO `university` (`uniID`, `uniName`, `uniType`, `uniSuburb`, `uniCity`, `uniProvince`, `uniPostalCode`, `uniWebsite`) VALUES
(3, 'University of Cape Town', 'Public University', 'Rondebosch', 'Cape Town', 'Western Cape', 7700, 'https://www.uct.ac.za'),
(5, 'Nelson Mandela University', 'Public University', 'Summerstrand', 'Gqeberha', 'Eastern Cape', 6001, 'https://www.mandela.ac.za/'),
(7, 'University of KwaZulu Natal', 'Public University', 'Glenwood', 'Durban', 'KwaZulu Natal', 4041, 'https://ukzn.ac.za/'),
(8, 'Varsity College', 'Private College', 'Sandton', 'Johannesburg', 'Gauteng', 2196, 'https://www.varsitycollege.co.za/'),
(9, 'University of Johannesburg', 'Public University', 'Auckland Park', 'Johannesburg', 'Gauteng', 2006, 'https://www.uj.ac.za'),
(10, 'University of the Free State', 'Public University', 'Park West', 'Bloemfontein', 'Free State', 9301, 'https://www.ufs.ac.za'),
(11, 'North-West University', 'Public University', 'Potchefstroom', 'Potchefstroom', 'North West', 2520, 'https://www.nwu.ac.za'),
(12, 'Cape Peninsula University of Technology', 'University of Technology', 'Zonnebloem', 'Cape Town', 'Western Cape', 8001, 'https://www.cput.ac.za'),
(14, 'Tshwane University of Technology', 'University of Technology', 'Arcadia', 'Pretoria', 'Gauteng', 1, 'https://www.tut.ac.za'),
(15, 'Walter Sisulu University', 'Public University', 'Umtata Part 1', 'Mthatha', 'Eastern Cape', 5099, 'https://www.wsu.ac.za/index.php/en/'),
(16, 'UNISA', 'Distance Learning Institution', 'Muckleneuk', 'Pretoria', 'Gauteng', 2, 'https://www.unisa.ac.za/sites/corporate/default');

COMMIT;
SET FOREIGN_KEY_CHECKS = 1;
