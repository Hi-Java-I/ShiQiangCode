package com.naiterui.ehp.bs.recommend.bean;

import com.baomidou.mybatisplus.annotation.*;
import com.drstrong.health.common.dto.recommend.SkuInfo;
import com.drstrong.health.common.dto.recommend.UnionPrescriptionInfoDTO;
import com.drstrong.health.common.vo.recom.RecomItemParamVO;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.naiterui.ehp.bs.recommend.handler.PrescriptionRecommendationRelationSnapshotHandler;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;
import java.util.List;

@Data
@Accessors(chain = true)
@TableName(value = "prescription_recommendation_relation")
public class PrescriptionRecommendationRelation {

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 父实例编号，关联 prescription_instance_relation 表的 parent_sn
     */
    private String parentSn;

    /**
     * 推荐方编号
     */
    private String recommendationSn;


    /**
     * 推荐方是否修改：0-未修改 1-修改 无效字段，从snapshotJson中取出实际数量
     */
    @Deprecated
    private Integer recommendationModified;

    /**
     * 开具数量 无效字段
     */
    @Deprecated
    private Integer prescriptionQuantity;

    /**
     * 开具的详细信息
     */
    @TableField(value = "snapshot_json",typeHandler = PrescriptionRecommendationRelationSnapshotHandler.class)
    private PrescriptionRecommendationRelationSnapshot snapshotJson;

    /**
     * 版本号
     */
    @Version
    private Integer version;

    /**
     * 创建时间
     */
    @JsonFormat(pattern= "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;

    /**
     * 创建人
     */
    private Long createdBy;

    /**
     * 更新时间
     */
    @JsonFormat(pattern= "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date changedAt;

    /**
     * 更新人
     */
    private Long changedBy;

    /**
     * 删除标记  1：已删除  0 ：正常未删除
     */
    @TableLogic
    private Boolean delFlag;


    /**
     * 开方详细信息
     */
    @AllArgsConstructor
    @NoArgsConstructor
    @Data
    @Builder
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class PrescriptionRecommendationRelationSnapshot {

        @ApiModelProperty("推荐方模板编号列表")
        private List<String> recomTemplateSnList;
        @ApiModelProperty("处方父编号")
        private String parentInstanceSn;
        @ApiModelProperty("西药列表")
        private List<RecomItemParamVO> westernMedicines;
        @ApiModelProperty("协定方列表")
        private List<UnionPrescriptionInfoDTO> protocolPrescriptions;
        @ApiModelProperty("健康用品列表")
        private List<SkuInfo> healthProducts;
        @ApiModelProperty("开具数量")
        private Integer prescriptionQuantity;
        @ApiModelProperty("同一个父处方下该推荐方未修改数")
        private Integer notModifiedQuantity;
        @ApiModelProperty("同一个父处方下该推荐方修改数")
        private Integer modifiedQuantity;
        @ApiModelProperty("同一个父处方下该推荐方总数")
        private Integer totalQuantity;

    }


}
