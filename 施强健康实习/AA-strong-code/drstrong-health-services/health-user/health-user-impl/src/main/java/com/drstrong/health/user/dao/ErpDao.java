package com.drstrong.health.user.dao;

import com.drstrong.health.user.vo.erp.BsUserManageDeptVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Set;

@Mapper
public interface ErpDao {
    Set<Long> selectManagementDeptIdSet(@Param("mDept") BsUserManageDeptVO bsUserManageDept);

}
