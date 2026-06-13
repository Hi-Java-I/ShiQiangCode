package com.naiterui.ehp.bs.recommend.vo.health;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Objects;

import cn.hutool.core.util.StrUtil;
import com.drstrong.health.common.response.TreatmentServiceFeeSettingLogResponse;
import com.drstrong.health.common.vo.patient.PatientProfileCommonVO;
import com.drstrong.health.postsale.old.domain.vo.OrderInfoVO;
import com.drstrong.health.postsale.old.domain.vo.PostSaleRelatedVO;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties; 
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@JsonIgnoreProperties(ignoreUnknown = true)
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "健康辅助方详情")
public class HealthPrescriptionDetailVO {

    @ApiModelProperty(value = "父处方实例编号，联合处方时才会有该字段")
    private String parentInstanceSn;

    @ApiModelProperty(value = "联合处方标识")
    private Boolean hasParentInstanceSn;

    @ApiModelProperty("联合处方的审核状态，0:待审核,1:通过,2:不通过 ，单开健康辅助方没有这个值")
    private Integer auditStatus;
	
	@ApiModelProperty(value = "健康辅助方ID")
    private Long id;
	
	@ApiModelProperty(value = "健康辅助方编号")
    private String serialNumber;
	
	@ApiModelProperty(value = "医生ID")
    private Long doctorId;
	
	@ApiModelProperty(value = "医生姓名")
    private String doctorName;

    @ApiModelProperty(value = "患者ID")
    private Long patientId;

    @ApiModelProperty("patientProfileId 就诊人ID")
    private Long patientProfileId;

    @ApiModelProperty("就诊人详情")
    private PatientProfileCommonVO patientProfileCommonVO;
    
    @ApiModelProperty(value = "患者处方姓名")
    private String patientName;
    
    @ApiModelProperty(value = "患者处方年龄")
    private Integer patientAge;
    
    @ApiModelProperty(value = "患者年龄单位[周、个月、岁]")
    private String patientAgeUnit;
    
    @ApiModelProperty(value = "患者处方性别")
    private Integer patientGender;
    
    @ApiModelProperty(value = "商品列表")
    private List<SkuInfo> skuItems;
    
    @ApiModelProperty(value = "总售价")
    private BigDecimal prescriptionAmount;
    private Integer totalPrice;
    
    @ApiModelProperty(value = "创建时间")
    private Date createdAt;

    @ApiModelProperty(value = "推荐用药是否购药，0：未购，1：已购，3：少购买，4：已取消，5：已作废， 6：已作废处方，已购买， 7： 已作废处方，少购买")
    private Integer status;

    @ApiModelProperty(value = "患者用户中心id")
    private Long ucPatientId;

    @ApiModelProperty(value = "医生用户中心id")
    private Long ucDoctorId;

    @ApiModelProperty(value = "订单信息")
    private List<OrderInfoVO> orderInfoVOS;

    @ApiModelProperty(value = "售后信息")
    private List<PostSaleRelatedVO> postSaleVOS;

    @ApiModelProperty(value = "1:海南 2：桐庐")
    private String agencyId;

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

    @ApiModelProperty(value = "问诊诊费相关信息")
    private TreatmentServiceFeeSettingLogResponse treatmentServiceFeeSettingLogResponse;

    @ApiModelProperty(value = "施强健康logo地址")
    private String logoPath;

    public Integer getExpireStatus() {
        if (Objects.isNull(expireAt)) {
            return null;
        }
        return expireAt.before(new Date()) ? 1 : 0;
    }

    public Boolean getHasParentInstanceSn() {
        return StrUtil.isNotBlank(parentInstanceSn);
    }
}
