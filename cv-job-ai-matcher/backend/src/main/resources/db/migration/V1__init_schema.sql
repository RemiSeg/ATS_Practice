CREATE TABLE users (
  id BIGSERIAL PRIMARY KEY,
  username VARCHAR(100) UNIQUE NOT NULL,
  password_hash VARCHAR(255) NOT NULL,
  role VARCHAR(30) NOT NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE cv_documents (
  id BIGSERIAL PRIMARY KEY,
  user_id BIGINT NOT NULL REFERENCES users(id),
  file_name VARCHAR(255) NOT NULL,
  extracted_text TEXT NOT NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE job_descriptions (
  id BIGSERIAL PRIMARY KEY,
  created_by_user_id BIGINT NOT NULL REFERENCES users(id),
  title VARCHAR(255) NOT NULL,
  company VARCHAR(255) NOT NULL,
  description_text TEXT NOT NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE match_reports (
  id BIGSERIAL PRIMARY KEY,
  user_id BIGINT NOT NULL REFERENCES users(id),
  cv_document_id BIGINT NOT NULL REFERENCES cv_documents(id),
  job_description_id BIGINT NOT NULL REFERENCES job_descriptions(id),
  overall_score INTEGER,
  matched_skills TEXT,
  missing_skills TEXT,
  strengths TEXT,
  weaknesses TEXT,
  experience_match TEXT,
  education_match TEXT,
  recommendation TEXT,
  ai_explanation TEXT,
  status VARCHAR(30) NOT NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE reviewer_feedback (
  id BIGSERIAL PRIMARY KEY,
  match_report_id BIGINT NOT NULL REFERENCES match_reports(id),
  reviewer_id BIGINT NOT NULL REFERENCES users(id),
  reviewer_score INTEGER,
  reviewer_notes TEXT,
  decision VARCHAR(30) NOT NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
