package com.drstrong.health.common.im;

import com.drstrong.health.common.im.support.ImMessage;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 医生指导意见（患者填完随访问卷后医生填写的指导意见） 23004
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DoctorGuidanceMessage implements ImMessage{
    /**
     * 随访表单记录Id
     */
    private Long formRecordId;
    /**
     * 指导意见内容
     */
    private String guidance;
}
