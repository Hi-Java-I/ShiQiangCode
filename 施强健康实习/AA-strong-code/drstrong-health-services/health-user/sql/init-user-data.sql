-- 获取海南待更新微信wx_union_id的记录数
SELECT
	count(*)
FROM
	patient
WHERE
	wx_union_id = ''
	AND agency_id = 2
	AND flag NOT IN ( 3, 4 );

-- 获取patient表待初始化的记录数
SELECT
	count(*)
FROM
	patient
WHERE
	uc_user_id = 0
	AND wx_union_id <> ''