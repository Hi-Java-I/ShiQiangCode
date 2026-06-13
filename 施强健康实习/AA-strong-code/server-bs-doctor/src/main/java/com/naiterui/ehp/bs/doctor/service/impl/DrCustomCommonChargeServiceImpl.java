package com.naiterui.ehp.bs.doctor.service.impl;

import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.utils.biz.NameUtils;
import com.naiterui.ehp.bs.doctor.dao.IDrCustomCommonChargeDao;
import com.naiterui.ehp.bs.doctor.domain.DrCustomCommonCharge;
import com.naiterui.ehp.bs.doctor.exception.ExceptionCodes;
import com.naiterui.ehp.bs.doctor.service.IDrCustomCommonChargeService;
import com.naiterui.ehp.bs.doctor.utils.LimitValueConfig;
import com.naiterui.ehp.bs.doctor.vo.DrCustomCommonChargeVO;
import com.naiterui.ehp.bs.doctor.vo.LimitValueVO;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;

import java.util.Date;

@Service
public class DrCustomCommonChargeServiceImpl implements IDrCustomCommonChargeService {

    private static final Logger LOGGER = LoggerFactory.getLogger(DrCustomCommonChargeServiceImpl.class);

    @Autowired
    private IDrCustomCommonChargeDao drCustomCommonChargeDao;



    @Override
    public String save(DrCustomCommonChargeVO drCustomCommonChargeVO) {
        try {
            Assert.notNull(drCustomCommonChargeVO, "添加医生常用服务参数为空");
            Assert.hasText(drCustomCommonChargeVO.getProductName(), "产品名称为空");
            Assert.hasText(String.valueOf(drCustomCommonChargeVO.getDoctorId()), "医生ID为空");
            Assert.hasText(String.valueOf(drCustomCommonChargeVO.getPrice()), "价格为空");

            LimitValueVO limitValueVO = LimitValueConfig.getLimitConfig();
            int minCharge = limitValueVO.getCustomChargeAmount().getMin();
            if (drCustomCommonChargeVO.getPrice() < minCharge) {
                throw new BusinessException(ExceptionCodes.PARAM_ERROR);
            }
        } catch (Exception e) {
            LOGGER.debug("--->" + e.getMessage());
            return PublicService.returnValue(ExceptionCodes.PARAM_ERROR);
        }
        DrCustomCommonCharge drCustomCommonCharge = new DrCustomCommonCharge();

        BeanUtils.copyProperties(drCustomCommonChargeVO, drCustomCommonCharge);// 属性赋值
        String productName = drCustomCommonCharge.getProductName();// 产品名称

        String replaceProductName = NameUtils.handleUtf8mb4(productName, "");
        // 如果替换表情后为null
        if (productName.length() != replaceProductName.length() && StringUtils.isBlank(replaceProductName)) {
            return PublicService.returnValue(ExceptionCodes.EMOJI_ERROR);
        }

        drCustomCommonCharge.setProductName(replaceProductName);
        drCustomCommonCharge.setSynopsis(NameUtils.handleUtf8mb4(drCustomCommonCharge.getSynopsis(), ""));
        drCustomCommonCharge.setCreatedAt(new Date());// 创建时间
        drCustomCommonCharge.setCreatedBy("system");// 创建人
        drCustomCommonCharge.setVersion(0);
        // 保存
        drCustomCommonChargeDao.save(drCustomCommonCharge);
        return PublicService.returnValue(ExceptionCodes.SUCCESS);
    }

    @Override
    public String delete(Long id) {
        LOGGER.debug("医生常用服务删除失败,id:{}", id);
        drCustomCommonChargeDao.delete(id);
        return PublicService.returnValue(ExceptionCodes.SUCCESS);
    }

}
