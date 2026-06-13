package com.drstrong.health.common.response.bd;

import com.drstrong.health.common.enums.GenderEnum;
import com.drstrong.health.common.request.bd.BdShippingInfoParamVO;
import com.drstrong.health.common.request.bd.BdSupplementMedicalRecordDTO;
import com.drstrong.health.common.request.bd.BdUserRemarkUpdateRequest;
import com.drstrong.health.common.sensitive.annotation.SensitiveMobile;
import com.drstrong.health.common.vo.bd.BdAccompanyExtInfoVO;
import com.drstrong.health.common.vo.prescription.SimpleAdvanceMedicalRecordInfoVO;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

/**
 * @author liuyi
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class BdAccompanyQueryRes {

    @ApiModelProperty("主键id")
    private Long id;

    @ApiModelProperty("医生id")
    private Long doctorId;

    @ApiModelProperty("医生UC用户id")
    private Long ucDoctorId;

    @ApiModelProperty("患者UC用户ID")
    private Long patientUcUserId;

    @ApiModelProperty("患者ID")
    private Long patientId;

    @ApiModelProperty("BD人员UC用户ID")
    private Long bdUcUserId;

    @ApiModelProperty("姓名首字母")
    private String firstNamePinyin;

    @ApiModelProperty("手机号")
    private String phone;

    @ApiModelProperty("姓名")
    private String patientName;

    @ApiModelProperty("性别 0未知 1男 2女")
    private Integer gender;

    @ApiModelProperty("性别str")
    private String genderStr;

    @ApiModelProperty("年龄")
    private Integer age;

    @ApiModelProperty("身份证号")
    private String idCard;

    @ApiModelProperty("就诊日期")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date visitTime;

    @ApiModelProperty("患者状态（0-待补充信息 1-已完善待绑定 2-已绑定待确认复诊 3-已确认复诊）")
    private Integer patientStatus;

    @ApiModelProperty("扫码时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date scanTime;

    //本次不展示新患者标识
    //@ApiModelProperty("新患者标识")
    //private Integer isNew;

    @ApiModelProperty("展示备注")
    private String remark;

    @ApiModelProperty("来源 BdAccompanySourceEnum")
    private Integer source;

    @ApiModelProperty("头像地址")
    private String headUrl;

    @ApiModelProperty("患者状态，1-未注册，2-未绑定医生，3-已绑定医生")
    private Integer patientBindStatus;

    @ApiModelProperty("扩展信息")
    private List<BdAccompanyExtInfoVO> bdAccompanyExtInfoVOList;

    @ApiModelProperty("地址信息")
    private BdShippingInfoParamVO shippingInfoParamVO;

    @ApiModelProperty("协同备注信息")
    private BdUserRemarkUpdateRequest synergyRemark;

    @ApiModelProperty("预病历信息")
    private List<SimpleAdvanceMedicalRecordInfoVO> simpleAdvanceMedicalRecordInfoVOList;

    @ApiModelProperty("收货地址")
    private List<BdShippingInfoParamVO> shippingInfoVOList;

    public void setGender(Integer gender) {
        this.gender = gender;
        this.genderStr = GenderEnum.getDescriptionByCode(gender);
    }
}
