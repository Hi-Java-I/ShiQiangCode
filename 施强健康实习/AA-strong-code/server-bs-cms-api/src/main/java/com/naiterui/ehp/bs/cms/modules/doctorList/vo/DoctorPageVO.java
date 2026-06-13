package com.naiterui.ehp.bs.cms.modules.doctorList.vo;

import com.drstrong.health.common.sensitive.annotation.SensitiveMobile;
import com.drstrong.health.mybatis.crypt.EncryptField;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;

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
     * 主键
     */
    private Long doctorId;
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
    private Integer recordStatus;

    /**
     * 备案平台状态 (0:未申请，1:待审核, 2:审核通过, 3:审核不通过)
     */
    private Integer recordPlatformStatus;

    /**
     * 账户状态0:正常，1:禁用
     */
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
     * 操作人id
     */
    private Long operator;

    /**
     * 操作人名字
     */
    private String operatorName;
}
