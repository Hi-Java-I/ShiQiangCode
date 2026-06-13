package com.naiterui.ehp.bs.cms.modules.supervision.service;

import com.naiterui.ehp.bs.cms.common.utils.ResponseEntity;
import com.naiterui.ehp.bs.cms.modules.supervision.utils.HisResponseTO;

/**
 * @Auther: lw
 * @Date: 2020/6/14
 * @Description:
 */
public interface SuperOnceService {
    /**
     * 机构诊疗业务备案接口
     */
    ResponseEntity<HisResponseTO> openOrganBusiness();


    /**
     * 医师诊疗业务开通接口
     * @param doctorID 待开通业务的医师ID
     * @param doctorName 待开通业务的医师姓名
     * @param doctorCertID 待开通的医师身份证号码
     * @return
     */
    ResponseEntity<HisResponseTO> openDoctorBusiness(String doctorID, String doctorName, String doctorCertID);

    /**
     * 诊疗科目开通备案接口
     */
    ResponseEntity<HisResponseTO> openOrganSubject();

    /**
     * 药师诊疗业务开通接口
     */
    ResponseEntity<HisResponseTO> openPharmacistBusiness(String doctorID,String doctorName,String doctorCertID);

    /**
     * 药师诊疗业务开通接口
     */
    ResponseEntity<HisResponseTO> pushUserAgreement();
}