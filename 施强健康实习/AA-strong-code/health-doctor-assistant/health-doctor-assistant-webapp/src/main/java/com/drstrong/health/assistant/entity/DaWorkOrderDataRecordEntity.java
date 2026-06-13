package com.drstrong.health.assistant.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * @ClassName: DaWrokOrderDateRecord
 * @Author:fant
 * @Description: 推送工单引擎记录表
 * @Date:Create in 15:39 2023/8/26
 */
@Data
@TableName("da_work_order_data_record")
public class DaWorkOrderDataRecordEntity implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 主键id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    /**
     * 工单类型
     * {@link cn.strong.letao.work.order.constants.WorkOrderBusinessType}
     */
    private Integer workOrderBusinessType;
    /**
     * 工单事件名称
     */
    private String workOrderEventName;
    /**
     * 患者id
     */
    private Long patientId;
    /**
     * 患者用户中心id
     */
    private Long ucPatientId;
    /**
     * 医生id
     */
    private Long doctorId;
    /**
     * 医生用户中心id
     */
    private Long ucDoctorId;
    /**
     * 业务唯一事件标识的id，可以组合，以“-”分割
     */
    private String businessId;

    /**
     * 1:表示用药周期表(patient_medication_schedule)主键id；
     */
    private Integer businessType;

    public  static Integer WORK_ORDER_STATUS_PRE = 0;
    public  static Integer WORK_ORDER_STATUS_SENT = 1;
    public  static Integer WORK_ORDER_STATUS_CREATE_SUCCESS = 2;
    public  static Integer WORK_ORDER_STATUS_FINISHED = 3;

    /**
     * 0：数据准备；1：已发送；2：创建成功；3.已完成
     */
    private Integer workOrderStatus;
    /**
     * 创建时间
     */
    private Date createdAt;
    /**
     * 创建人
     */
    private Long createdBy;
    /**
     * 修改时间
     */
    private Date changedAt;
    /**
     * 修改人
     */
    private Long changedBy;

    /**
     * 是否删除：0：正常 1：删除
     */
    private Integer delFlag;

    /**
     * 版本号
     */
    private Integer version;


}
