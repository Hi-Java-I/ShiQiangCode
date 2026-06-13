package com.naiterui.ehp.bs.cms.modules.user.bo.record;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
@JsonIgnoreProperties
public class ReocrdUserBaseInfoBO implements java.io.Serializable {

    private static final long serialVersionUID = -3060842725312930603L;
    @ApiModelProperty(value = "用户ID")
    private Long userId;

    @ApiModelProperty(value = "用户类别(1:医生,2:药师)")
    private Integer userType;

    @ApiModelProperty(value = "姓名")
    private String name;

    @ApiModelProperty(value = "职称")
    private Integer titleId;

    @ApiModelProperty(value = "职级标记（ 0：正式，1：临时）")
    private Integer titleTemporary;

    @ApiModelProperty(value = "职级名称")
    private String titleName;

    @ApiModelProperty(value = "第一执业机构ID(医院ID)")
    private Long hopitalId;

    @ApiModelProperty(value = "第一执业机构编码")
    private String hospitalCode;

    @ApiModelProperty(value = "第一执业机构名称(医院名称)")
    private String hospitalName;

    @ApiModelProperty(value = "手机号")
    private String phone;

    @ApiModelProperty(value = "医生类型（0：A类，1：B类，2：C类）")
    private Integer doctorType;

    @ApiModelProperty(value = "医生类型（0：A类，1：B类，2：C类）")
    private String doctorTypeStr;

    @ApiModelProperty(value = "身份证号")
    private String idCardNum;

    @ApiModelProperty(value = "证件子类型 0 默认值 41 大陆身份证 42 港澳台身份证")
    private Integer subType;

    @ApiModelProperty(value = "执业证号")
    private String pracNum;

    @ApiModelProperty(value = "资格证号")
    private String certNum;

    @ApiModelProperty(value = "备案平台审核状态(0:未申请,1:待审核,2:审核通过,3:审核不通过)")
    private Integer recordStatus;

    @ApiModelProperty(value = "工作证图片列表")
    private List<String> emCardUrls;

    @ApiModelProperty(value = "职称证图片列表")
    private List<String> titleCertificateUrls;

    @ApiModelProperty(value = "身份证图片列表")
    private List<String> idCardUrls;

    @ApiModelProperty(value = "执业证图片列表")
    private List<String> pracUrls;

    @ApiModelProperty(value = "资格证图片列表")
    private List<String> certUrls;

    @ApiModelProperty(value = "申请拟执业医疗机构名称(1：海南施强互联网医院，2：桐庐施强互联网医院)")
    private Integer agencyId;

    @ApiModelProperty(value = "申请拟执业医疗机构名称(1：海南施强互联网医院，2：桐庐施强互联网医院)")
    private String agencyName;

    @ApiModelProperty(value = "用户头像")
    private String headUrl;

    @ApiModelProperty(value = "电子签图片")
    private String sealImage;

    @ApiModelProperty(value = "医师执业类别(1：西医 2：中医)")
    private Integer pracType;
}
