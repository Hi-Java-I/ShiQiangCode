package com.naiterui.ehp.bs.cms.modules.user.vo;

import com.drstrong.health.common.enums.AuthDataStatusEnum;
import com.drstrong.health.common.enums.IdentityCardExpireStatusEnum;
import com.drstrong.health.common.enums.RecordDataStatusEnum;
import com.drstrong.health.common.sensitive.annotation.SensitiveIdCard;
import com.drstrong.health.common.sensitive.annotation.SensitiveMobile;
import com.drstrong.health.mybatis.crypt.EncryptField;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.naiterui.ehp.bs.cms.common.json.Dict;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * <pre>
 *      医生分页 vo
 * </pre>
 *
 * @author 王泽浩
 * @date 2019-06-10 14:34
 * @since 1.0.0
 */
@Data
public class DoctorPageVO implements java.io.Serializable {
    private static final long serialVersionUID = -7812221257609272749L;
    /**
     * 主键
     */
    private Long id;

    /**
     * 医生ID(用于模糊查询)
     */
    private String doctorId;
    /**
     * 姓名
     */
    private String name;
    /**
     * 性别
     */
    private Integer gender;
    /**
     * 联系电话
     */
    @EncryptField
    @SensitiveMobile
    private String phone;
    /**
     * 认证状态,0:未认证,1:已认证,2:未通过,3:再次申请认证,4:未提交资料,5:资料不完善
     */
    @Dict(type = "doctor_status")
    private Integer status;

    /**
     * 科室id
     */
    private Integer departmentId;

    private String departmentName;
    /**
     * 医院id
     */
    private Integer hospitalId;

    private String hospitalName;


    /**
     * 备案状态 0:未申请备案，1:备案审核中，2:备案成功，3:备案失败, 4:要求备案
     */
    @Dict(type = "doctor_record_status")
    private Integer recordStatus;

    /**
     * 备案平台状态 (0:未申请，1:待审核, 2:审核通过, 3:审核不通过)
     */
    @Dict(type = "doctor_record_platform_status")
    private Integer recordPlatformStatus;

    /**
     * 账户状态0:正常，1:禁用
     */
    @Dict(type = "doctor_account_status")
    private Integer accountStatus;

    /**
     * 创建时间：<code>createdAt</code>
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;

    /**
     * 健康
     */
    private String health;

    /**
     * 学历
     */
    private String education;

    /**
     * 互联网医院Id
     */
    private Integer agencyId;
    /**
     * 互联网医院名称
     */
    private String agencyName;

    /**
     * 互联网医院名称
     */
    private String erpId;
    /**
     * 部门名字
     */
    private String  dptName;

    /**
     * 医生ucID
     */
    private Long ucUserId;

    /**
     * 满意度
     */
    private String percentString;

    /**
     * 身份证号
     */
    @SensitiveIdCard
    private String idCard;

    /**
     * 认证资料状态
     */
    private Integer authDataStatus;

    /**
     * 认证资料状态
     */
    private String authDataStatusStr;

    /**
     * 备案资料状态
     */
    private Integer recordDataStatus;

    /**
     * 备案资料状态
     */
    private String recordDataStatusStr;


    /**
     * 医生ID集合
     */
    private List<Long> doctorIdList;

    /**
     * 医生UC_ID集合
     */
    private List<Long> doctorUcIdList;

    private Integer isCancel;

    @ApiModelProperty(value = "职级 0医师，1副主任医师，2主任医师，3主治医师，4主院医师")
    private String title;

    /**
     * 身份证到期时间 30、60、90
     */
    private Integer identityCardEndTime;

    public String getAuthDataStatusStr() {
        return AuthDataStatusEnum.getDescriptionByValue(authDataStatus);
    }

    public String getRecordDataStatusStr() {
        return RecordDataStatusEnum.getDescriptionByValue(recordDataStatus);
    }

    public String getIdentityCardEndTimeStr() {
        return IdentityCardExpireStatusEnum.getDesByCode(this.identityCardEndTime);
    }
}
