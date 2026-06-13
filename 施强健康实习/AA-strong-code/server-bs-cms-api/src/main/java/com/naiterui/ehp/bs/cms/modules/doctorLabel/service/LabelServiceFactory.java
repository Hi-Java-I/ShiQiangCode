package com.naiterui.ehp.bs.cms.modules.doctorLabel.service;

import com.naiterui.ehp.bs.cms.common.enums.LabelEnum;
import com.naiterui.ehp.bs.cms.common.utils.SpringContextHolder;
import com.naiterui.ehp.bs.cms.modules.doctorLabel.service.impl.*;

/**
 * 医生标签生成类工厂
 *
 * @author gujiadi@cnstrong.cn
 * @date 2022/1/18
 */
public class LabelServiceFactory {


    private LabelServiceFactory() {
    }

    public static ILabelService getMessage(String msgType) {
        ILabelService labelService = null;
        LabelEnum.LabelTableTypeEnum tableTypeEnum = LabelEnum.LabelTableTypeEnum.getEnumByTableNameType(msgType).get();
        switch (tableTypeEnum) {
            case DL_DOCTOR_SALES:
                labelService = SpringContextHolder.getBean(DlDoctorSalesImpl.class);
                break;
            case DL_INACTIVE_DOCTOR:
                labelService = SpringContextHolder.getBean(DlInactiveDoctorImpl.class);
                break;
            case DL_NEED_RECALL_DOCTOR:
                labelService = SpringContextHolder.getBean(DlNeedRecallDoctorImpl.class);
                break;
            case DL_DOCTOR_UNIT_PRICE:
                labelService = SpringContextHolder.getBean(DlDoctorUnitPriceImpl.class);
                break;
            case DL_DOCTOR_CON_RATE:
                labelService = SpringContextHolder.getBean(DlDoctorConRateImpl.class);
                break;
            default:
                break;
        }
        return labelService;

    }
}
