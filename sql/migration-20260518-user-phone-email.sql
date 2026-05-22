USE exam_system;

SET @db_name = DATABASE();

SET @sql = (
  SELECT IF(
    COUNT(*) = 0,
    'ALTER TABLE sys_user ADD COLUMN phone VARCHAR(20) NULL AFTER real_name',
    'SELECT 1'
  )
  FROM information_schema.columns
  WHERE table_schema = @db_name AND table_name = 'sys_user' AND column_name = 'phone'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = (
  SELECT IF(
    COUNT(*) = 0,
    'ALTER TABLE sys_user ADD COLUMN email VARCHAR(120) NULL AFTER phone',
    'SELECT 1'
  )
  FROM information_schema.columns
  WHERE table_schema = @db_name AND table_name = 'sys_user' AND column_name = 'email'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

UPDATE sys_user
SET phone = username
WHERE role = 'STUDENT' AND phone IS NULL;

UPDATE sys_user
SET phone = '13800000000', email = 'admin@example.com'
WHERE username = 'admin' AND phone IS NULL;
