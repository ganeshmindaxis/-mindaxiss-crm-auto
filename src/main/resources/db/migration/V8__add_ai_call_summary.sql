-- V8: Add AI Call Summary and Sentiment columns to call_events
ALTER TABLE call_events ADD COLUMN IF NOT EXISTS ai_summary TEXT;
ALTER TABLE call_events ADD COLUMN IF NOT EXISTS ai_sentiment VARCHAR(50);
ALTER TABLE call_events ADD COLUMN IF NOT EXISTS suggested_stage VARCHAR(50);
ALTER TABLE call_events ADD COLUMN IF NOT EXISTS ai_next_action VARCHAR(255);
