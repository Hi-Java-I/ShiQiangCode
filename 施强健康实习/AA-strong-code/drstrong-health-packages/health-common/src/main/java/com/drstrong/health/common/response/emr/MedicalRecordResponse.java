package com.drstrong.health.common.response.emr;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.Date;

/**
 * 线上病历response
 *
 * @Author ：leonis wu
 * @Date ： Created in 09:38 2024/9/4
 * @Description：线上病历response
 * @Modified By：
 */
@Data
@Accessors(chain = true)
public class MedicalRecordResponse {

    /**
     * 主键id
     */
    private String id;

    /**
     * 医生id
     */
    private Long doctorId;
    /**
     * 医生姓名
     */
    private String doctorName;
    /**
     * 医生职称
     */
    private String title;
    /**
     * 科室
     */
    private String department;
    /**
     * 医院名称
     */
    private String hospitalName;

    /**
     * 医院id
     */
    private Integer hospitalId;

    /**
     * 科室id
     */
    private Integer departmentId;
    /**
     * 患者id
     */
    private Long patientId;
    /**
     * 患者姓名
     */
    private String name;
    /**
     * 0女1男2未知
     */
    private Integer gender;
    /**
     * 年龄
     */
    private Integer age;
    /**
     * 年龄单位:岁，个月，周
     */
    private String ageUnit;
    /**
     * 0:原诊疗记录,1:患者原病例,2:系统处方,3:患者发送病例,4:病历填写病历,5:带基本病情诊疗记录,6:带基本病情系统处方,7:带处方病历,8:线上诊室病历,9:患者填写量表
     */
    private Integer caseType;
    /**
     * 0：父亲；1：母亲；2：兄弟姐妹；3：子女；4：丈夫；5：妻子；6：本人；7：其他家庭成员
     */
    private Integer relation;

    /**
     * 同步数据标识
     */
    private Integer signs;
    /**
     * 暂存标识
     */
    private Integer temporary;
    /**
     * 发送标识：true已发送
     */
    private Boolean send;

    /**
     * 删除标识：1：删除：0或为空未删除
     */
    private Integer available;

    /**
     * 是否中医病历（1是 0否）
     */
    private Integer chineseMedicine;

    /**
     * 患者用户中心ID
     */
    private Long ucPatientId;

    /**
     * 医生用户中心ID
     */
    private Long ucDoctorId;

    /**
     * 互联网医院id：1海南，2桐庐
     */
    private Integer agencyId;

    /**
     * 患者自己删除线上病历标志：1表示已删除，null和0表示未删除，目前只有null的情况
     */
    private Integer patientDelete;

    /**
     * 病历失效状态 0：正常 1：删除
     */
    private Integer invalid;
    /**
     * 病历失效时间
     */
    private Date invalidTime;
    /**
     * <创建时间>
     */
    private Date createAt;
    /**
     * <创建人>
     */
    private String createBy;
    /**
     * <修改时间>
     */
    private Date changeAt;
    /**
     * <修改人>
     */
    private String changeBy;
}
