package com.drstrong.health.common.mq;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import lombok.experimental.Accessors;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Data
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
public class PrescriptionActionEventTraceMqMsg extends BaseMessage {
    /**
     * 行为业务编号(父处方编码)
     */
    private String userActionBusinessCode;

    /**
     * 医生用户中心id
     */
    private Long ucDoctorId;

    /**
     * 医生id
     */
    private Long doctorId;

    /**
     * 患者用户中心id
     */
    private Long ucPatientId;

    /**
     * 患者id
     */
    private Long patientId;

    /**
     * 用户层级关系
     */
    private String eventUser;

    /**
     * 行为列表
     */
    private List<PreAction> userActionList;

    /**
     * 扩展信息
     */
    private ExtraInfo extraInfo;


    @Data
    @Accessors(chain = true)
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class PreAction {
        /**
         * 页面名
         */
        private String pageName;

        /**
         * 按钮名
         */
        private String buttonName;

        /**
         * 时间
         */
        @JsonFormat(locale = "zh",  timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
        private Date actionTime;

        /**
         * 业务编码(推荐方code、续方父编号)
         */
        private String businessCode;

        /**
         * 数量
         */
        private BigDecimal businessNum;

        /**
         * 业务类型(如果是推荐方：推荐方类型)
         */
        private Integer businessType;

        /**
         * 关联ID(协定方-联合用药ID)
         */
        private Long associatedId;

        /**
         * 业务描述
         */
        private String businessTypeDesc;

        /**
         * 内容
         */
        private List<ActionContentInfo> contentInfos;
    }

    @Data
    @Accessors(chain = true)
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class ActionContentInfo {

        /**
         * 业务编码
         */
        private String businessCode;

        /**
         * 业务名称
         */
        private String businessName;

        /**
         * 数量
         */
        private String businessNum;

        /**
         * 类型
         */
        private String businessType;

        /**
         * 类型描述
         */
        private String businessTypeDesc;

    }

    @Data
    @Accessors(chain = true)
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class ExtraInfo {

        /**
         * sku来源
         */
        private List<SkuInfo> skuSourceList;

        /**
         * 药品信息
         */
        private List<SkuInfo> skuInfos;

        /**
         * 推荐方药品信息(最后一次选用的推荐方)
         */
        private List<SkuInfo> recommendSkuInfos;

        /**
         * 包含推荐方(0:不包含,1:包含)
         */
        private Integer containRecommend;

        /**
         * 推荐方是否修改(0:默认,1:未修改,2:修改)
         */
        private Integer recommendModify;

        /**
         * 系统是否推荐(0:未推荐,1:推荐)
         */
        private Integer systemRecommend;

        /**
         * 选中推荐(0:未选中,1:选中)
         */
        private Integer selectRecommend;

        /**
         * 子处方实例编号
         */
        private List<String> childPreInstanceSns;

        /**
         * 处方实例开具时间
         */
        @JsonFormat(locale = "zh",  timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
        private Date preCreateAt;

        /**
         * 续方编号
         */
        private String lastParentInstanceSn;

        /**
         * 组合方list
         */
        private List<CombinationPre> combinationPres;

        /**
         * 是否包含虚拟推荐方(0:不包含,1:包含)
         */
        private Integer containVirtualRecommend;

        /**
         * 虚拟推荐方是否修改(0:默认,1:未修改,2:修改)
         */
        private Integer recommendVirtualModify;

        /**
         * 系统是否虚拟推荐(0:未推荐,1:推荐)
         */
        private Integer systemVirtualRecommend;

        /**
         * 选中虚拟推荐(0:未选中,1:选中)
         */
        private Integer selectVirtualRecommend;

        /**
         * 虚拟推荐方list
         */
        private List<CombinationPre> virtualCombinationPres;

    }

    @Data
    @Accessors(chain = true)
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class SkuInfo {

        /**
         * skuId
         */
        private Long skuId;

        /**
         * skuCode
         */
        private String skuCode;

        /**
         * sku名称
         */
        private String skuName;

        /**
         * sku数量
         */
        private BigDecimal skuNum;

        /**
         * 商品类型
         */
        private Integer productType;

        /**
         * 来源类型(1:手动添加，4:推荐处方，5:组合方)
         */
        private Integer sourceType;

        /**
         * 来源编码(skuCode、组合方code、推荐处方code)
         */
        private String sourceCode;

        /**
         * 业务编码（目前是只有虚拟推荐方来源的包含了推荐处方的，会传对应的推荐处方编码）
         */
        private String businessCode;
    }

    @Data
    @Accessors(chain = true)
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class CombinationPre {

        /**
         * 组合方、推荐方编码
         */
        private String code;

        /**
         * 总数
         */
        private Integer num;

        /**
         * 补齐数量
         */
        private Integer repairNum;

        /**
         * 推荐方是否修改(0:默认,1:未修改,2:修改)
         */
        private Integer modify;
    }
}
