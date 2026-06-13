package com.naiterui.ehp.bs.cms.modules.healthmall.model.activty;

import com.drstrong.health.product.model.response.product.PackageManageListVO;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.google.common.collect.Lists;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;

/**
 * huangpeng
 * 2023/7/10 14:00
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("套餐导出的公共字段")
public class PackageInfoVoExcel implements Serializable {

    private static final long serialVersionUID = -8596523624983972667L;

    private static final String PACKAGE_FILE_NAME = "单品套餐表格";

    /**
     * 表头
     */
    private static final List<String> PACKAGE_HEAD_LIST = Lists.newArrayList("套餐ID", "套餐名称", "后台品类", "套餐商品","药品系统标签", "店铺","套餐价", "活动状态", "活动时间", "创建时间", "备注");

    @ApiModelProperty("要导出的数据")
    private List<PackageManageListVO> resultDataList;

    /**
     * 设置文件名称
     */
    public String getFileName() {
        return PACKAGE_FILE_NAME;
    }

    /**
     * 设置表头
     */
    public List<List<String>> buildHeader() {
        List<List<String>> list = Lists.newArrayListWithCapacity(PACKAGE_HEAD_LIST.size());
        for (String head : PACKAGE_HEAD_LIST) {
            List<String> headList = new ArrayList<>();
            headList.add(head);
            list.add(headList);
        }
        return list;
    }

    /**
     * 组装 excel 内容
     */
    public List<List<String>> buildDataList() {
        // 最终的 excel 内容
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        List<List<String>> resultList = Lists.newArrayListWithCapacity(resultDataList.size());
        for (PackageManageListVO activityPackageInfoVO : resultDataList) {
            List<String> valueList = Lists.newArrayListWithCapacity(11);
            valueList.add(activityPackageInfoVO.getId().toString());
            valueList.add(activityPackageInfoVO.getActivityPackageName().toString());
            valueList.add(activityPackageInfoVO.getBackstageCategoryPathName());
            valueList.add(activityPackageInfoVO.getActivitySkuName());
            //补充药品标签系统字段
            valueList.add(activityPackageInfoVO.getMedicineSystemTag());
            valueList.add(activityPackageInfoVO.getStoreName());

            valueList.add(activityPackageInfoVO.getPrice().toString());
            valueList.add(activityPackageInfoVO.getActivityStatusName());
            String time = sdf.format(activityPackageInfoVO.getActivityStartTime()).toString() + " ~~ " + sdf.format(activityPackageInfoVO.getActivityEndTime()).toString();
            valueList.add(time);
            valueList.add(sdf.format(activityPackageInfoVO.getCreatedAt()));
            valueList.add(activityPackageInfoVO.getActivityPackageRemark());
            resultList.add(valueList);
        }
        return resultList;
    }
}
