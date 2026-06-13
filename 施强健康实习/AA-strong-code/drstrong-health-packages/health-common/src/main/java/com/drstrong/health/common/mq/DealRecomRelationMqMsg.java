package com.drstrong.health.common.mq;

import com.drstrong.health.common.dto.recommend.SkuInfo;
import com.drstrong.health.common.dto.recommend.UnionPrescriptionInfoDTO;
import com.drstrong.health.common.vo.recom.RecomItemParamVO;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DealRecomRelationMqMsg extends BaseMessage{
    @ApiModelProperty(value = "推荐方模板编号列表")
    private List<String> recomTemplateSnList;

    @ApiModelProperty(value="处方父编号")
    private String parentInstanceSn;

    @ApiModelProperty(value = "西药列表")
    private List<RecomItemParamVO> westernMedicines;

    @ApiModelProperty("协定方列表")
    private List<UnionPrescriptionInfoDTO> protocolPrescriptions;

    @ApiModelProperty(value = "健康用品列表")
    private List<SkuInfo> healthProducts;

}
