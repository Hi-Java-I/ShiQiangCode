package com.naiterui.ehp.bs.doctor.service;

import com.drstrong.health.common.dto.doctor.ConsultationTimeChangeDTO;
import com.drstrong.health.user.dto.response.activity.ActivityRecordResponse;
import com.drstrong.health.user.vo.scale.ScaleCenterSendRecordVO;
import com.naiterui.ehp.bs.doctor.domain.SurveySend;
import com.naiterui.ehp.bs.doctor.dto.DrOutpatientInfoAddDTO;
import com.naiterui.ehp.bs.doctor.dto.DrOutpatientInfoLogDTO;
import com.naiterui.ehp.bs.doctor.vo.survey.SurveyCommonVO;

/**
 * @author zws
 * 操作日志
 */
public interface ILogService {

    /**
     * 调用日志服务，存储随访量表推送操作日志
     *
     * @param surveySend
     */
    void pushSurveyPlanSendLog(SurveySend surveySend, SurveyCommonVO surveyCommonVO);

    /**
     * 出诊时间变更日志
     */
    void pushConsultationTimeChangeLog(ConsultationTimeChangeDTO timeChangeDTO);

    void pushScaleRecordLog(ActivityRecordResponse activityRecordResponse);

    void pushDrOutpatientInfoLog(DrOutpatientInfoLogDTO drOutpatientInfoLogDTO);

    /**
     * 保存日志
     *
     * @param scaleCenterSendRecordVO
     */
    void pushScaleRecordLog(ScaleCenterSendRecordVO scaleCenterSendRecordVO);
}
