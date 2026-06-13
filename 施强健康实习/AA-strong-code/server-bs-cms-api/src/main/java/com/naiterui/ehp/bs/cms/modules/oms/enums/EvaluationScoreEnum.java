package com.naiterui.ehp.bs.cms.modules.oms.enums;

import lombok.Getter;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Objects;
import java.util.Optional;

/**
 * @author zws
 * 评价分
 */
@Getter
public enum EvaluationScoreEnum {
    /**
     * 一星 1<= <1.5
     */
    ONE_STAR(1, "1", "1.5"),
    /**
     * 二星 1.5<= <2.5
     */
    TWO_STAR(2, "1.5", "2.5"),
    /**
     * 三星 2.5<= <3.5
     */
    THREE_STAR(3, "2.5", "3.5"),
    /**
     * 四星 3.5<= <4.5
     */
    FOUR_STAR(4, "3.5", "4.5"),
    /**
     * 五星 4.5<=
     */
    FIVE_STAR(5, "4.5", null),

    ;
    /**
     * 评价分
     */
    private final Integer star;
    /**
     * 下线
     */
    private final String downStar;
    /**
     * 上线
     */
    private final String upStar;

    EvaluationScoreEnum(Integer star, String downStar, String upStar) {
        this.star = star;
        this.downStar = downStar;
        this.upStar = upStar;
    }

    /**
     * 是否是当前星级
     * */
    public boolean isNowStar(BigDecimal score) {
        if(score == null){
            return false;
        }
        if(this.getUpStar() == null){
            return score.compareTo(new BigDecimal(this.getDownStar())) >= 0;
        }
        return score.compareTo(new BigDecimal(this.getDownStar())) >= 0 && score.compareTo(new BigDecimal(this.getUpStar())) < 0;
    }

    /**
     * 根据分数获取星级
     */
    public static Integer getStar(BigDecimal score) {
        if (score == null) {
            return null;
        }
        EvaluationScoreEnum evaluationScoreEnum = Arrays.stream(EvaluationScoreEnum.values()).filter(x -> x.isNowStar(score))
                .findFirst().orElse(null);
        return Optional.ofNullable(evaluationScoreEnum)
                .map(EvaluationScoreEnum::getStar)
                .orElse(null);
    }

    /**
     * 根据星级获取枚举
     * */
    public static EvaluationScoreEnum getEvaluationScoreEnumByStar(Integer star){
        return Arrays.stream(EvaluationScoreEnum.values())
                .filter(x -> Objects.equals(x.getStar(), star))
                .findFirst().orElse(null);
    }
}
