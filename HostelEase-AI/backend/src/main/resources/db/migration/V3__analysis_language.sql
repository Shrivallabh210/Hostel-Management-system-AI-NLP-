ALTER TABLE sentiment_analyses ADD COLUMN language VARCHAR(12) NOT NULL DEFAULT 'en' AFTER model_version;
ALTER TABLE sentiment_analyses MODIFY COLUMN explanation VARCHAR(600);
