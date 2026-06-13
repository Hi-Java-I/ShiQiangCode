package com.drstrong.health.im.domain.msg;

import com.drstrong.health.im.domain.msg.IChecker;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SurveyForm implements IChecker, Serializable {
    private static final long serialVersionUID = 1L;
    /**
     * 随访表单记录Id
     */
    private Long formRecordId;
    
    /**
     * 随访表单发送记录Id
     */
    private Long formSendId;
    
    /**
     * 随访表单标题
     */
    private String formTitle;
    /**
     * 随访表单链接(金数据)
     */
    private String formUrl;
    /**
     * 随访表单发送类型（1、随访计划发送，2、问卷发送）
     */
    private Integer sendType;
    /**
     * 随访表单发送时间
     */
    private Long formTime;

    @Override
    public boolean selfValidate() {
        return true;
    }
}
