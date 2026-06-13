package com.naiterui.ehp.bs.cms.modules.user.vo.record;

import com.drstrong.health.mybatis.crypt.EncryptField;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.naiterui.ehp.bs.cms.common.json.Dict;
import com.naiterui.ehp.bs.cms.common.json.Url;
import com.naiterui.ehp.bs.cms.common.json.UrlNew;
import com.naiterui.ehp.bs.cms.modules.user.vo.AuditRecordLogsVO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;
import java.util.List;


/**
 * @author guoyongxiang
 * @date 2020/2/17 15:40
 * @since 1.0.0
 */
@Data
@JsonIgnoreProperties
@JsonInclude(JsonInclude.Include.ALWAYS)
public class ReocrdUserBaseInfoVO implements java.io.Serializable {

    public static final Integer USER_TYPE_DR = 1;
    public static final Integer USER_TYPE_PH = 2;
    public static final Integer WESTERN = 1;
    public static final Integer CHINESE = 2;

    private static final long serialVersionUID = 7394456229915739317L;
    @ApiModelProperty(value = "用户ID")
    private Long userId;

    @Dict(type = "user_type")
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

    @ApiModelProperty(value = "第一执业机构名称(医院名称)")
    private String hospitalName;

    @ApiModelProperty(value = "手机号")
    @EncryptField
    private String phone;

    @ApiModelProperty(value = "医生类型（0：A类，1：B类，2：C类）")
    private Integer doctorType;

    @ApiModelProperty(value = "医生类型（0：A类，1：B类，2：C类）")
    private String doctorTypeStr;

    @ApiModelProperty(value = "医生认证状态(0:未认证,1:已认证,2:未通过,3:再次申请认证,4:未提交资料,5:资料不完善)")
    private Integer status;

    @ApiModelProperty(value = "平台状态状态(0:未申请,1:待审核,2:审核通过,3:审核不通过)")
    private Integer recordStatus;

    @ApiModelProperty(value = "备案状态 0:未申请备案，1:备案审核中，2:备案成功，3:备案失败")
    private Integer doctorRecordStatus;

    @ApiModelProperty(value = "资料状态 0：未提交，1：待审核，2：审核通过，3：审核不通过")
    private Integer dataStatus;

    @ApiModelProperty(value = "医师执业类别(1：西医 2：中医)")
    private Integer pracType;

    @ApiModelProperty(value = "身份证号")
    private String idCardNum;

    @ApiModelProperty(value = "证件子类型 0 默认值 41 大陆身份证 42 港澳台身份证")
    private Integer subType;

    @ApiModelProperty(value = "执业证号")
    private String pracNum;

    @ApiModelProperty(value = "资格证号")
    private String certNum;

    @ApiModelProperty(value = "工作证图片列表")
    @UrlNew(config = "file.url.read-prefix.doctor", code = "0" , type = "config")
    @Url(config = "file.url.read-prefix.doctor", code = "0" ,type = "config")
    private List<String> emCardUrls;

    @ApiModelProperty(value = "职称证图片列表")
    @UrlNew(config = "file.url.read-prefix.doctor", code = "0" , type = "config")
    private List<String> titleCertificateUrls;

    @ApiModelProperty(value = "身份证图片列表")
    @UrlNew(config = "file.url.read-prefix.doctor", code = "0" , type = "config")
    private List<String> idCardUrls;

    @ApiModelProperty(value = "执业证图片列表")
    @UrlNew(config = "file.url.read-prefix.doctor", code = "0" , type = "config")
    private List<String> pracUrls;

    @ApiModelProperty(value = "资格证图片列表")
    @UrlNew(config = "file.url.read-prefix.doctor", code = "0" , type = "config")
    private List<String> certUrls;

    @ApiModelProperty(value = "用户头像")
    @UrlNew(config = "file.url.read-prefix.doctor", code = "0" , type = "config")
    private String headUrl;

    @UrlNew(config = "file.url.read-prefix.base", code = "1" , type = "config")
    @ApiModelProperty(value = "电子签图片")
    private String sealImage;

    @UrlNew(config = "file.url.read-prefix.base", code = "1" , type = "config")
    private String electronic;

    @ApiModelProperty(value = "申请拟执业医疗机构名称(1：海南施强互联网医院，2：桐庐施强互联网医院)")
    private Integer agencyId;

    @ApiModelProperty(value = "申请拟执业医疗机构名称(1：海南施强互联网医院，2：桐庐施强互联网医院)")
    private String agencyName;

    @ApiModelProperty(value = "医院城市")
    private String cityParentName;

    @ApiModelProperty(value = "认证审核记录")
    private List<AuditRecordLogsVO> recordAuditLogs;

    @ApiModelProperty(value = "身份证有效开始时间")
    @JsonFormat(pattern = "yyyy.MM.dd")
    private Date identityCardValidStartTime;

    @ApiModelProperty(value = "身份证有效结束时间")
    @JsonFormat(pattern = "yyyy.MM.dd")
    private Date identityCardValidEndTime;
}
