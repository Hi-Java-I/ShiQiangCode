package com.naiterui.ehp.bs.cms.modules.supervision.service.impl;

import com.naiterui.ehp.bs.cms.common.utils.ResponseEntity;
import com.naiterui.ehp.bs.cms.modules.supervision.service.IProvinceIndicatorsDateUpdateService;
import com.naiterui.ehp.bs.cms.modules.supervision.utils.HisResponseTO;
import com.naiterui.ehp.bs.cms.modules.supervision.utils.PostUtil;
import com.naiterui.ehp.bs.cms.modules.supervision.vo.*;
import org.springframework.stereotype.Service;

import java.util.List;


/**
 * @Auther: lw
 * @Date: 2020/6/17
 * @Description:
 */
@Service
public class ProvinceIndicatorsDateUpdateServiceImpl implements IProvinceIndicatorsDateUpdateService {
    @Override
    public ResponseEntity<HisResponseTO> uploadUnitIndicators(UnitIndicatorsReq req) {
        return PostUtil.post("uploadUnitIndicators", req);
    }

    @Override
    public ResponseEntity<HisResponseTO> pushUserAgreement(OrganProtocolReq req) {
        return PostUtil.post("pushUserAgreement", req);
    }

    @Override
    public ResponseEntity<HisResponseTO> uploadDeptIndicators(List<DeptIndicatorsReq> req) {
        return PostUtil.post("uploadDeptIndicators", req);
    }

    @Override
    public ResponseEntity<HisResponseTO> uploadDoctorIndicators(List<DoctorIndicatorsReq> req) {
        return PostUtil.post("uploadDoctorIndicators", req);
    }

    @Override
    public ResponseEntity<HisResponseTO> uploadConsultIndicators(List<ZiXunIndicatorsReq> req) {
        return PostUtil.post("uploadConsultIndicators", req);
    }

    @Override
    public ResponseEntity<HisResponseTO> uploadReferralIndicators(List<FuzhenIndicatorsReq> req) {
        return PostUtil.post("uploadReferralIndicators", req);
    }

    @Override
    public ResponseEntity<HisResponseTO> uploadRecipeIndicators(List<RecipeIndicatorsReq> req) {
        return PostUtil.post("uploadRecipeIndicators", req);
    }

    @Override
    public ResponseEntity<HisResponseTO> uploadRecipeVerificationIndicators(List<RecipeVerificationIndicatorsReq> req) {
        return PostUtil.post("uploadRecipeVerificationIndicators", req);
    }

    @Override
    public ResponseEntity<HisResponseTO> openOrganSubject(OrganBussReq req) {
        return PostUtil.post("openOrganSubject", req);
    }

    @Override
    public ResponseEntity<HisResponseTO> openOrganBusiness(OrganBusinessReq req) {
        return PostUtil.post("openOrganBusiness", req);
    }

    @Override
    public ResponseEntity<HisResponseTO> openPharmacistBusiness(DoctorBussReq req) {
        return PostUtil.post("openPharmacistBusiness", req);
    }

    @Override
    public ResponseEntity<HisResponseTO> openDoctorBusiness(DoctorBussReq req) {
        return PostUtil.post("openDoctorBusiness", req);
    }

    @Override
    public ResponseEntity<HisResponseTO> uploadBusinessInfoAfter(List<BussAfterInfoReq> req) {
        return PostUtil.post("uploadBusinessInfoAfter", req);
    }

    @Override
    public ResponseEntity<HisResponseTO> uploadDrugCatalogue(List<DrugCategoryReq> req) {
        return PostUtil.post("uploadDrugCatalogue", req);
    }

    @Override
    public ResponseEntity<HisResponseTO> uploadDistributionEnterprises(List<DistributionEnterprisesReq> req) {
        return PostUtil.post("uploadDistributionEnterprises", req);
    }

}