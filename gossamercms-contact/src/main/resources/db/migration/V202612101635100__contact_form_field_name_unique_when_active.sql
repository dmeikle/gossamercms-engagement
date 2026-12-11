DROP INDEX IF EXISTS "idx_contact_form_fields_contactFormId_name";

CREATE UNIQUE INDEX "idx_contact_form_fields_contactFormId_name"
    ON contact_form_fields ("contactFormId", "name")
    WHERE "deletedAt" IS NULL;
