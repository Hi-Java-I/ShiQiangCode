package com.naiterui.ehp.bs.recommend.service.strategy.impl;


import com.alibaba.fastjson.JSONObject;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bs.recommend.bean.MedicationRecom;
import com.naiterui.ehp.bs.recommend.dto.ChinesePrescriptionDetailDTO;
import com.naiterui.ehp.bs.recommend.exception.ExceptionCodes;
import com.naiterui.ehp.bs.recommend.mall.MallServicePlus;
import com.naiterui.ehp.bs.recommend.service.strategy.IChinesePrescriptionPriceStrategy;
import com.naiterui.ehp.bs.recommend.util.BigDecimalUtil;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.sub.MedicineDetail;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.sub.Summation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

/**
 * 取消根据处方是否存在订单信息取价格
 */
@Slf4j
@Component("CancelChinesePrescriptionPrice")
public class CancelChinesePrescriptionPriceImpl implements IChinesePrescriptionPriceStrategy {


    @Autowired
    private MallServicePlus mallServicePlus;

    @Override
    public ChinesePrescriptionDetailDTO buildChinesePrescriptionPrice(MedicationRecom medicationRecom) {

        List<MedicineDetail> medicineDetails = JSONObject.parseArray(medicationRecom.getMedicineDetail(), MedicineDetail.class);
        //药品信息
        if (CollectionUtils.isEmpty(medicineDetails)) {
            log.info("处方单商品列表为空：{}", medicationRecom.getId());
            throw new BusinessException(ExceptionCodes.DOCTOR_RECOM_ITEMS_NULL);
        }

        Summation summation = JSONObject.parseObject(medicationRecom.getSummation(), Summation.class);

        //调用商城获取最新价格
        BigDecimal prescriptionAmount = mallServicePlus.getCancelMallMedicationDetailAndSummationByOrder(medicineDetails, summation, medicationRecom.getId(), medicationRecom.getAgencyId(), medicationRecom.getPostsNum());
        return ChinesePrescriptionDetailDTO.builder().summation(summation).medicineDetails(medicineDetails).prescriptionAmount(BigDecimalUtil.F2Y(prescriptionAmount)).build();
    }
}
