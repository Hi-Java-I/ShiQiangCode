package com.drstrong.health.common.vo.doctor;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.util.Date;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = true)
public class LicenceVO implements java.io.Serializable {

    /**
     * 医生文件类型：个人照片
     */
    public static final int DOCTOR_LICENCE_TYPE_AVATAR = 1;

    /**
     * 医生文件类型：工作证
     */
    public static final int DOCTOR_LICENCE_TYPE_EMCARD = 2;

    /**
     * 医生文件类型：医师执业证
     */
    public static final int DOCTOR_LICENCE_TYPE_MEDICAL = 3;

    /**
     * 医生文件类型：身份证
     */
    public static final int DOCTOR_LICENCE_TYPE_IDCARD = 4;

    /**
     * 医生文件类型：职称证书
     */
    public static final int DOCTOR_LICENCE_TYPE_TITLECERTIFICATE = 5;

    /**
     * 医生文件类型：医师资格证
     */
    public static final int DOCTOR_LICENCE_TYPE_QUALIFICATION_CERTIFICATE = 6;

    /**
     * 签名
     */
    public static final int DOCTOR_LICENCE_TYPE_SIGNATURE = 7;

    /**
     * 合同
     */
    public static final int DOCTOR_LICENCE_CONTRACT = 8;

    public static final int DOCTOR_RESOURCE_BITS = 9;

    private static final long serialVersionUID = -1036137734904624023L;

    @ApiModelProperty(value = "XX证号")
    private String number;

    @ApiModelProperty(value = "文件类型1:个人照片,2:工作证,3:职业资格证,4:身份证,5:职称证书")
    private Integer type;


    @ApiModelProperty(value = "证件版本，0无版本信息，1新版，2旧版")
    private Integer versionType;

    @ApiModelProperty(value = "医生id")
    private Long doctorId;

    @ApiModelProperty(value = "医生用户中心ID")
    private Long ucDoctorId;

    @ApiModelProperty(value = "到期天数")
    private Integer expireDay;

    @ApiModelProperty(value = "证件子类型 0 默认值 41 大陆身份证 42 港澳台身份证")
    private Integer subType;

    @ApiModelProperty(value = "图片")
    private String url;

    @ApiModelProperty(value = "图片")
    private List<String> urls;

    @ApiModelProperty(value = "有效开始时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date validStartTime;

    @ApiModelProperty(value = "有效结束时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date validEndTime;

}
