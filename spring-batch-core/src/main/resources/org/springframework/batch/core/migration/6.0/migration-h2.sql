-- Sequence rename is not supported in H2
-- https://github.com/h2database/h2database/issues/417

-- Start the new sequence with the next value of the old sequence
CREATE SEQUENCE BATCH_JOB_INSTANCE_SEQ START WITH (NEXT VALUE FOR BATCH_JOB_SEQ);
DROP SEQUENCE BATCH_JOB_SEQ;
