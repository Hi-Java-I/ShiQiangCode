package com.naiterui.ehp.bs.cms.modules.represent.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.modules.represent.dto.RepresentInfoDTO;
import com.naiterui.ehp.bs.cms.modules.represent.vo.SaveRepresentDeptVO;

/**
 * @Auther: lw
 * @Date: 2020/11/10
 * @Description:
 */
public interface TodoService {
    /**
     * 获取代办代表信息
     * @param pageNo
     * @param pageSize
     * @return
     */
    Page<RepresentInfoDTO> getTodoRepresent(Integer pageNo, Integer pageSize,String searchKey);

    /**
     * 代办添加员工架构保存
     * @param saveRepresentDept
     */
    void saveRepresentDept(SaveRepresentDeptVO saveRepresentDept) throws BusinessException;
}