package com.drstrong.health.datasync.model.mall.product;


import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.google.common.collect.Lists;
import lombok.Data;
import org.springframework.util.CollectionUtils;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * <p>
 * 药品基础分类
 * </p>
 *
 * @author zzw
 * @since 2023-06-06
 */
@Data
@TableName("pms_medicine_classification")
public class MedicineClassificationEntity implements Serializable {


    private static final long serialVersionUID = -4044204863617202894L;

    private Long id;

    private Long parentId;

    @TableField(exist = false)
    private List<MedicineClassificationEntity> children = Lists.newArrayList();

    /**
     * 分类名称
     */
    private String classificationName;

    /**
     * 类型：1 药理分类，2型剂分类，3药品分类，4安全分类，5原料分类
     */
    private Integer classificationType;

    /**
     * 排序
     */
    private Integer orderNum;

    /**
     * 分类编码
     */
    private String code;

    /**
     * 版本号
     */
    private Integer version;


    /**
     * 逻辑删除位：0-未删除，1-已删除
     */
    private Integer delFlag;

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


    public static <T extends MedicineClassificationEntity> List<T> listToTree(List<T> list) {
        if (CollectionUtils.isEmpty(list)) {
            return Lists.newArrayList();
        } else {
            Set<Long> parentIdSet = (Set) list.stream().map(MedicineClassificationEntity::getParentId).collect(Collectors.toSet());
            Set<Long> idSet = (Set) list.stream().map(MedicineClassificationEntity::getId).collect(Collectors.toSet());
            parentIdSet.removeAll(idSet);
            return (List) list.stream().filter((tree) -> {
                return parentIdSet.contains(tree.getParentId());
            }).map((tree) -> {
                return findChildren(tree, list);
            }).collect(Collectors.toList());
        }
    }

    private static <T extends MedicineClassificationEntity> T findChildren(T tree, List<T> list) {
        list.stream().filter((node) -> {
            return node.getParentId().equals(tree.getId());
        }).map((node) -> {
            return findChildren(node, list);
        }).forEachOrdered((children) -> {
            tree.getChildren().add(children);
        });
        return tree;
    }
}
