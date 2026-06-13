package com.drstrong.health.common.vo.workBench;

import cn.hutool.core.util.ObjectUtil;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
@ApiModel("治疗方案数据")
public class TreatmentPlanDataVO {

    /**
     * 选中智能推荐方数据
     */
    private SelectIntelligentRecommendationData selectIntelligentRecommendationData;

    /**
     * 修改智能推荐方数据
     */
    private ModifyIntelligentRecommendationData modifyIntelligentRecommendationData;

    /**
     * 自选方数据
     */
    private SelfChoosePreData selfChoosePreData;


    @Data
    @ApiModel("选中智能推荐方数据")
    public static class SelectIntelligentRecommendationData implements Serializable {

        @ApiModelProperty("金额")
        private BigDecimal selectSales;

        @ApiModelProperty("选中数")
        private Integer selectCnt;

        @ApiModelProperty("系统推荐数")
        private Integer systemRecommendCnt;

        @ApiModelProperty("购买数")
        private Integer purchaseCnt;

        @ApiModelProperty("选中率")
        private BigDecimal selectRate;

        @ApiModelProperty("选中转化率")
        private BigDecimal selectConversionRate;

        public BigDecimal getSelectSales() {
            if (ObjectUtil.isNull(this.selectSales)) {
                return BigDecimal.ZERO;
            }
            return selectSales;
        }

        public Integer getSelectCnt() {
            if (ObjectUtil.isNull(this.selectCnt)) {
                return 0;
            }
            return selectCnt;
        }

        public Integer getSystemRecommendCnt() {
            if (ObjectUtil.isNull(this.systemRecommendCnt)) {
                return 0;
            }
            return systemRecommendCnt;
        }

        public Integer getPurchaseCnt() {
            if (ObjectUtil.isNull(this.purchaseCnt)) {
                return 0;
            }
            return purchaseCnt;
        }

        public BigDecimal getSelectRate() {
            if (ObjectUtil.isNull(this.selectRate)) {
                return BigDecimal.ZERO;
            }
            return selectRate;
        }

        public BigDecimal getSelectConversionRate() {
            if (ObjectUtil.isNull(this.selectConversionRate)) {
                return BigDecimal.ZERO;
            }
            return selectConversionRate;
        }
    }

    @Data
    @ApiModel("修改智能推荐方数据")
    public static class ModifyIntelligentRecommendationData implements Serializable {

        @ApiModelProperty("金额")
        private BigDecimal modifySales;

        @ApiModelProperty("修改数")
        private Integer modifyCnt;

        @ApiModelProperty("系统推荐数")
        private Integer systemRecommendCnt;

        @ApiModelProperty("转化率")
        private BigDecimal conversionRate;

        @ApiModelProperty("修改转化率")
        private BigDecimal modifyConversionRate;

        @ApiModelProperty("购买数")
        private Integer purchaseCnt;

        public BigDecimal getModifySales() {
            if (ObjectUtil.isNull(this.modifySales)) {
                return BigDecimal.ZERO;
            }
            return modifySales;
        }

        public Integer getModifyCnt() {
            if (ObjectUtil.isNull(this.modifyCnt)) {
                return 0;
            }
            return modifyCnt;
        }

        public Integer getSystemRecommendCnt() {
            if (ObjectUtil.isNull(this.systemRecommendCnt)) {
                return 0;
            }
            return systemRecommendCnt;
        }

        public BigDecimal getConversionRate() {
            if (ObjectUtil.isNull(this.conversionRate)) {
                return BigDecimal.ZERO;
            }
            return conversionRate;
        }

        public BigDecimal getModifyConversionRate() {
            if (ObjectUtil.isNull(this.modifyConversionRate)) {
                return BigDecimal.ZERO;
            }
            return modifyConversionRate;
        }

        public Integer getPurchaseCnt() {
            if (ObjectUtil.isNull(this.purchaseCnt)) {
                return 0;
            }
            return purchaseCnt;
        }
    }

    @Data
    @ApiModel("自选方数据")
    public static class SelfChoosePreData implements Serializable {

        @ApiModelProperty("金额")
        private BigDecimal selfSales;

        @ApiModelProperty("购买数")
        private Integer purchaseCnt;

        @ApiModelProperty("自选开具数")
        private Integer selfChoosePreCnt;

        @ApiModelProperty("自选转化率")
        private BigDecimal selfChooseConversionRate;

        public BigDecimal getSelfSales() {
            if (ObjectUtil.isNull(this.selfSales)) {
                return BigDecimal.ZERO;
            }
            return selfSales;
        }

        public Integer getPurchaseCnt() {
            if (ObjectUtil.isNull(this.purchaseCnt)) {
                return 0;
            }
            return purchaseCnt;
        }

        public Integer getSelfChoosePreCnt() {
            if (ObjectUtil.isNull(this.selfChoosePreCnt)) {
                return 0;
            }
            return selfChoosePreCnt;
        }

        public BigDecimal getSelfChooseConversionRate() {
            if (ObjectUtil.isNull(this.selfChooseConversionRate)) {
                return BigDecimal.ZERO;
            }
            return selfChooseConversionRate;
        }
    }
}
