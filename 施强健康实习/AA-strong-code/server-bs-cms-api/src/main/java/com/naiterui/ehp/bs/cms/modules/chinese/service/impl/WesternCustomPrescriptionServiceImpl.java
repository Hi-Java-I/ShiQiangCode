package com.naiterui.ehp.bs.cms.modules.chinese.service.impl;

import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.modules.chinese.feign.ICustomPrescriptionFeignClient;
import com.naiterui.ehp.bs.cms.modules.chinese.model.PageVO;
import com.naiterui.ehp.bs.cms.modules.chinese.service.WesternCustomPrescriptionService;
import com.naiterui.ehp.bs.cms.modules.chinese.vo.CommonPrescriptionVO;
import com.naiterui.ehp.bs.cms.modules.chinese.vo.CommonPrescriptonQueryVO;
import com.naiterui.ehp.bs.cms.modules.chinese.vo.DrCommonPrescriptionDetailVO;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;


@Service
public class WesternCustomPrescriptionServiceImpl implements WesternCustomPrescriptionService {

    @Autowired
    private ICustomPrescriptionFeignClient customPrescriptionFeignClient;

    @Override
    public PageVO<CommonPrescriptionVO> queryCommonPrescriptionPage(CommonPrescriptonQueryVO commonPrescriptonQueryVO) throws BusinessException {
        if(commonPrescriptonQueryVO.getPageNo() == null || commonPrescriptonQueryVO.getPageSize() == null){
            commonPrescriptonQueryVO.setPageNo(1);
            commonPrescriptonQueryVO.setPageSize(20);
        }
        PageVO<CommonPrescriptionVO> page = customPrescriptionFeignClient.getWesternPageList(commonPrescriptonQueryVO).get(0);
        List<CommonPrescriptionVO> voLits = page.getResult();
        if(CollectionUtils.isNotEmpty(voLits)){
            for(CommonPrescriptionVO vo : voLits){
                List<DrCommonPrescriptionDetailVO> pVo = vo.getDrCommonPrescriptionDetailVOS();
                if(CollectionUtils.isNotEmpty(pVo)){
                    BigDecimal total = new BigDecimal(0);
                    for(DrCommonPrescriptionDetailVO v : pVo){
                        BigDecimal price = new BigDecimal(v.getSalePrice()).multiply(new BigDecimal(v.getQuantity()));
                        total = total.add(price);
                    }
                    vo.setTotalPrice(total);
                    if(vo.getPrescriptonId()==0){
                        vo.setSourceString("新建");
                    }else {
                        vo.setSourceString("推荐处方("+vo.getPrescriptonId()+")");
                    }
                }
            }
        }
        return PageVO.newBuilder()
                .pageNo(page.getPageNo())
                .pageSize(page.getPageSize())
                .totalCount(page.getTotalCount())
                .result(page.getResult()).build();
    }
}
