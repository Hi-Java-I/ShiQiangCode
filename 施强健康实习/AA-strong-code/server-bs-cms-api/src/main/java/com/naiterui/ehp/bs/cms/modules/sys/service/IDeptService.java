package com.naiterui.ehp.bs.cms.modules.sys.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.modules.sys.entity.Dept;

import java.util.List;

/**
 * 部门管理
 */
public interface IDeptService extends IService<Dept> {

    List<Dept> queryList();

    List<Dept> select();

    void delete(long deptId) throws BusinessException;

    List<Long> getIdByPatientId(Long patientId);
}
