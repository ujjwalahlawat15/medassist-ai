-- MedAssist AI - baseline migration (Phase 1).
-- Enables PostgreSQL extensions required by later phases. No business tables yet.
--   pg_trgm : trigram indexes for partial / fuzzy medicine, ingredient and customer search
--   citext  : case-insensitive text for unique emails and names
-- The pgvector extension is added in the RAG phase (see docs/architecture/03-database-design.md §7).

CREATE EXTENSION IF NOT EXISTS pg_trgm;
CREATE EXTENSION IF NOT EXISTS citext;
