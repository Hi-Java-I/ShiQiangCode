package com.drstrong.health.common.dto.prescription;

import com.drstrong.health.common.vo.FrontCategoryVO;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * @author zhangzhenwu
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "协定方DTO", description = "协定方DTO")
@JsonIgnoreProperties(ignoreUnknown = true)
public class ProtocolPrescriptionDTO implements Serializable {

    private static final long serialVersionUID = 7046320334444365490L;

    @ApiModelProperty("ID")
    private Long id;

    @ApiModelProperty("处方编号")
    private String prescriptionSn;

    @ApiModelProperty("处方编号列表")
    private List<String> prescriptionSnList;

    @ApiModelProperty("方号")
    private String prescriptionNumber;

    @ApiModelProperty("处方名称")
    private String prescriptionName;

    @ApiModelProperty("排序")
    private Integer suggestWeight;

    @ApiModelProperty("剂型")
    private Integer dosageType;

    @ApiModelProperty(value = "互联网医院ID")
    private Integer agencyId;

    @ApiModelProperty("处方来源类型 1:平台 2:医生 3:合作")
    @NotNull(message = "处方来源类型不能为空")
    private Integer sourceType;

    @ApiModelProperty("处方来源人uc_Id")
    private Long sourceUcId;

    @ApiModelProperty("推荐理由")
    private String recomReason;

    @ApiModelProperty("来源备注")
    private String sourceRemark;

    @ApiModelProperty("功效")
    private String efficacy;

    @ApiModelProperty("适用人群")
    private String indications;

    @ApiModelProperty("价格，单位:元")
    private BigDecimal price;

    @ApiModelProperty("后台配置的基础使用次数")
    private Integer baseFrequencyNum;

    @ApiModelProperty(value = "医生使用人数")
    private Integer doctorUseNum;

    @Deprecated
    @ApiModelProperty("是否允许查看剂量，0否 1是")
    private Integer dosagesShowState;

    @ApiModelProperty("sku是否显示 0：隐藏，1：显示")
    private Integer skuShowState;

    @ApiModelProperty(value = "医生端展示开关：0-关闭  1-打开", required = true)
    private Integer effectiveDoctorShowSwitch;

    @ApiModelProperty("推荐处方有效率是否展示 0否 1是")
    private Integer efficientShowState;

    @ApiModelProperty(value = "自定义有效率", required = true)
    private BigDecimal customEfficiency;

    @ApiModelProperty(value = "有效率展示值的开关：0-展示系统有效率  1-展示自定义有效率", required = true)
    private Integer effectiveValueSwitch;

    @ApiModelProperty("处方禁忌")
    private List<String> prescriptionTabooInfo;

    @ApiModelProperty("用法用量")
    private UsageDosageDTO usageDosage;

    @ApiModelProperty(value = "使用状态")
    private Integer useState;

    @ApiModelProperty("处方类型 1:西医处方 2:中医处方 3:健康辅助方(暂未使用) 4:推荐处方")
    private Integer prescriptionType;

    @ApiModelProperty("处方业务类型 1:协定方 2:常用方 4:推荐处方")
    private Integer prescriptionBusinessType;

    @ApiModelProperty(value = "操作人ucId")
    private Long operatorUcId;

    @ApiModelProperty(value = "操作人姓名")
    private String operatorUcName;

    @ApiModelProperty(value = "参考文献")
    private List<BibliographyDTO> bibliography;

    @ApiModelProperty("诊断列表")
    private List<CommonDiagnosisDTO> diagnosisList;

    @ApiModelProperty("药品列表")
    private List<PrescriptionSkuDTO> skuList;

    @ApiModelProperty(value = "价格变更", hidden = true)
    private Boolean priceChangeUpdate;

    @ApiModelProperty(value = "原价格", hidden = true)
    private BigDecimal beforePrice;

    @ApiModelProperty(value = "首次上架使用", hidden = true)
    private Boolean isFirstUse;

    @ApiModelProperty("中宝成品编码")
    private String zbProductCode;

    @ApiModelProperty("【合作协定方】产权人是否可见:0-不可见,1-可见")
    private Integer oneselfVisibleFlag;

    @ApiModelProperty("可见角色")
    private List<Long> visibleRole;

    @ApiModelProperty("自荐医生id")
    private List<Long> selfRecommendDoctorInfoIds = new ArrayList<>();

    @ApiModelProperty("推荐处方分类信息")
    private List<FrontCategoryVO> prescriptionCategory;

    @ApiModelProperty("是否自动生成推荐方，默认不生成")
    private Boolean automaticGenerateFlag = Boolean.FALSE;
}
