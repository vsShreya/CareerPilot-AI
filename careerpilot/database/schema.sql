CREATE TABLE users (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(255) NOT NULL,
  email VARCHAR(255) NOT NULL UNIQUE,
  password VARCHAR(255) NOT NULL,
  created_at TIMESTAMP,
  updated_at TIMESTAMP
);

CREATE TABLE job (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  company VARCHAR(255) NOT NULL,
  job_title VARCHAR(255) NOT NULL,
  job_description TEXT NOT NULL,
  location VARCHAR(255),
  application_date DATE,
  status VARCHAR(32) NOT NULL,
  user_id BIGINT NOT NULL,
  created_at TIMESTAMP,
  updated_at TIMESTAMP,
  FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE resume (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  file_name VARCHAR(255) NOT NULL,
  extracted_text LONGTEXT NOT NULL,
  user_id BIGINT NOT NULL,
  created_at TIMESTAMP,
  FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE resume_analysis (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  resume_id BIGINT NOT NULL,
  job_id BIGINT NOT NULL,
  match_score INT NOT NULL,
  matched_skills TEXT,
  missing_skills TEXT,
  experience_analysis TEXT,
  recommendations TEXT,
  interview_topics TEXT,
  created_at TIMESTAMP,
  FOREIGN KEY (resume_id) REFERENCES resume(id),
  FOREIGN KEY (job_id) REFERENCES job(id)
);

CREATE TABLE interview (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  job_id BIGINT NOT NULL,
  total_score DOUBLE,
  created_at TIMESTAMP,
  completed_at TIMESTAMP,
  status VARCHAR(32) NOT NULL,
  FOREIGN KEY (user_id) REFERENCES users(id),
  FOREIGN KEY (job_id) REFERENCES job(id)
);

CREATE TABLE interview_question (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  interview_id BIGINT NOT NULL,
  question TEXT NOT NULL,
  question_type VARCHAR(32) NOT NULL,
  answer TEXT,
  score DOUBLE,
  strengths TEXT,
  weaknesses TEXT,
  feedback TEXT,
  ideal_answer TEXT,
  FOREIGN KEY (interview_id) REFERENCES interview(id)
);
