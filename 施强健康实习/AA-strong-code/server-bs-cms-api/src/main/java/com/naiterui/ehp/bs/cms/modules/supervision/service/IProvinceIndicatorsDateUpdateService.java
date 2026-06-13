package com.naiterui.ehp.bs.cms.modules.supervision.service;

import com.naiterui.ehp.bs.cms.common.utils.ResponseEntity;
import com.naiterui.ehp.bs.cms.modules.supervision.utils.HisResponseTO;
import com.naiterui.ehp.bs.cms.modules.supervision.vo.*;

import java.util.List;


/**
 * @Auther: lw
 * @Date: 2020/6/17
 * @Description:
 */
public interface IProvinceIndicatorsDateUpdateService {
     
     ResponseEntity<HisResponseTO> uploadUnitIndicators(UnitIndicatorsReq var1);
     
     ResponseEntity<HisResponseTO> pushUserAgreement(OrganProtocolReq var1);

     ResponseEntity<HisResponseTO> uploadDeptIndicators(List<DeptIndicatorsReq> var1);
     
     ResponseEntity<HisResponseTO> uploadDoctorIndicators(List<DoctorIndicatorsReq> var1);

     ResponseEntity<HisResponseTO> uploadConsultIndicators(List<ZiXunIndicatorsReq> var1);
     
     ResponseEntity<HisResponseTO> uploadReferralIndicators(List<FuzhenIndicatorsReq> var1);
     
     ResponseEntity<HisResponseTO> uploadRecipeIndicators(List<RecipeIndicatorsReq> var1);

     ResponseEntity<HisResponseTO> uploadRecipeVerificationIndicators(List<RecipeVerificationIndicatorsReq> var1);
     
     //诊疗科目开通备案接口
     ResponseEntity<HisResponseTO> openOrganSubject(OrganBussReq var1);

     //机构诊疗业务备案接口
     ResponseEntity<HisResponseTO> openOrganBusiness(OrganBusinessReq var1);
     
     ResponseEntity<HisResponseTO> openPharmacistBusiness(DoctorBussReq var1);
     
     //医师诊疗业务开通接口
     ResponseEntity<HisResponseTO> openDoctorBusiness(DoctorBussReq var1);
     
     //评价
     ResponseEntity<HisResponseTO> uploadBusinessInfoAfter(List<BussAfterInfoReq> var1);
     
     ResponseEntity<HisResponseTO> uploadDrugCatalogue(List<DrugCategoryReq> var1);

     ResponseEntity<HisResponseTO> uploadDistributionEnterprises(List<DistributionEnterprisesReq> var1);

}
