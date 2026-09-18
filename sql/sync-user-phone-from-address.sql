-- 将收货地址手机号回填到 users.phone（优先默认地址）
UPDATE users u
SET phone = (
  SELECT phone FROM addresses a
  WHERE a.user_id = u.id AND phone IS NOT NULL AND phone != ''
  ORDER BY is_default DESC, updated_at DESC
  LIMIT 1
)
WHERE (u.phone IS NULL OR u.phone = '')
  AND EXISTS (
    SELECT 1 FROM addresses a
    WHERE a.user_id = u.id AND phone IS NOT NULL AND phone != ''
  );
