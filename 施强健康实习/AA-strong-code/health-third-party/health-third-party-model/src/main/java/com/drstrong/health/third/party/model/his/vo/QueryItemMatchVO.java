package com.drstrong.health.third.party.model.his.vo;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * @author liuqiuyi
 * @date 2023/4/14 9:16
 */
@EqualsAndHashCode(callSuper = true)
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("4.1.20 药品耗材收费项目对照查询 返回值")
public class QueryItemMatchVO extends HisApiResponseCommonVO implements Serializable {

    @ApiModelProperty("项目列表")
    private List<ItemMatchVO> itemmatchlist;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    @ApiModel("4.1.20 药品耗材收费项目对照查询 项目列表 返回值")
    public static class ItemMatchVO implements Serializable {
        @ApiModelProperty("")
        private String org_item_id;

        @ApiModelProperty("目录类别：见字典（目录类别list_type)")
        private String list_type;

        @ApiModelProperty("见字典：对照标志match_flag")
        private String match_flag;

        @ApiModelProperty("医保项目编码")
        private String medins_item_code;

        @ApiModelProperty("医保项目名称")
        private String medins_item_name;

        @ApiModelProperty("医保项目规格")
        private String medins_item_spec;

        @ApiModelProperty("医保项目单位")
        private String medins_item_unt;

        @ApiModelProperty("医保项目等级")
        private String medins_item_medlevel;

        @ApiModelProperty("医保项目生成企业名称")
        private String medins_item_prodentp_name;
    }
}
