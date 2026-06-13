package com.drstrong.health.common.vo.cure;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2022/4/7
 */
@Data
public class CureReserveAssistantRequest {

    /**
     * 当前页面
     */
    private Integer pageNo;

    /**
     * 页面大小
     */
    private Integer pageSize;

    /**
     * 销售erp ID
     */
    private String erpId;

    /**
     * 预约状态 0：待医生确认 1：已完成  2：已取消 3：待接诊 4：待开方 5：待患者确认 6：已失效 7：已过期
     * */
    private Integer reserveState;

    /**
     * 患者姓名/医生姓名
     */
    private String name;


    /**
     * 角色 3：BD、 7：医生学生
     */
    private Integer roleType;

    /**
     * 辅助账号用户中心id
     */
    private Long doctorHelperUcId;

    /**
     * 患者用户中心ID
     */
    private Long ucPatientId;

    /**
     * 医生用户中心ID
     */
    private Long ucDoctorId;

    /**
     * 医生ID
     */
    private Long doctorId;

    /**
     * 患者id
     */
    private Long patientId;

    /**
     * 预约单id
     */
    private Long reserveId;
}
