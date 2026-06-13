package com.naiterui.ehp.bs.cms.modules.recommend.service.impl;

import com.naiterui.ehp.bp.bo.b2c.cms.MedicineRecomAddBO;
import com.naiterui.ehp.bp.bo.b2c.cms.MedicineRecomBO;
import com.naiterui.ehp.bp.bo.b2c.cms.MedicineRecomEditBO;
import com.naiterui.ehp.bp.bo.b2c.cms.MedicineRecomQueryBO;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.vo.PageParamsVO;
import com.naiterui.ehp.bs.cms.modules.chinese.model.PageVO;
import com.naiterui.ehp.bs.cms.modules.recommend.feign.IB2cMedicineRecomFeignClient;
import com.naiterui.ehp.bs.cms.modules.recommend.service.IMedicineRecomService;
import com.naiterui.ehp.bs.cms.modules.recommend.vo.MedicineRecomAddVO;
import com.naiterui.ehp.bs.cms.modules.recommend.vo.MedicineRecomEditVO;
import com.naiterui.ehp.bs.cms.modules.recommend.vo.MedicineRecomQueryVO;
import com.naiterui.ehp.bs.cms.modules.security.utils.UserUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class MedicineRecomServiceImpl implements IMedicineRecomService {

    @Autowired
    private IB2cMedicineRecomFeignClient b2cMedicineRecomFeignClient;

    @Override
    public PageVO<MedicineRecomBO> list(PageParamsVO pageParamsVO, MedicineRecomQueryVO queryVO) throws BusinessException {
        MedicineRecomQueryBO queryBO = new MedicineRecomQueryBO();
        BeanUtils.copyProperties(queryVO, queryBO);
        queryBO.setPageNo(pageParamsVO.getPageNo());
        queryBO.setPageSize(pageParamsVO.getPageSize());
        PageVO<MedicineRecomBO> medicineRecomBOPageVO = b2cMedicineRecomFeignClient.list(queryBO).get(0);
        return medicineRecomBOPageVO;

    }

    @Override
    public void add(MedicineRecomAddVO addVO) throws BusinessException {
        MedicineRecomAddBO addBO = new MedicineRecomAddBO();
        BeanUtils.copyProperties(addVO, addBO);
        addBO.setUserName(UserUtils.getUserName());
        String result = b2cMedicineRecomFeignClient.add(addBO);
        if (StringUtils.isNotBlank(result)) {
            throw new BusinessException(result);
        }
    }

    @Override
    public void update(MedicineRecomEditVO editVO) throws BusinessException {
        MedicineRecomEditBO editBO = new MedicineRecomEditBO();
        BeanUtils.copyProperties(editVO, editBO);
        editBO.setUserName(UserUtils.getUserName());
        String result = b2cMedicineRecomFeignClient.update(editBO);
        if (StringUtils.isNotBlank(result)) {
            throw new BusinessException(result);
        }
    }

    @Override
    public void del(Long id) throws BusinessException {
        String result = b2cMedicineRecomFeignClient.del(id, UserUtils.getUserName());
        if (StringUtils.isNotBlank(result)) {
            throw new BusinessException(result);
        }
    }
}
