package com.drstrong.health.user.vo.doctor;

import com.drstrong.health.user.enums.DoctorAcademicTitleEnum;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonRawValue;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

@Data
@ApiModel
public class DoctorVO {
    /**
     * 主键
     */
    @ApiModelProperty("主键 医生老ID")
    private Long id;
    /**
     *
     */
    @ApiModelProperty("主键")
    private Long userId;
    /**
     * 姓名
     */
    @ApiModelProperty("姓名")
    private String name;
    /**
     * 性别
     */
    @ApiModelProperty("性别")
    private Integer gender;
    /**
     * 联系电话
     */
    @ApiModelProperty("联系电话")
    private String phone;
    /**
     * 认证状态0:待审核,1:审核通过,2:审核不通过3:再次申请审核;4:资料未提交;5:资料未完善
     */
    @ApiModelProperty("认证状态0:待审核,1:审核通过,2:审核不通过3:再次申请审核;4:资料未提交;5:资料未完善")
    private Integer status;
    /**
     * 职级。0医师，1副主任医师，2主任医师，3主治医师，4主院医师
     */
    @ApiModelProperty("职级。0医师，1副主任医师，2主任医师，3主治医师，4主院医师")
    private Integer titleId;
    /**
     * 部门id
     */
    @ApiModelProperty("部门id")
    private Integer departmentId;
    /**
     * 自定义科室department_id=0时有效
     */
    @ApiModelProperty("自定义科室department_id=0时有效")
    private String customDepartment;
    /**
     * 医院ID，0代表其他
     */
    @ApiModelProperty("医院ID，0代表其他")
    private Integer hospitalId;
    /**
     * 其他医院名称
     */
    @ApiModelProperty("其他医院名称")
    private String hospitalName;
    /**
     * 医生简介
     */
    @ApiModelProperty("医生简介")
    private String introduction;
    /**
     * 专业与专长
     */
    @ApiModelProperty("专业与专长")
    private String expertise;
    /**
     * 个人公告
     */
    @ApiModelProperty("个人公告")
    private String notice;
    /**
     * 大白出诊时间
     */
    @ApiModelProperty("大白出诊时间")
    private String consultationBaymax;

    /**
     * 出诊时间
     */
    @ApiModelProperty("出诊时间")
    private String consultationTime;

    /**
     * 门诊地址
     */
    @ApiModelProperty("门诊地址")
    private String outpatienOn;
    /**
     * 账户状态0:正常，1:禁用
     */
    @ApiModelProperty("账户状态0:正常，1:禁用")
    private Integer accountStatus;
    /**
     * 头像地址
     */
    @ApiModelProperty("头像地址")
    private String headUrl;
    /**
     * 城市id
     */
    @ApiModelProperty("城市id")
    private Integer cityId;
    /**
     * 推荐码
     */
    @ApiModelProperty("推荐码")
    private String recommCode;
    /**
     * 旧数据id，倒数据用
     */
    @ApiModelProperty("旧数据id，倒数据用")
    private Integer oldId;
    /**
     * 旧数据b2c用户，倒数据用
     */
    @ApiModelProperty("旧数据b2c用户，倒数据用")
    private Integer oldUserId;
    /**
     *
     */
    @ApiModelProperty("")
    private Integer oldParentId;
    /**
     * 测试帐号状态：0正式，1测试
     */
    @ApiModelProperty("测试帐号状态：0正式，1测试")
    private Integer type;
    /**
     * 合作方ID(关联cms_bs_partner表ID)
     */
    @ApiModelProperty("合作方ID(关联cms_bs_partner表ID)")
    private Long partnerId;
    /**
     * 签名图片文件路径(源文件)
     */
    @ApiModelProperty("签名图片文件路径(源文件)")
    private String sealImageOrigin;
    /**
     * 签名图片文件路径
     */
    @ApiModelProperty("签名图片文件路径")
    private String sealImage;
    /**
     * 创建时间
     */
    @ApiModelProperty("创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;
    /**
     * 修改时间
     */
    @ApiModelProperty("修改时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date changedAt;
    /**
     * 用户标签类型:0：默认无标签；1.种子医生标签；2：乡村医生；此标签业务逻辑采用二进制形式运算，支持混合标签。例如（01标示种子医生；10标示乡村医生；11标示种子医生+乡村医生）
     */
    @ApiModelProperty("用户标签类型:0：默认无标签；1.种子医生标签；2：乡村医生；此标签业务逻辑采用二进制形式运算，支持混合标签。例如（01标示种子医生；10标示乡村医生；11标示种子医生+乡村医生）")
    private Integer labelType;
    /**
     * 创建人
     */
    @ApiModelProperty("创建人")
    private String createdBy;
    /**
     * 修改人
     */
    @ApiModelProperty("修改人")
    private String changedBy;
    /**
     * 提交审核时间(最后提交审核时间)
     */
    @ApiModelProperty("提交审核时间(最后提交审核时间)")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date submitAuditTime;
    /**
     * 身份证号
     */
    @ApiModelProperty("身份证号")
    private String idNo;
    /**
     * 资格证号
     */
    @ApiModelProperty("资格证号")
    private String certNo;
    /**
     * 备案状态 0:未申请备案，1:备案审核中，2:备案成功，3:备案失败
     */
    @ApiModelProperty("备案状态 0:未申请备案，1:备案审核中，2:备案成功，3:备案失败")
    private Integer recordStatus;
    /**
     * 阳光化标识；1：非阳光化，2：阳光化
     */
    @ApiModelProperty("阳光化标识；1：非阳光化，2：阳光化")
    private Integer isPublic;
    /**
     * 授权医助0:禁止，1:允许
     */
    @ApiModelProperty("授权医助0:禁止，1:允许")
    private Integer authorizeStatus;
    /**
     * 医师执业类别(0-无,1-西医,2-中医)
     */
    @ApiModelProperty("医师执业类别(0-无,1-西医,2-中医)")
    private Integer pracType;

    /**
     * 用户中心的userId
     */
    @ApiModelProperty("用户中心的userId")
    private Long ucUserId;

    @ApiModelProperty("职称")
    private String academicTitle;

    @ApiModelProperty("科室")
    private String departmentName;

    @ApiModelProperty("医生备案机构ID")
    private Integer agencyId;

    @ApiModelProperty("手机号（加密）")
    private String encryptMobile;

    @ApiModelProperty("预约挂号开关:0-开，1-关")
    private Integer registerFlag;

    @ApiModelProperty("挂号数量限制阈值")
    private Integer registerLimit;

    @ApiModelProperty("医生的国家医保编码")
    private String nationMedicalCode;

    @ApiModelProperty("是否注销（ 0：未注销，1：已注销）")
    private Integer isCancel;

    @ApiModelProperty("公告修改时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date noticeChangedTime;

    @ApiModelProperty("职业类别(1-医生,2-心理咨询师)")
    private Integer careerType;

    @ApiModelProperty("绑定的BD ID")
    private Long bdUcUserId;

    @ApiModelProperty("绑定的BD名称")
    private String bdUserName;

    @ApiModelProperty("医生小程序二维码")
    private String qrCode;

    private String commonConfigItem;

    @ApiModelProperty("0-显示第一执业点 1-显示所属互联网医院  2-均不展示")
    private Integer hospitalDisplayType;

    @ApiModelProperty("医生所属互联网医院")
    private String agencyName;

    public String getPhone() {
        return encryptMobile;
    }

    public String getAcademicTitle() {
        return DoctorAcademicTitleEnum.getDescriptionByValue(titleId);
    }
}
