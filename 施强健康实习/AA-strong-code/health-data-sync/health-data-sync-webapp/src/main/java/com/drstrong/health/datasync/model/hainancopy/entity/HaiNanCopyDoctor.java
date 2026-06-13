package com.drstrong.health.datasync.model.hainancopy.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.drstrong.health.datasync.annotation.SourceTable;
import com.drstrong.health.datasync.model.ehp.entity.Doctor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 * 医生基础信息-培培
 * </p>
 *
 * @author mybatis plus generator
 * @since 2022-11-15
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("doctor")
@SourceTable(Doctor.class)
public class HaiNanCopyDoctor extends Model<HaiNanCopyDoctor> {

    private static final long serialVersionUID=1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.NONE)
    private Long id;

    private Long userId;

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
    private String phone;

    /**
     * 医生类型（0：A类，1：B类，2：C类）
     */
    private Integer doctorType;

    /**
     * 认证状态0:待审核,1:审核通过,2:审核不通过3:再次申请审核;4:资料未提交;5:资料未完善
     */
    private Integer status;

    /**
     * 职级。0医师，1副主任医师，2主任医师，3主治医师，4住院医师
     */
    private Integer titleId;

    /**
     * 部门id
     */
    private Integer departmentId;

    /**
     * 自定义科室department_id=0时有效
     */
    private String customDepartment;

    /**
     * 医院ID，0代表其他
     */
    private Integer hospitalId;

    /**
     * 其他医院名称
     */
    private String hospitalName;

    /**
     * 医生简介
     */
    private String introduction;

    /**
     * 专业与专长
     */
    private String expertise;

    /**
     * 个人公告
     */
    private String notice;

    /**
     * 大白出诊时间
     */
    private String consultationBaymax;

    /**
     * 出诊时间
     */
    private String consultationTime;

    /**
     * 门诊地址
     */
    private String outpatienOn;

    /**
     * 账户状态0:正常，1:禁用
     */
    private Integer accountStatus;

    /**
     * 头像地址
     */
    private String headUrl;

    /**
     * 城市id
     */
    private Integer cityId;

    /**
     * 推荐码
     */
    private String recommCode;

    /**
     * 旧数据id，倒数据用
     */
    private Integer oldId;

    /**
     * 旧数据b2c用户，倒数据用
     */
    private Integer oldUserId;

    private Integer oldParentId;

    /**
     * 测试帐号状态：0正式，1测试
     */
    private Integer type;

    /**
     * 合作方ID(关联cms_bs_partner表ID)
     */
    private Long partnerId;

    /**
     * 签名图片文件路径(源文件)
     */
    private String sealImageOrigin;

    /**
     * 签名图片文件路径
     */
    private String sealImage;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 修改时间
     */
    private Date changedAt;

    /**
     * 用户标签类型:0：默认无标签；1.种子医生标签；2：乡村医生；此标签业务逻辑采用二进制形式运算，支持混合标签。例如（01标示种子医生；10标示乡村医生；11标示种子医生+乡村医生）
     */
    private Integer labelType;

    /**
     * 创建人
     */
    private String createdBy;

    /**
     * 修改人
     */
    private String changedBy;

    /**
     * 提交审核时间(最后提交审核时间)
     */
    private Date submitAuditTime;

    /**
     * 身份证号
     */
    private String idNo;

    /**
     * 资格证号
     */
    private String certNo;

    /**
     * 备案状态 0:未申请备案，1:备案审核中，2:备案成功，3:备案失败
     */
    private Integer recordStatus;

    /**
     * 阳光化标识；1：非阳光化，2：阳光化
     */
    private Integer isPublic;

    /**
     * 授权医助0:禁止，1:允许
     */
    private Integer authorizeStatus;

    /**
     * 医师执业类别(0:无 1：临床 2：中医)
     */
    private Integer pracType;

    /**
     * 用户中心的用户id
     */
    private Long ucUserId;

    private Integer flag;

    /**
     * 手机密文
     */
    private String encryptMobile;

    /**
     * 预约挂号开关:0-开，1-关
     */
    private Integer registerFlag;

    /**
     * 挂号数量限制
     */
    private Integer registerLimit;


    @Override
    protected Serializable pkVal() {
        return this.id;
    }

}
