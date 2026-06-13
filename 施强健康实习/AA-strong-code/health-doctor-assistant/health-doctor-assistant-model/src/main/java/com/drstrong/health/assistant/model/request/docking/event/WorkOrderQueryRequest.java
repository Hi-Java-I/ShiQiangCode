package com.drstrong.health.assistant.model.request.docking.event;

import io.swagger.models.auth.In;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

@Data
public class WorkOrderQueryRequest extends WorkOrderBaseRequest implements Serializable {

    /**
     * 查询类型
     */
    private Integer searchType;

    /**
     * 医患姓名
     */
    private String patientOrDoctorName;

    /**
     * 工单类型
     */
    private Integer workOrderType;

    /**
     * 分配时间-开始
     */
    private Date allocateTimeStart;

    /**
     * 分配时间-开始
     */
    private Date allocateTimeEnd;

    /**
     * 工单所属用户的ERP员工号
     */
    private String belongUserErpSn;

    /**
     * 工单所属用户id
     */
    private Long belongUserId;

    /**
     * 工单业务类型
     */
    private Integer businessType;

    /**
     * 结束时间-开始
     */
    private Date completeTimeStart;

    /**
     * 结束时间-开始
     */
    private Date completeTimeEnd;


    /**
     * 创建时间开始
     */
    private Date createTimeStart;

    /**
     * 创建时间结束
     */
    private Date createTimeEnd;

    /**
     * 处理时间开始
     */
    private Date dealTimeStart;

    /**
     * 处理时间结束
     */
    private Date dealTimeEnd;

    /**
     * 医患群id
     */
    private String doctorPatientGroupId;

    /**
     * 工单状态
     */
    private List<Integer> stateList;

    /**
     * 工单子状态
     */
    private Integer subState;

    /**
     * 转交状态 0-未转交，1-转交
     */
    private Integer transferFlag;

    /**
     * 查询类型， 1:待处理, 2:已完成, 3:过期
     */
    private Integer selectType;

    /**
     * 医患姓名
     */
    private String queryName;

    /**
     * 医生用户中心id
     */
    private Long ucDoctorId;

    /**
     * 患者用户中心id
     */
    private Long ucPatientId;

    /**
     * 提醒人姓名
     */
    private String reminder;

    /**
     * 工单所属角色类型
     */
    private Integer type;
}
