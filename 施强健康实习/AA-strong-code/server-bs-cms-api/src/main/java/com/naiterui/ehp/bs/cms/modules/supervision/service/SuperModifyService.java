package com.naiterui.ehp.bs.cms.modules.supervision.service;

import com.naiterui.ehp.bs.cms.common.utils.ResponseEntity;
import com.naiterui.ehp.bs.cms.modules.supervision.utils.HisResponseTO;
import com.naiterui.ehp.bs.cms.modules.supervision.vo.DrugCategoryReq;
import com.naiterui.ehp.bs.cms.modules.user.bo.record.RecordInfoBO;

import java.util.List;

/**
 * @Auther: lw
 * @Date: 2020/6/13
 * @Description:
 */
public interface SuperModifyService {
    /**
     * 机构信息推送接口
     */
    ResponseEntity<HisResponseTO> uploadUnitIndicators();

    /**
     * 诊疗科室信息推送接口
     */
    ResponseEntity<HisResponseTO> uploadDeptIndicators();

    /**
     * 医疗人员信息推送接口
     */
    ResponseEntity<HisResponseTO> uploadDoctorIndicators(RecordInfoBO recordInfo);
    
    /**
     * 互联网医院用户协议推送接口
     */
    ResponseEntity<HisResponseTO> uploadDrugCatalogue(List<DrugCategoryReq> list);

    /**
     * 各互联网医院，线上处方配送药企（店）信息进行推送上传
     */
    ResponseEntity<HisResponseTO> uploadDistributionEnterprises();
}