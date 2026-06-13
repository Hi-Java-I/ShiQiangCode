package com.naiterui.ehp.bs.cms.modules.doctorLabel.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.naiterui.ehp.bs.cms.modules.doctorLabel.constants.LabelConstant;
import com.naiterui.ehp.bs.cms.modules.doctorLabel.entity.DlDoctorLabelResultEntity;
import com.naiterui.ehp.bs.cms.modules.doctorLabel.entity.DlInactiveDoctorEntity;
import com.naiterui.ehp.bs.cms.modules.doctorLabel.mapper.DlInactiveDoctorMapper;
import com.naiterui.ehp.bs.cms.modules.doctorLabel.request.GenerateResultRequest;
import com.naiterui.ehp.bs.cms.modules.doctorLabel.service.InactiveDoctorResultService;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class InactiveDoctorResultServiceImpl extends ServiceImpl<DlInactiveDoctorMapper, DlInactiveDoctorEntity>
        implements InactiveDoctorResultService {

    @Override
    public List<DlDoctorLabelResultEntity> getResultList(GenerateResultRequest generateResultRequest) {
        List<DlInactiveDoctorEntity> entityList = this.baseMapper.selectResultList(generateResultRequest.getNowLabelDate(), generateResultRequest.getLabelTemplate());
        if(CollectionUtils.isEmpty(entityList)){
            return Collections.EMPTY_LIST;
        }
        return entityList.stream().map(entity -> {
            DlDoctorLabelResultEntity doctorLabelResultEntity = new DlDoctorLabelResultEntity();
            doctorLabelResultEntity.setLabelId(entity.getLabelId());
            doctorLabelResultEntity.setLabelType(LabelConstant.LABEL_TYPE_SYSTEM);
            doctorLabelResultEntity.setUcDoctorId(0L);
            doctorLabelResultEntity.setDoctorId(entity.getDoctorId());
            doctorLabelResultEntity.setLabelDate(entity.getLabelDate());
            doctorLabelResultEntity.setCreatedBy("system");
            doctorLabelResultEntity.setChangedBy("system");
            return doctorLabelResultEntity;
        }).collect(Collectors.toList());
    }
}
