package com.naiterui.ehp.bs.cms.modules.recommend.vo;

import com.drstrong.health.common.sensitive.annotation.SensitiveMobile;
import com.drstrong.health.mybatis.crypt.EncryptField;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.naiterui.ehp.bs.cms.modules.oms.vo.OrderVO;
import com.naiterui.ehp.bs.cms.modules.recommend.vo.sub.MedicineDetail;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * @author guoyongxiang
 * @date 2019-06-18 17:06
 * @since 1.0.0
 */

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
public class HealthPrescriptionVO {

    private Long id;

    /**
     * 处方编号
     */
    @ApiModelProperty(value = "处方编号")
    private String serialNumber;
    /**
     * 订单id
     */
    private Long orderId;
    /**
     * 医生ID
     */
    @ApiModelProperty(value = "医生ID")
    private Long doctorId;

    /**
     * 医生姓名
     */
    @ApiModelProperty(value = "医生姓名")
    private String doctorName;

    /**
     * 医生手机号
     */
    @ApiModelProperty(value = "医生手机")
    @EncryptField
    // @SensitiveMobile
    private String doctorPhone;

    /**
     * 患者ID
     */
    @ApiModelProperty(value = "患者ID")
    private Long patientId;

    /**
     * 患者姓名
     */
    @ApiModelProperty(value = "患者姓名")
    private String patientName;

    /**
     * 患者手机号
     */
    @ApiModelProperty(value = "患者手机")
    @EncryptField
    // @SensitiveMobile
    private String patientPhone;

    /**
     * 患者性别(0:女, 1:男)
     */
    @ApiModelProperty(value = "患者性别(0:女, 1:男)")
    private Integer patientGender;

    /**
     * 患者年龄
     */
    @ApiModelProperty(value = "患者年龄")
    private Integer patientAge;

    /**
     * 患者年龄单位
     */
    @ApiModelProperty(value = "患者年龄单位")
    private String patientAgeUnit;

    /**
     * 互联网医院
     */
    @ApiModelProperty(value = "互联网医院")
    private String agencyName;


    /**
     * 推荐用药是否购药
     * 0：未购，1：已全部购买，2：已下单（未回调），3：部分购买, 4:已取消'
     */
    @ApiModelProperty(value = "推荐用药是否购药")
    private String status;

    /**
     * 药品列表
     */
    @ApiModelProperty(value = "药品列表")
    private List<RecomSku> skus;

    @ApiModelProperty(value = "中药材列表")
    private List<MedicineDetail> medicineDetails;
    @ApiModelProperty(value = "剂型")
    private String dosageType;
    @ApiModelProperty(value = "用法用量")
    private String usage;
    @ApiModelProperty(value = "服用禁忌")
    private String taboo;
    @ApiModelProperty(value = "医嘱")
    private String advice;
    @ApiModelProperty(value = "1 西药处方 2 中药处方")
    private Integer recomType;
    /**
     * 药品详情 --中药需求添加字段
     */
    private String medicineDetail;
    /**
     * 用法用量 --中药需求添加字段
     */
    private String usageDosage;
    /**
     * 审核信息
     */
    @ApiModelProperty(value = "审核信息")
    private AuditInfoVO audit;

    /**
     * 处方文件
     */
    @ApiModelProperty(value = "处方文件")
    private List<RecomFile> files;

    /**
     * 处方文件
     */
    @ApiModelProperty(value = "订单详情")
    private List<OrderVO> orders;

    @ApiModelProperty(value = "审核人")
    private String pharmacistName;

    @ApiModelProperty(value = "辅助方商品类型 0-自营 1-三方")
    private Integer productType;

    @ApiModelProperty("互联网医院")
    private Integer agencyId;

    @ApiModelProperty(value = "操作时间")
    private Date createdAt;

    @ApiModelProperty(value = "作废状态，0：正常，1：作废")
    private Integer invalid;

    @ApiModelProperty(value = "作废时间")
    private Date invalidAt;

    @ApiModelProperty(value = "过期状态，0：有效，1：失效")
    private Integer expireStatus;

    @ApiModelProperty(value = "过期时间，0：有效，1：失效")
    private Date expireAt;

    public Integer getExpireStatus() {
        if (Objects.isNull(expireAt)) {
            return 0;
        }
        return expireAt.before(new Date()) ? 1 : 0;
    }
}
