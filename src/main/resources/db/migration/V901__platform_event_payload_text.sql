-- The JPA event registry entity maps serialized_event as varchar(255),
-- which is too small for real event payloads. Widen it.
ALTER TABLE event_publication ALTER COLUMN serialized_event TYPE TEXT;
