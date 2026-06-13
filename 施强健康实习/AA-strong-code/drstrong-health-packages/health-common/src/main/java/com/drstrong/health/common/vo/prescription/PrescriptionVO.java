package com.drstrong.health.common.vo.prescription;

import com.drstrong.health.common.utils.DateUtil;
import com.drstrong.health.common.utils.DateUtils;
import com.drstrong.health.common.utils.JsonUtils;
import com.drstrong.health.common.vo.AssociationDetailVo;
import com.drstrong.health.common.vo.EffectiveRateVO;
import com.drstrong.health.common.vo.FrontCategoryVO;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

@Data
@ApiModel(value = "处方VO")
public class PrescriptionVO {

    @ApiModelProperty(value = "处方主键id")
    private Long id;

    @ApiModelProperty(value = "业务编号")
    private String bussinessSn;

    @ApiModelProperty(value = "审核状态:0/4-待省总审核,1-待医生审核,3审核通过,2-审核不通过")
    private Integer auditStatus;

    @ApiModelProperty(value = "处方编号")
    private String prescriptionSn;

    @ApiModelProperty(value = "方号")
    private String prescriptionNumber;

    @ApiModelProperty(value = "处方名称")
    private String prescriptionName;

    @ApiModelProperty(value = "互联网医院ID：0 桐庐与海南 1 海南 2桐庐")
    private Integer agencyId;

    private String agencyIdDesc;

    @ApiModelProperty(value = "处方类型 1:西医处方 2:中医处方 3:健康辅助方(暂未使用) 4:推荐处方")
    private Integer prescriptionType;

    @ApiModelProperty(value = "方业务类型 1:协定方 2:常用方 4:推荐处方")
    private Integer prescriptionBusinessType;

    @ApiModelProperty(value = "用法用量")
    private UsageDosageVO usageDosage;

    @ApiModelProperty("处方来源类型 1:平台 2:医生 3:合作")
    private Integer sourceType;

    @ApiModelProperty("处方来源子类型 11:医生自研合作 12:科室合作 3:平台")
    private Integer sourceSubType;

    @ApiModelProperty(value = "包含政策")
    private Boolean containPolicy;

    private String sourceTypeDesc;

    @ApiModelProperty(value = "是否可以编辑产权人")
    private Boolean canEditSourceUcId;

    @ApiModelProperty("处方来源人uc_Id")
    private Long sourceUcId;

    @ApiModelProperty("关联医生姓名")
    private String doctorName;

    @ApiModelProperty(value = "有效状态，0：无效，1：有效")
    private Integer efficientStatus;

    @ApiModelProperty(value = "使用次数")
    private Integer frequency;

    @ApiModelProperty(value = "version")
    private Integer version;

    @ApiModelProperty(value = "创建人")
    private Long createdBy;

    @ApiModelProperty(value = "数量")
    private Integer quantity;

    @ApiModelProperty(value = "使用状态：0 未使用 1 使用")
    private Integer useState;

    @ApiModelProperty(value = "首次使用：0 否 1 是")
    private Integer firstUse;

    @ApiModelProperty(value = "首次上架使用时间")
    @JsonFormat(pattern = DateUtil.DATE_TIME_FORMAT, timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date firstUseTime;

    @ApiModelProperty(value = "推荐排序权重")
    private Integer suggestWeight;

    @ApiModelProperty("sku是否显示 0：隐藏，1：显示")
    private Integer skuShowState;

    @ApiModelProperty(value = "创建时间")
    @JsonDeserialize(using = JsonUtils.LocalDateTimeDeserializer.class)
    @JsonFormat(pattern = DateUtils.YY_MM_DD_HH_MM_SS, timezone = "GMT+8")
    private LocalDateTime createdAt;

    @ApiModelProperty(value = "中药处方扩展信息")
    private ChinesePrescriptionInfoVO chinesePrescriptionInfo;

    @ApiModelProperty(value = "处方诊断列表")
    private List<PrescriptionDiagnosisVO> prescriptionDiagnosisList;

    @ApiModelProperty(value = "西医诊断列表")
    private List<PrescriptionDiagnosisVO> westernDiagnosisList;

    @ApiModelProperty(value = "中医证型列表")
    private List<PrescriptionDiagnosisVO> chineseDiagnosisList;

    @ApiModelProperty(value = "处方药品列表")
    private List<PrescriptionSkuVO> prescriptionSkuList;

    @ApiModelProperty("医生端展示开关：0-关闭  1-打开")
    private Integer effectiveDoctorShowSwitch;

    @ApiModelProperty(value = "有效率展示值的开关：0-展示系统有效率  1-展示自定义有效率")
    private Integer effectiveValueSwitch;

    @ApiModelProperty("价格变更提醒")
    private Boolean priceChangeRemindBd;

    @ApiModelProperty(value = "有效率：已处理好格式  直接展示即可")
    private String effectiveRate;

    @ApiModelProperty(value = "有效率是否展示：true为展示")
    private Boolean effectiveRateFlag;

    @ApiModelProperty("自定义有效率")
    private BigDecimal customEfficiency;

    @ApiModelProperty("关联处方明细")
    private String associatedBusinessId;

    @ApiModelProperty("中宝成品编码")
    private String zbProductCode;

    @ApiModelProperty("关联处方明细")
    private AssociationDetailVo associationDetailVo;

    @ApiModelProperty("承接创建时间")
    private Date createTime;

    @ApiModelProperty("【合作协定方】产权人是否可见:0-不可见,1-可见")
    private Integer oneselfVisibleFlag;

    @ApiModelProperty("可见角色")
    private List<Long> visibleRole;

    @ApiModelProperty("协定方发货提示信息")
    private String deliveryPromptMessage;

    @ApiModelProperty("协定方成分信息(为空表示不可见)")
    private List<AgreementIngredientInfoVO> ingredientInfo;

    @ApiModelProperty("自荐医生信息")
    private String selfRecommendDoctorInfo;

    @ApiModelProperty("自荐医生信息")
    private List<DoctorInfoVO> selfRecommendDoctorInfos;

    @ApiModelProperty("协定方平台是否可见:0-不可见,1-可见")
    private Integer platformVisibleFlag;

    @ApiModelProperty("协定方图片信息【BD端】")
    private String imageInfo;

    @ApiModelProperty("协定方图标信息【医生端】")
    private String iconInfo;

    @ApiModelProperty("协定方自荐医生ID")
    private List<Long> selfRecommendDoctorIds;

    @ApiModelProperty("协定方是否科室")
    private Integer relationDoctor;

    @ApiModelProperty("关联联合用药 0否 1是")
    private Integer relationUnionDrug;

    @ApiModelProperty("联合用药明细")
    private List<UnionDrugDetailVO.SkuInfoVO> relationUnionDrugList;

    @ApiModelProperty("联合用药数量")
    private Integer relationUnionDrugCount;

    @ApiModelProperty(value = "剂型：1 配方颗粒 2 丸剂 3粉剂")
    private Integer dosageType;

    @ApiModelProperty(value = "服用禁忌")
    private List<String> taboo;

    @ApiModelProperty(value = "合作协定方所属BD姓名")
    private String bdName;

    @ApiModelProperty(value = "合作协定方所属BD所在部门")
    private String dptName;

    @ApiModelProperty(value = "合作协定方所属BD所在大区")
    private String majorAreaName;

    @Deprecated
    @ApiModelProperty("协定方本批单数信息")
    private Integer thisBatchOrderCountInfo;

    @Deprecated
    @ApiModelProperty("协定方起做数量")
    private Integer agreementStartMakingQuantity;

    @ApiModelProperty("协定方分类信息")
    private List<FrontCategoryVO> prescriptionCategory;

    @ApiModelProperty("是否自动生成推荐方，默认生成")
    private Boolean automaticGenerateFlag = Boolean.TRUE;

    @ApiModelProperty("有效率/治愈率")
    private EffectiveRateVO effectiveRateVO;
}
