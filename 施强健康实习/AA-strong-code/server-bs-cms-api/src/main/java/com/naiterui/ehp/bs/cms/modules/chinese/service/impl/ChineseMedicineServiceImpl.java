package com.naiterui.ehp.bs.cms.modules.chinese.service.impl;

import com.naiterui.ehp.bp.bo.cms.ChineseMedicineAddBO;
import com.naiterui.ehp.bp.bo.cms.ChineseMedicineEditBO;
import com.naiterui.ehp.bp.bo.cms.ConflictBO;
import com.naiterui.ehp.bp.constants.ChineseConstant;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.modules.chinese.feign.IB2cFeignClient;
import com.naiterui.ehp.bs.cms.modules.chinese.model.PageVO;
import com.naiterui.ehp.bs.cms.modules.chinese.service.ChineseMedicineService;
import com.naiterui.ehp.bs.cms.modules.chinese.vo.ChineseMedicineBOVO;
import com.naiterui.ehp.bs.cms.modules.chinese.vo.ChineseMedicineVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ChineseMedicineServiceImpl implements ChineseMedicineService {
    @Autowired
    private IB2cFeignClient b2cFeignClient;

    @Override
    public PageVO<ChineseMedicineVO> queryPage(int page, int num) {
        return b2cFeignClient.pageList(page, num).get(0);
    }

    @Override
    public PageVO<ChineseMedicineBOVO> searchPageList(String code, String name, int page, int num) {
        return b2cFeignClient.searchPageList(code,name,page, num).get(0);
    }

    @Override
    public String save(ChineseMedicineAddBO chineseMedicineAddBO) throws BusinessException {
        if (chineseMedicineAddBO.getAliasName().size() > ChineseConstant.ALIAS_NAME_MAX_SIZE) {
            return ChineseConstant.ALIAS_NAME_OVER_SIZE;
        }
        return b2cFeignClient.add(chineseMedicineAddBO);
    }

    @Override
    public String update(ChineseMedicineEditBO chineseMedicineEditBO) throws BusinessException {
        if (chineseMedicineEditBO.getAliasName().size() > ChineseConstant.ALIAS_NAME_MAX_SIZE) {
            return ChineseConstant.ALIAS_NAME_OVER_SIZE;
        }
        return b2cFeignClient.edit(chineseMedicineEditBO);
    }

    @Override
    public String updateStatus(Long id, Integer status) throws BusinessException {
        return b2cFeignClient.updateStatus(id,status);
    }

    @Override
    public List<ConflictBO> conflictList(Long id) {
        return b2cFeignClient.conflictList(id);
    }
}
