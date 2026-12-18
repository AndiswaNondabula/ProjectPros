-- CareerPath database structure extracted from the final submission.
-- Import into a new, empty local database. No original user records are included.
SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

CREATE TABLE `academicrecord` (
  `recordID` int(11) NOT NULL,
  `username` varchar(50) NOT NULL,
  `subject` varchar(100) NOT NULL,
  `marks` int(11) NOT NULL,
  `APS` int(11) DEFAULT NULL,
  `apsPoint` int(11) DEFAULT NULL
);

CREATE TABLE `admin` (
  `username` varchar(50) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE `aps_report` (
  `reportID` int(11) NOT NULL,
  `username` varchar(50) NOT NULL,
  `total_aps` int(11) NOT NULL,
  `report_text` text NOT NULL,
  `generated_date` datetime DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE `career_choice` (
  `careerID` int(11) NOT NULL,
  `username` varchar(50) NOT NULL,
  `bookmarkDate` datetime DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE `career_options` (
  `careerID` int(11) NOT NULL,
  `careerOptTitle` varchar(100) NOT NULL,
  `careerOptDescr` text DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE `course` (
  `courseID` int(10) UNSIGNED NOT NULL,
  `courseCode` varchar(40) NOT NULL,
  `degreeType` varchar(255) NOT NULL,
  `courseName` varchar(100) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE `course_aps` (
  `id` int(11) NOT NULL,
  `courseID` int(10) UNSIGNED NOT NULL,
  `uniID` int(10) UNSIGNED NOT NULL,
  `minAPS` int(11) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE `course_bookmark` (
  `bookmarkID` int(11) NOT NULL,
  `username` varchar(50) DEFAULT NULL,
  `courseID` int(11) UNSIGNED DEFAULT NULL,
  `bookmarkDate` date DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE `course_bursary` (
  `id` int(10) UNSIGNED NOT NULL,
  `courseID` int(10) UNSIGNED NOT NULL,
  `url` varchar(255) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE `course_career` (
  `courseID` int(10) UNSIGNED NOT NULL,
  `careerID` int(11) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE `course_required_subjects` (
  `courseID` int(10) UNSIGNED NOT NULL,
  `subject` varchar(100) DEFAULT NULL,
  `hasMinimum` tinyint(1) NOT NULL DEFAULT 0,
  `subjectMinMark` int(11) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE `course_requirements` (
  `uniID` int(10) UNSIGNED NOT NULL,
  `courseID` int(10) UNSIGNED NOT NULL,
  `minAPS` int(11) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE `course_university` (
  `courseID` int(10) UNSIGNED NOT NULL,
  `uniID` int(10) UNSIGNED NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE `password_resets` (
  `id` int(11) NOT NULL,
  `username` varchar(50) NOT NULL,
  `token` varchar(64) NOT NULL,
  `expires_at` datetime NOT NULL,
  `created_at` datetime DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE `quiz` (
  `quizID` int(11) NOT NULL,
  `quizTitle` varchar(100) NOT NULL,
  `quizDescr` text DEFAULT NULL,
  `attemptNo` int(11) DEFAULT 1
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE `quiz_answer` (
  `answerID` int(11) NOT NULL,
  `reportID` int(11) NOT NULL,
  `questionID` int(11) NOT NULL,
  `answerValue` int(11) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE `quiz_question` (
  `questionID` int(11) NOT NULL,
  `quizID` int(11) NOT NULL,
  `questionText` text NOT NULL,
  `traitMeasured` varchar(50) NOT NULL,
  `orderIndex` int(11) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE `quiz_report` (
  `reportID` int(11) NOT NULL,
  `username` varchar(50) NOT NULL,
  `quizID` int(11) NOT NULL,
  `score` int(11) NOT NULL,
  `attemptNo` int(11) DEFAULT 1,
  `reportText` text DEFAULT NULL,
  `completionDate` datetime DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE `student` (
  `username` varchar(50) NOT NULL,
  `grade` int(11) NOT NULL,
  `recordID` int(11) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE `student_aps` (
  `username` varchar(50) NOT NULL,
  `aps` int(11) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE `student_university` (
  `uniID` int(10) UNSIGNED NOT NULL,
  `username` varchar(50) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE `university` (
  `uniID` int(10) UNSIGNED NOT NULL,
  `uniName` varchar(100) NOT NULL,
  `uniType` varchar(100) NOT NULL,
  `uniSuburb` varchar(255) NOT NULL,
  `uniCity` varchar(50) NOT NULL,
  `uniProvince` varchar(50) NOT NULL,
  `uniPostalCode` int(11) NOT NULL,
  `uniWebsite` varchar(255) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE `user` (
  `username` varchar(50) NOT NULL,
  `password` varchar(255) NOT NULL,
  `firstName` varchar(50) NOT NULL,
  `lastName` varchar(50) NOT NULL,
  `email` varchar(100) NOT NULL,
  `phoneNo` varchar(20) NOT NULL,
  `userDoB` date NOT NULL,
  `userType` enum('Student','Admin') NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

ALTER TABLE `academicrecord`
  ADD PRIMARY KEY (`recordID`),
  ADD KEY `username` (`username`);

ALTER TABLE `admin`
  ADD PRIMARY KEY (`username`);

ALTER TABLE `aps_report`
  ADD PRIMARY KEY (`reportID`),
  ADD KEY `idx_aps_report_username` (`username`);

ALTER TABLE `career_choice`
  ADD PRIMARY KEY (`careerID`,`username`),
  ADD KEY `username` (`username`);

ALTER TABLE `career_options`
  ADD PRIMARY KEY (`careerID`);

ALTER TABLE `course`
  ADD PRIMARY KEY (`courseID`);

ALTER TABLE `course_aps`
  ADD PRIMARY KEY (`id`),
  ADD KEY `courseID` (`courseID`),
  ADD KEY `uniID` (`uniID`);

ALTER TABLE `course_bookmark`
  ADD PRIMARY KEY (`bookmarkID`),
  ADD UNIQUE KEY `uq_course_bookmark` (`username`,`courseID`),
  ADD KEY `fk_cb_user_idx` (`username`),
  ADD KEY `fk_cb_course_idx` (`courseID`);

ALTER TABLE `course_bursary`
  ADD PRIMARY KEY (`id`),
  ADD KEY `idx_cb_course` (`courseID`);

ALTER TABLE `course_career`
  ADD PRIMARY KEY (`courseID`,`careerID`),
  ADD KEY `fk_cc_career` (`careerID`);

ALTER TABLE `course_required_subjects`
  ADD KEY `courseID` (`courseID`);

ALTER TABLE `course_requirements`
  ADD PRIMARY KEY (`uniID`,`courseID`),
  ADD KEY `courseID` (`courseID`);

ALTER TABLE `course_university`
  ADD PRIMARY KEY (`courseID`,`uniID`),
  ADD KEY `fk_cu_uni` (`uniID`);

ALTER TABLE `password_resets`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `uniq_username` (`username`),
  ADD KEY `idx_token` (`token`),
  ADD KEY `idx_password_resets_username` (`username`);

ALTER TABLE `quiz`
  ADD PRIMARY KEY (`quizID`);

ALTER TABLE `quiz_answer`
  ADD PRIMARY KEY (`answerID`),
  ADD KEY `reportID` (`reportID`),
  ADD KEY `questionID` (`questionID`);

ALTER TABLE `quiz_question`
  ADD PRIMARY KEY (`questionID`),
  ADD KEY `quizID` (`quizID`);

ALTER TABLE `quiz_report`
  ADD PRIMARY KEY (`reportID`),
  ADD KEY `username` (`username`),
  ADD KEY `quizID` (`quizID`),
  ADD KEY `idx_quiz_report_username` (`username`);

ALTER TABLE `student`
  ADD PRIMARY KEY (`username`);

ALTER TABLE `student_aps`
  ADD PRIMARY KEY (`username`),
  ADD KEY `idx_student_aps_username` (`username`);

ALTER TABLE `student_university`
  ADD PRIMARY KEY (`uniID`,`username`),
  ADD KEY `username` (`username`);

ALTER TABLE `university`
  ADD PRIMARY KEY (`uniID`);

ALTER TABLE `user`
  ADD PRIMARY KEY (`username`),
  ADD UNIQUE KEY `email` (`email`),
  ADD UNIQUE KEY `phoneNo` (`phoneNo`);

ALTER TABLE `academicrecord`
  MODIFY `recordID` int(11) NOT NULL AUTO_INCREMENT;

ALTER TABLE `aps_report`
  MODIFY `reportID` int(11) NOT NULL AUTO_INCREMENT;

ALTER TABLE `career_options`
  MODIFY `careerID` int(11) NOT NULL AUTO_INCREMENT;

ALTER TABLE `course`
  MODIFY `courseID` int(10) UNSIGNED NOT NULL AUTO_INCREMENT;

ALTER TABLE `course_aps`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT;

ALTER TABLE `course_bookmark`
  MODIFY `bookmarkID` int(11) NOT NULL AUTO_INCREMENT;

ALTER TABLE `course_bursary`
  MODIFY `id` int(10) UNSIGNED NOT NULL AUTO_INCREMENT;

ALTER TABLE `password_resets`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT;

ALTER TABLE `quiz`
  MODIFY `quizID` int(11) NOT NULL AUTO_INCREMENT;

ALTER TABLE `quiz_answer`
  MODIFY `answerID` int(11) NOT NULL AUTO_INCREMENT;

ALTER TABLE `quiz_question`
  MODIFY `questionID` int(11) NOT NULL AUTO_INCREMENT;

ALTER TABLE `quiz_report`
  MODIFY `reportID` int(11) NOT NULL AUTO_INCREMENT;

ALTER TABLE `university`
  MODIFY `uniID` int(10) UNSIGNED NOT NULL AUTO_INCREMENT;

ALTER TABLE `academicrecord`
  ADD CONSTRAINT `fk_academicrecord_student_username` FOREIGN KEY (`username`) REFERENCES `student` (`username`) ON UPDATE CASCADE;

ALTER TABLE `admin`
  ADD CONSTRAINT `fk_admin_user_username` FOREIGN KEY (`username`) REFERENCES `user` (`username`) ON UPDATE CASCADE;

ALTER TABLE `aps_report`
  ADD CONSTRAINT `fk_aps_report_user` FOREIGN KEY (`username`) REFERENCES `user` (`username`) ON DELETE CASCADE ON UPDATE CASCADE;

ALTER TABLE `career_choice`
  ADD CONSTRAINT `career_choice_ibfk_1` FOREIGN KEY (`careerID`) REFERENCES `career_options` (`careerID`) ON DELETE CASCADE,
  ADD CONSTRAINT `fk_career_choice_user_username` FOREIGN KEY (`username`) REFERENCES `user` (`username`) ON UPDATE CASCADE;

ALTER TABLE `course_aps`
  ADD CONSTRAINT `course_aps_ibfk_1` FOREIGN KEY (`courseID`) REFERENCES `course` (`courseID`),
  ADD CONSTRAINT `course_aps_ibfk_2` FOREIGN KEY (`uniID`) REFERENCES `university` (`uniID`);

ALTER TABLE `course_bookmark`
  ADD CONSTRAINT `fk_course_bookmark_user_username` FOREIGN KEY (`username`) REFERENCES `user` (`username`) ON UPDATE CASCADE,
  ADD CONSTRAINT `fk_coursebookmark_course` FOREIGN KEY (`courseID`) REFERENCES `course` (`courseID`) ON DELETE CASCADE ON UPDATE CASCADE;

ALTER TABLE `course_bursary`
  ADD CONSTRAINT `fk_cb_course` FOREIGN KEY (`courseID`) REFERENCES `course` (`courseID`) ON DELETE CASCADE ON UPDATE CASCADE;

ALTER TABLE `course_career`
  ADD CONSTRAINT `fk_cc_career` FOREIGN KEY (`careerID`) REFERENCES `career_options` (`careerID`) ON DELETE CASCADE ON UPDATE CASCADE,
  ADD CONSTRAINT `fk_cc_course` FOREIGN KEY (`courseID`) REFERENCES `course` (`courseID`) ON DELETE CASCADE ON UPDATE CASCADE;

ALTER TABLE `course_required_subjects`
  ADD CONSTRAINT `course_required_subjects_ibfk_1` FOREIGN KEY (`courseID`) REFERENCES `course_requirements` (`courseID`);

ALTER TABLE `course_requirements`
  ADD CONSTRAINT `course_req_course_fk` FOREIGN KEY (`courseID`) REFERENCES `course` (`courseID`) ON DELETE CASCADE ON UPDATE CASCADE,
  ADD CONSTRAINT `course_req_university_fk` FOREIGN KEY (`uniID`) REFERENCES `university` (`uniID`) ON DELETE CASCADE ON UPDATE CASCADE;

ALTER TABLE `course_university`
  ADD CONSTRAINT `fk_cu_course` FOREIGN KEY (`courseID`) REFERENCES `course` (`courseID`) ON DELETE CASCADE ON UPDATE CASCADE,
  ADD CONSTRAINT `fk_cu_uni` FOREIGN KEY (`uniID`) REFERENCES `university` (`uniID`) ON DELETE CASCADE ON UPDATE CASCADE;

ALTER TABLE `password_resets`
  ADD CONSTRAINT `fk_password_resets_user` FOREIGN KEY (`username`) REFERENCES `user` (`username`) ON DELETE CASCADE ON UPDATE CASCADE;

ALTER TABLE `quiz_answer`
  ADD CONSTRAINT `fk_answer_question` FOREIGN KEY (`questionID`) REFERENCES `quiz_question` (`questionID`) ON DELETE CASCADE,
  ADD CONSTRAINT `fk_report` FOREIGN KEY (`reportID`) REFERENCES `quiz_report` (`reportID`) ON DELETE CASCADE;

ALTER TABLE `quiz_question`
  ADD CONSTRAINT `quiz_question_ibfk_1` FOREIGN KEY (`quizID`) REFERENCES `quiz` (`quizID`) ON DELETE CASCADE;

ALTER TABLE `quiz_report`
  ADD CONSTRAINT `fk_quiz_report_user` FOREIGN KEY (`username`) REFERENCES `user` (`username`) ON DELETE CASCADE ON UPDATE CASCADE;

ALTER TABLE `student`
  ADD CONSTRAINT `fk_student_user_username` FOREIGN KEY (`username`) REFERENCES `user` (`username`) ON UPDATE CASCADE;

ALTER TABLE `student_aps`
  ADD CONSTRAINT `fk_student_aps_user` FOREIGN KEY (`username`) REFERENCES `user` (`username`) ON DELETE CASCADE ON UPDATE CASCADE;

ALTER TABLE `student_university`
  ADD CONSTRAINT `fk_student_university_student_username` FOREIGN KEY (`username`) REFERENCES `student` (`username`) ON UPDATE CASCADE,
  ADD CONSTRAINT `student_university_ibfk_1` FOREIGN KEY (`uniID`) REFERENCES `university` (`uniID`) ON DELETE CASCADE ON UPDATE CASCADE;

SET FOREIGN_KEY_CHECKS = 1;
