package com.naiterui.ehp.bs.recommend.bo;

import com.drstrong.health.common.vo.prescription.PrescriptionSkuVO;
import com.drstrong.health.common.vo.prescription.UsageDosageVO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @author admin
 */

@Data
public class RelationPrescriptionBO {

    /**
     * 协定方编号
     */
    private String prescriptionSn;

    /**
     * 协定方名称
     */
    private String prescriptionName;

    /**
     * 有效状态
     */
    private Integer efficientStatus;

    /**
     * 使用状态
     */
    private Integer useState;

    /**
     * 关联数量
     */
    private Integer relationNum;


    /**
     * 推荐处方编号
     */
    private String recommendPrescriptionSn;

    /**
     * 推荐处方id
     */
    private Long recommendPrescriptionId;


    /**
     * 处方药品列表
     */
    private List<PrescriptionSkuVO> prescriptionSkuList;


    /**
     * 处方用药周期
     */
    private UsageDosageVO usageDosage;

    /**
     * 处方禁忌
     */
    private List<String> taboo;

    /**
     * 剂量类型：1 颗粒剂量  2 丸剂
     */
    private Integer dosageType;

}
