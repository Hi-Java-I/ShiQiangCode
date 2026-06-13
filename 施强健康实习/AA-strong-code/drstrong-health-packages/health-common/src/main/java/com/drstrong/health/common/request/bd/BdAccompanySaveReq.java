package com.drstrong.health.common.request.bd;

import com.drstrong.health.common.vo.bd.BdAccompanyExtInfoVO;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.Range;

import javax.validation.constraints.*;
import java.util.Date;
import java.util.List;

/**
 * @author liuyi
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class BdAccompanySaveReq {

    /**
     * @see com.drstrong.health.common.enums.BdAccompanySourceEnum
     */
    @ApiModelProperty("保存标识")
    private Integer saveType = 0;

    @NotNull(message = "医生ID不能为空")
    @ApiModelProperty("医生id")
    private Long doctorId;

    @NotBlank(message = "手机号不能为空")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式错误")
    @ApiModelProperty("手机号")
    private String phone;

    @NotBlank(message = "姓名不能为空")
    @Size(max = 30, message = "姓名长度超过限制")
    @Pattern(regexp = "^[\\u4e00-\\u9fa5a-zA-Z.,，。]+$", message = "姓名包含非法字符")
    @ApiModelProperty("姓名")
    private String patientName;

    @NotNull(message = "性别不能为空")
    @Range(min = 0, max = 2, message = "性别参数不合法")
    @ApiModelProperty("性别 0女 1男 2未知")
    private Integer gender;

    @NotNull(message = "年龄不能为空")
    @Min(value = 0, message = "年龄不合法")
    @ApiModelProperty("年龄")
    private Integer age;

    @Pattern(regexp = "^[0-9X]{18}$", message = "身份证号格式错误")
    @ApiModelProperty("身份证号")
    private String idCard;

    @NotNull(message = "就诊日期不能为空")
    @ApiModelProperty("就诊日期")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date visitTime;

    @ApiModelProperty("扫码时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date scanTime;

    @ApiModelProperty("患者ucId")
    private Long patientUcUserId;

    @ApiModelProperty("是否跳过身份证认证")
    private Boolean skipIdCard = false;

    @ApiModelProperty("是否跳过姓名认证")
    private Boolean skipPatientName = false;

    @ApiModelProperty("扩展信息")
    private List<BdAccompanyExtInfoVO> bdAccompanyExtInfoVOList;

    @ApiModelProperty("地址信息")
    private BdShippingInfoParamVO shippingInfoParamVO;

    @ApiModelProperty("发送短信标识")
    private Boolean sendSmsFlag = false;

    @ApiModelProperty("操作人")
    private Long operator;

    @ApiModelProperty("跳过就诊时间判断")
    private Boolean skipVisitTime = false;

    @ApiModelProperty("是否完善信息")
    private Boolean perfectInfo = false;

    @ApiModelProperty(value = "复诊提醒类型: 1-线上问诊 2-线下就诊")
    private Integer revisitType;

    @ApiModelProperty("预约状态 0：待医生确认 1：已完成  2：已取消 3：待接诊 4：待开方 5：待患者确认 6：已失效 7：已过期")
    private Integer reserveState;

    @ApiModelProperty(value = "是否无需复诊，默认false")
    private Boolean notNeedReserve = Boolean.FALSE;

}
