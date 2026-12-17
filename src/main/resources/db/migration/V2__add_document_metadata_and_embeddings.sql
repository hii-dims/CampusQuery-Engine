ALTER TABLE documents
    ADD COLUMN IF NOT EXISTS course_code VARCHAR(50);

ALTER TABLE documents
    ADD COLUMN IF NOT EXISTS semester VARCHAR(30);

ALTER TABLE documents
    ADD COLUMN IF NOT EXISTS department VARCHAR(100);

ALTER TABLE documents
    ADD COLUMN IF NOT EXISTS visibility VARCHAR(20);

ALTER TABLE document_chunks
    ADD COLUMN IF NOT EXISTS embedding vector(768);

DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1
        FROM pg_constraint
        WHERE conname = 'documents_visibility_check'
          AND conrelid = 'documents'::regclass
    ) THEN
        ALTER TABLE documents
            ADD CONSTRAINT documents_visibility_check
            CHECK (
                visibility IS NULL
                OR visibility IN ('CAMPUS', 'PRIVATE', 'RESTRICTED')
            );
    END IF;
END $$;
