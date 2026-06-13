package com.naiterui.ehp.bs.doctor.dao;

import com.naiterui.common.repository.hibernate.IEntityDao;
import com.naiterui.ehp.bs.doctor.domain.UserQuestionnaire;

public interface IQuestionnaireDao extends IEntityDao<UserQuestionnaire, Long> {

    /**
     * 根据医生ID，查询填写问卷记录
     * IQuestionnaireDao.getByDoctorId()
     * @author wangchuan
     * @Date 2018年5月30日
     * @since V2.18.0
     * @param doctorId
     * @return
     */
    UserQuestionnaire getByDoctorId(Long doctorId);

}
