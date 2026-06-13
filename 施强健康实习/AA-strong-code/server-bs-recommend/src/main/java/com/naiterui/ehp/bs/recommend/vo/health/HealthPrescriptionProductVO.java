package com.naiterui.ehp.bs.recommend.vo.health;

import cn.hutool.core.util.StrUtil;
import com.drstrong.health.common.vo.patient.PatientProfileCommonVO;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.naiterui.ehp.bs.recommend.enums.RecommendBuyMedicineStatusDisplayEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * @author xialiang
 * @Description
 * @date Created in 14:28 2021/8/26
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@Data
public class HealthPrescriptionProductVO {
    @ApiModelProperty(value = "父处方实例编号，联合处方时才会有该字段")
    private String parentInstanceSn;

    @ApiModelProperty(value = "是否展示续方申请按钮")
    private Boolean whetherShow;

    @ApiModelProperty(value = "联合处方标识")
    private Boolean hasParentInstanceSn;

    @ApiModelProperty("联合处方的审核状态，0:待审核,1:通过,2:不通过 ，单开健康辅助方没有这个值")
    private Integer auditStatus;

    @ApiModelProperty(value = "处方实例id")
    private Long instanceId;

    @ApiModelProperty(value = "处方实例类型")
    private Integer recomType;

    private Integer instanceType;

    @ApiModelProperty(value = "联合处方内部类型，1，治疗方案，2用药建议")
    private Integer unionPrescriptionInnerType;

    @ApiModelProperty(value = "健康辅助方ID")
    private Long id;

/*    @ApiModelProperty(value = "订单id")
    private String orderId;*/

    @ApiModelProperty(value = "子订单ID集合")
    private List<Long> orderIdList;

    @ApiModelProperty(value = "健康辅助方创建时间")
    private Date createdAt;
    @ApiModelProperty(value = "药品名称")
    private String commonName;
    @ApiModelProperty(value = "状态，0：未购，1：已购买，2：待支付, 4:已取消, 5:已删除")
    private Integer status;

    @ApiModelProperty(value = "处方编号 ")
    private String serialNumber;

    @ApiModelProperty(value = "患者姓名")
    private String patientName;

    @ApiModelProperty(value = "患者头像")
    private String patientHeadUrl;

    @ApiModelProperty(value = "医生姓名")
    private String doctorName;

    @ApiModelProperty(value = "1-海南 2-桐庐")
    private Integer agencyId;

    @ApiModelProperty(value = "所属互联网医院名称")
    private String agencyName;

    private List<String> productNames;

    @ApiModelProperty(value = "处方购买状态，0未购、1已购、2失效")
    private Integer buyStatus;

    @ApiModelProperty(value = "售后状态，0未售后、1售后")
    private Integer refundStatus = 0;

    @ApiModelProperty(value = "医生ID")
    private Long doctorId;

    @ApiModelProperty(value = "患者ID")
    private Long patientId;

    @ApiModelProperty(value = "患者用户中心id")
    private Long ucPatientId;

    @ApiModelProperty("patientProfileId 就诊人ID")
    private Long patientProfileId;

    @ApiModelProperty("就诊人详情")
    private PatientProfileCommonVO patientProfileCommonVO;

    @ApiModelProperty(value = "医生用户中心id")
    private Long ucDoctorId;

    @ApiModelProperty(value = "是否退款，0未退款、1退款")
    private Integer haveRefunded = 0;

    @ApiModelProperty(value = "作废状态，0：正常，1：作废")
    private Integer invalid;

    @ApiModelProperty(value = "作废时间")
    private Date invalidAt;

    @ApiModelProperty(value = "过期状态，0：有效，1：失效")
    private Integer expireStatus;

    @ApiModelProperty(value = "过期时间，0：有效，1：失效")
    private Date expireAt;

    @ApiModelProperty("是否申请购药 0-否 1-是")
    private Integer require;

    @ApiModelProperty("求药按钮文案")
    private String requireButton;

    @ApiModelProperty("续方失败原因")
    private String failReason;

    @ApiModelProperty("续方申请状态：0：默认，1 :已续方，2：暂停用药， 3：失效")
    private Integer applyStatus;

    @ApiModelProperty("求药按钮是否展示 0-不展示 1-展示")
    private Integer showRequireButton = 0;

    @ApiModelProperty(value = "临观显示")
    private Integer activityFlag;
    @ApiModelProperty(value = "再次申请续方按钮是否展示")
    private Integer showReapplyButton;

    public Integer getExpireStatus() {
        if (Objects.isNull(expireAt)) {
            return 0;
        }
        return expireAt.before(new Date()) ? 1 : 0;
    }

    public Integer getBuyStatus() {
        return RecommendBuyMedicineStatusDisplayEnum.getDisplayCodeByCode(this.status);
    }

    public Boolean getHasParentInstanceSn() {
        return StrUtil.isNotBlank(parentInstanceSn);
    }
}
