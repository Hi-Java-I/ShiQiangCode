package com.drstrong.health.datasync.service.ehp;


import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.datasync.model.dto.InitPatientProfileBusinessDTO;
import com.drstrong.health.datasync.model.dto.InitPatientProfileSelfDTO;
import com.drstrong.health.datasync.model.dto.SaveOrUpdateProfileSelfDTO;
import com.drstrong.health.datasync.model.ehp.entity.PatientProfile;
import com.drstrong.health.datasync.model.vo.PatientProfileBusinessVO;
import com.drstrong.health.datasync.model.vo.PatientProfileSelfInitVO;

import java.util.List;

public interface IPatientProfileService extends IService<PatientProfile> {

    PatientProfileSelfInitVO initPatientProfileSelfSave(InitPatientProfileSelfDTO dto);

    PatientProfileSelfInitVO saveOrUpdatePatientProfileSelf(SaveOrUpdateProfileSelfDTO dto);

    Integer saveOrUpdatePatientProfileSelfClearCache();

    String initPatientProfileBusiness(InitPatientProfileBusinessDTO dto);

    List<PatientProfileBusinessVO> initPatientProfileBusinessV2(InitPatientProfileBusinessDTO dto);

    List<PatientProfileBusinessVO> queryInitPatientProfileBusinessCount(InitPatientProfileBusinessDTO dto);

}