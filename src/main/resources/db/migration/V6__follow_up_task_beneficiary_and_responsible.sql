-- A follow-up task names its beneficiary by their legal document, as the
-- beneficiary registry and sgt know them, instead of free text, and the person
-- responsible for carrying it out by their staff identity: the objectGUID of
-- their directory account. responsible_id carries no foreign key: people live
-- in staff. Dropping beneficiary_id drops the check that required it too.
ALTER TABLE tasks
    DROP COLUMN beneficiary_id,
    ADD COLUMN beneficiary_document_type VARCHAR(20)
        CHECK (beneficiary_document_type IN ('DNI', 'FOREIGNER_ID_CARD', 'PASSPORT')),
    ADD COLUMN beneficiary_document_number VARCHAR(12),
    ADD COLUMN responsible_id UUID,
    ADD CHECK (kind <> 'BENEFICIARY_FOLLOW_UP' OR (
        beneficiary_document_type IS NOT NULL
        AND beneficiary_document_number IS NOT NULL
        AND responsible_id IS NOT NULL
    ));
