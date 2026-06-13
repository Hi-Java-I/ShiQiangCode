package com.naiterui.ehp.bs.cms.modules.chinese.service;

import com.naiterui.ehp.bp.bo.cms.ChineseMedicineAddBO;
import com.naiterui.ehp.bp.bo.cms.ChineseMedicineEditBO;
import com.naiterui.ehp.bp.bo.cms.ConflictBO;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.modules.chinese.model.PageVO;
import com.naiterui.ehp.bs.cms.modules.chinese.vo.ChineseMedicineBOVO;
import com.naiterui.ehp.bs.cms.modules.chinese.vo.ChineseMedicineVO;

import java.util.List;

public interface ChineseMedicineService {

    /**
     * 中药材库分页列表
     */
    PageVO<ChineseMedicineVO> queryPage(int page, int num);

    PageVO<ChineseMedicineBOVO> searchPageList(String code, String name, int page, int num);

    String save(ChineseMedicineAddBO chineseMedicineAddBO) throws BusinessException;

    String update(ChineseMedicineEditBO chineseMedicineEditBO) throws BusinessException;

    String updateStatus(Long id, Integer status) throws BusinessException;

    List<ConflictBO> conflictList(Long id);
}
