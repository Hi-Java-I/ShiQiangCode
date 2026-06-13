package com.naiterui.ehp.bs.cms.common.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.google.common.collect.Lists;
import com.naiterui.common.redis.RedisUtil;
import com.naiterui.ehp.bs.cms.common.constants.CacheConstants;
import com.naiterui.ehp.bs.cms.modules.dataCenter.dto.OperHomeDTO;
import com.naiterui.ehp.bs.cms.modules.dataCenter.dto.SalesHomeDTO;
import com.naiterui.ehp.bs.cms.modules.maintain.po.CmsCityPO;
import com.naiterui.ehp.bs.cms.modules.maintain.vo.CmsCityVO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class BaseTree extends BaseEntity implements java.io.Serializable {
    private static final long serialVersionUID = 751680820752568717L;

    @ApiModelProperty(value = "parentId")
    private Long parentId;

    @TableField(exist = false)
    @ApiModelProperty(value = "子节点")
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private List<? super BaseTree> children = Lists.newArrayList();

    public static <T extends BaseTree> List<T> listToTree(List<T> list) {
        Set<Long> parentIdSet = list.stream().map(BaseTree::getParentId).collect(Collectors.toSet());
        Set<Long> idSet = list.stream().map(BaseTree::getId).collect(Collectors.toSet());
        parentIdSet.removeAll(idSet);
        //用递归找子。
        return list.stream()
                   .filter(tree -> parentIdSet.contains(tree.getParentId()))
                   .map(tree -> findChildren(tree, list))
                   .collect(Collectors.toList());
    }

    private static <T extends BaseTree> T findChildren(T tree, List<T> list) {
        list.stream()
            .filter(node -> node.getParentId().equals(tree.getId()))
            .map(node -> findChildren(node, list))
            .forEachOrdered(children -> tree.getChildren().add(children));
        return tree;
    }

    /**
     * 获取cms结构省市区
     * @param list
     */
    public static List<CmsCityVO> toCmsCityTree(List<CmsCityPO> list){
        Object cmsCityobject = RedisUtil.valueOps().getObject(CacheConstants.HANDLE_CITY);
        if(cmsCityobject != null){
            return (List<CmsCityVO>)cmsCityobject;
        }
        List<CmsCityPO> cityTreeList =listToTree(list);
        List<? super BaseTree> children = cityTreeList.get(0).getChildren();
        //转换后的省市区
        List<CmsCityVO> provinceList = new ArrayList<>();
        //省
        children.forEach(c1->{
            CmsCityPO province = (CmsCityPO) c1;
            //转换后的市
            List<CmsCityVO> cityList = new ArrayList<>();
            //市
            List<? super BaseTree> cityChildList = province.getChildren();
            cityChildList.forEach(c2->{
                CmsCityPO city = (CmsCityPO) c2;
                CmsCityVO cmsCityVO = new CmsCityVO();
                cmsCityVO.setValue(city.getId());
                cmsCityVO.setLabel(city.getName());
                //区
                List<? super BaseTree> areaChildList = city.getChildren();
                //转化后的区
                List<CmsCityVO> areaList = new ArrayList<>();
                areaChildList.forEach(c3->{
                    CmsCityPO area = (CmsCityPO) c3;
                    CmsCityVO cmsAreaVO = new CmsCityVO();
                    cmsAreaVO.setValue(area.getId());
                    cmsAreaVO.setLabel(area.getName());
                    areaList.add(cmsAreaVO);
                });
                cmsCityVO.setChildren(areaList);
                cityList.add(cmsCityVO);
            });
            CmsCityVO cmsProvinceVO = new CmsCityVO();
            cmsProvinceVO.setValue(province.getId());
            cmsProvinceVO.setLabel(province.getName());
            cmsProvinceVO.setChildren(cityList);
            provinceList.add(cmsProvinceVO);
        });
        RedisUtil.valueOps().setObject(CacheConstants.HANDLE_CITY,provinceList);
        return provinceList;
    }

    /**
     * 首页树形转换
     * @param list
     * @param <T>
     * @return
     */
    public static List<OperHomeDTO> listOperHomeDTOToTree(List<OperHomeDTO> list) {
        Set<Long> parentIdSet = list.stream().map(OperHomeDTO::getParentId).collect(Collectors.toSet());
        Set<Long> idSet = list.stream().map(OperHomeDTO::getId).collect(Collectors.toSet());
        parentIdSet.removeAll(idSet);
        //用递归找子。
        return list.stream()
                .filter(tree -> parentIdSet.contains(tree.getParentId()))
                .map(tree -> findOperHomeDTOChildren(tree, list))
                .collect(Collectors.toList());
    }

    private static OperHomeDTO findOperHomeDTOChildren(OperHomeDTO tree, List<OperHomeDTO> list) {
        list.stream()
                .filter(node -> node.getParentId().equals(tree.getId()))
                .map(node -> findOperHomeDTOChildren(node, list))
                .forEachOrdered(children -> tree.getChildren().add(children));
        return tree;
    }
    
    /**
     * 首页树形转换
     * @param list
     * @param <T>
     * @return
     */
    public static List<SalesHomeDTO> listSalesHomeDTOToTree(List<SalesHomeDTO> list) {
        Set<Long> parentIdSet = list.stream().map(SalesHomeDTO::getParentId).collect(Collectors.toSet());
        Set<Long> idSet = list.stream().map(SalesHomeDTO::getId).collect(Collectors.toSet());
        parentIdSet.removeAll(idSet);
        //用递归找子。
        return list.stream()
                .filter(tree -> parentIdSet.contains(tree.getParentId()))
                .map(tree -> findSalesrHomeDTOChildren(tree, list))
                .collect(Collectors.toList());
    }

    private static SalesHomeDTO findSalesrHomeDTOChildren(SalesHomeDTO tree, List<SalesHomeDTO> list) {
        list.stream()
                .filter(node -> node.getParentId().equals(tree.getId()))
                .map(node -> findSalesrHomeDTOChildren(node, list))
                .forEachOrdered(children -> tree.getChildren().add(children));
        return tree;
    }
}
