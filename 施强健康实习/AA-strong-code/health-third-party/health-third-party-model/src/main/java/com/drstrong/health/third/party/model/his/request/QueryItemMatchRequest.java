package com.drstrong.health.third.party.model.his.request;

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
 * @date 2023/4/14 9:11
 */
@EqualsAndHashCode(callSuper = true)
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ApiModel("4.1.20 药品耗材收费项目对照查询")
public class QueryItemMatchRequest extends HisApiRequestCommon implements Serializable {

    @ApiModelProperty("项目列表")
    private List<ItemVO> itemlist;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    @ApiModel("4.1.20 药品耗材收费项目对照查询 项目列表")
    public static class ItemVO {
        @ApiModelProperty("对应药品目录中的：med_list_codg , 对应耗材目录中的：mcs_id ,对应收费项目目录中的：med_item_id")
        private String org_item_id;

        @ApiModelProperty("目录类别：见字典（目录类别list_type)")
        private String list_type;
    }
}
