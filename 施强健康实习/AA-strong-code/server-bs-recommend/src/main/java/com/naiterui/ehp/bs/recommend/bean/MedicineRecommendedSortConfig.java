package com.naiterui.ehp.bs.recommend.bean;

import com.google.common.collect.Lists;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * @author huangpeng
 * @description 推荐药品排序配置
 * @since 2024/8/13
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class MedicineRecommendedSortConfig implements Serializable {

    private static final long serialVersionUID = 1L;

    private List<RecommendedSortInfo> recommendedSortInfoList;

    /**
     * 诊断ID集合(黑名单)
     */
    @Builder.Default
    private List<Long> diagnosisIdList = Lists.newArrayList();

    /**
     * 协定方编码集合(白名单)
     */
    @Builder.Default
    private List<String> prescriptionSnList = Lists.newArrayList();

    /**
     * 列表展示个数(-1表示不限制个数)
     */
    @Deprecated
    private Integer totalshowCount;

    /**
     * -1 or 3
     */
    private Integer startCount;

    @Deprecated
    private Integer showTypeCount;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class RecommendedSortInfo implements Serializable {

        private static final long serialVersionUID = 1L;

        private List<SortInfo> sortInfoList;

        /**
         * 展示类型的个数
         */
        private Integer showTypeCount;

        @Data
        @AllArgsConstructor
        @NoArgsConstructor
        @Builder
        public static class SortInfo implements Serializable {

            private static final long serialVersionUID = 1L;

            /**
             * 排序类型
             */
            private Integer recommendedType;

            /**
             * 展示个数(-1表示不限制个数)
             */
            @Deprecated
            private Integer showCount;
        }
    }

}
