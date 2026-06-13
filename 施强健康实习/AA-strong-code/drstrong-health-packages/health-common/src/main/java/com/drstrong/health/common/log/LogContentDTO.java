package com.drstrong.health.common.log;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @Author zkp
 * @Date 2022/6/29 15:52
 **/
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LogContentDTO {

    /**
     * 医生ucId
     */
    private Long ucDoctorId;

    /**
     * 日志类型标识： 1, 健康信息 2,  线上病历 3,  线下病历   4,  西药处方   5,  中药处方
     * 6,  健康辅助方   7,  随访量表 8,  检查表单 9,  沟通小结 10,在线问诊 11,预约挂号
     * 12,通话记录 13,私聊工单 14,建档工单 15,处方待购工单
     * 16,[诊前]预约待联系 17,[诊前]医生待接诊（付费） 18,[诊前]医生待接诊（免费） 19,[诊前]导诊咨询
     * 20,[诊中]患者待支付 21,[诊后]随访待确认 22,[诊后]待完善档案 23,[诊后]疗效跟踪（待推送）
     * 24,[诊后]疗效跟踪（待跟进） 25,[诊后]复诊提醒 26,[诊后]退款待确认 27,[诊后]检查单录入 28,[其他]待回复患者
     */
    private Integer logType;

    /**
     * 操作人动作
     */
    private String operation;

    /**
     * 操作人动作类型
     */
    private Integer operationType;

    /**
     * 主诉
     */
    private String mainComplaint;

    /**
     * 病历图片
     */
    private String caseImgUrls;

    /**
     * 检查单图片
     */
    private String checklistUrls;

    /**
     * 诊断
     */
    private String diagnosisName;

    /**
     * 小结内容
     */
    private String content;

    /**
     * 中西医类型
     */
    private Integer recommendType;


    /**
     * 中西医类型
     */
    private Integer instanceBusinessType;


    /**
     * 中医诊断名称
     */
    private List<String> chineseDiagnosisName;


    /**
     * 西医诊断名称
     */
    private List<String> westernDiagnosisName;

    /**
     * 快照
     */
    private String snapshot;


}
