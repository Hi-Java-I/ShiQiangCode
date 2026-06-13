package com.drstrong.health.im.domain.msg;

import com.drstrong.health.im.domain.msg.IChecker;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SurveyPlan implements IChecker, Serializable {
    private static final long serialVersionUID = 1L;
    /**
     * 随访计划ID
     */
    private Long planRecordId;
    /**
     * 随访计划标题
     */
    private String planTitle;
    /**
     * 随访问卷标题
     */
    private String surveyTitle;
    /**
     * 随访计划类型，1：问诊结束，2：药品签收
     */
    private Integer planType;
    /**
     * 第1天、第2天、第3天。。。
     */
    private List<String> planDetail;

    @Override
    public boolean selfValidate() {
        return true;
    }
}
