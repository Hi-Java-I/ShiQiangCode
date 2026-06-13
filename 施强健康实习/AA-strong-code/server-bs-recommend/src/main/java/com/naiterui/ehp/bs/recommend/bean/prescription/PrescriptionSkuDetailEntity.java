package com.naiterui.ehp.bs.recommend.bean.prescription;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * <p>
 * 处方主体关联药品表
 * </p>
 *
 * @author zhangzhenwu
 * @since 2023-12-12
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
@TableName(value = "prescription_sku_detail", autoResultMap = true)
public class PrescriptionSkuDetailEntity implements Serializable {

    private static final long serialVersionUID = 3820228399479407971L;


    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 处方编号
     */
    private String prescriptionSn;

    /**
     * sku类型 1:西药 2:中药
     */
    private Integer skuType;

    /**
     * skuCode
     */
    private String skuCode;

    /**
     * skuName
     */
    private String skuName;

    /**
     * 药品数量(西药数量,中药为克)
     */
    private BigDecimal skuNum;

    /**
     * 可见:0-不可见,1-可见
     */
    private Integer visibleFlag;

    /**
     * 版本号
     */
    private Integer version;

    /**
     * 创建人
     */
    private Long createdBy;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 修改人
     */
    private Long changedBy;

    /**
     * 修改时间
     */
    private LocalDateTime changedAt;

    /**
     * 逻辑删除位：0-未删除，1-已删除
     */
    private Integer delFlag;

}
