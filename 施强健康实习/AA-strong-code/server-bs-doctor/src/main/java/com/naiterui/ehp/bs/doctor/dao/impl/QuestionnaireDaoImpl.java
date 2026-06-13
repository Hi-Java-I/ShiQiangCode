package com.naiterui.ehp.bs.doctor.dao.impl;

import java.util.List;

import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Repository;

import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bs.doctor.domain.UserQuestionnaire;
import com.naiterui.ehp.bs.doctor.dao.IQuestionnaireDao;

@Repository
public class QuestionnaireDaoImpl extends DefaultBaseDaoImpl<UserQuestionnaire, Long> implements IQuestionnaireDao {

    @Override
    public UserQuestionnaire getByDoctorId(Long doctorId) {
        List<UserQuestionnaire> list = super.find(" from UserQuestionnaire where doctorId=? ", doctorId);
        if (CollectionUtils.isNotEmpty(list)) {
            return list.get(0);
        }
        return null;
    }
}
