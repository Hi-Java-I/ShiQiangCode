#####根据部门获取医生和医药代表关系#####
busDocRelationList = employeeSalesMapper.selectRepreDoctorRelation(deptId);
RedisUtil.valueOps().setObject(CacheConstants.RE_DOCTOR + deptId,busDocRelationList);