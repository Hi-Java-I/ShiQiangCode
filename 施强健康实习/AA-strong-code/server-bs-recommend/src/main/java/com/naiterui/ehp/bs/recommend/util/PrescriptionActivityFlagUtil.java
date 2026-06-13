package com.naiterui.ehp.bs.recommend.util;

import com.drstrong.health.common.enums.YesNoEnum;
import com.naiterui.ehp.bs.recommend.bean.MedicationRecom;
import com.naiterui.ehp.bs.recommend.enums.PresAccountStatusEnum;
import com.naiterui.ehp.bs.recommend.enums.PresCureStatusEnum;
import com.naiterui.ehp.bs.recommend.enums.RecomModifyEnum;
import org.apache.commons.lang3.StringUtils;

import java.util.Objects;

/**
 * @author lx
 * @date 2022/9/7 21:20
 */
public class PrescriptionActivityFlagUtil {

    public static final String ZERO_ZERO = "临观";
    public final static String CURING_FORMAT = "临观-%s";
    public final static String OTHER_FORMAT = "临观-%s-%s";
    public static final String RECOM_MODIFY = "推荐-修改";
    public static final String RECOM_UNMODIFY = "推荐-无修改";

    /**
     * 获取线上处方临观活动标志文字描述
     *
     * "0.无标识（无关联活动且非推荐处方）" +
     * "1.推荐-修改（无关联活动且推荐处方有修改）" +
     * "2.推荐-无修改（无关联活动且推荐处方无修改）" +
     * "3.临观-治疗中（有关联活动且临观状态为治疗中）" +
     * "4.需要根据治疗状态(cureStatus)和结算状态(accountStatus)判断展示：" +
     * "临观-有效(cureStatus=5)/无效(cureStatus=4)/失访(cureStatus=3)/治愈(cureStatus=2)" +
     * "结算状态: 待结算(accountStatus=0,1)/不结算(accountStatus=2)/确认结算(accountStatus=3,4)" +
     * "特殊情况两个状态都是0的时候 只展示临观标识" +
     * "举例：cureStatus=5,accountStatus=1时，展示：临观-有效-待结算 "
     *
     * @param activityFlag          是否临观：0否，1是
     * @param prescriptionSource    处方--处方开具入口：处方来源：1推荐方 2常用方 4新建处方
     * @param modify                处方--是否修改： 0否 1是
     * @param cureStatus            活动记录--治疗状态: 0:待判定/1:治疗中/2:治愈/3:失访/4:无效/5:有效
     * @param accountStatus         活动记录--结算状态: 0:待判定/1:待结算/2:不结算/3:线上结算/4:线下结算
     * @return {@link String}
     */
    public static String getActivityFlagDescForOnlineRecom(Integer activityFlag, Integer prescriptionSource, Integer modify, Integer cureStatus, Integer accountStatus){
        if (Objects.isNull(activityFlag) || !YesNoEnum.isYes(activityFlag)) {
            /**
             * 非临观处方，处理推荐和修改逻辑
             */
            if (Objects.equals(prescriptionSource, MedicationRecom.RECOM_SOURCE_RECOMMEND)) {
                // 推荐方，修改1
                if (Objects.equals(modify, RecomModifyEnum.MODIFIED.getValue())) {
                    return RECOM_MODIFY;
                }
                // 推荐方，未修改0
                if (Objects.equals(modify, RecomModifyEnum.UN_MODIFY.getValue())) {
                    return RECOM_UNMODIFY;
                }
                // 推荐方，不记修改2
                return StringUtils.EMPTY;
            }
            // 非推荐方
            return StringUtils.EMPTY;
        }

        if (cureStatus != null && accountStatus != null){
            /**
             * 临观处方，患者购买后，已生成活动记录
             */
            return getActivityFlagDescForLinGuanRecom(cureStatus, accountStatus);
        }

        /**
         *  临观处方，但是还未生成活动记录
         */
        return ZERO_ZERO;
    }

    /**
     * 获取线下处方临观活动标志文字描述
     * 线下处方没有推荐的逻辑
     *
     * @param cureStatus    活动记录--治疗状态: 0:待判定/1:治疗中/2:治愈/3:失访/4:无效/5:有效
     * @param accountStatus 活动记录--结算状态: 0:待判定/1:待结算/2:不结算/3:线上结算/4:线下结算
     * @return {@link String}
     */
    public static String getActivityFlagDescForOfflineRecom(Integer cureStatus, Integer accountStatus){
        if (cureStatus == null || accountStatus == null){
            return StringUtils.EMPTY;
        }
        return getActivityFlagDescForLinGuanRecom(cureStatus, accountStatus);
    }

    private static String getActivityFlagDescForLinGuanRecom(Integer cureStatus, Integer accountStatus) {
        // 治疗中，只展示治疗状态，不再展示结算状态
        if (Objects.equals(cureStatus, PresCureStatusEnum.CURE_ING.getCode())) {
            return String.format(CURING_FORMAT, PresCureStatusEnum.CURE_ING.getDisplay());
        }
        // 特殊情况两个状态都是0的时候 只展示临观标识
        if (Objects.equals(cureStatus, PresCureStatusEnum.WAIT_ASSERT.getCode()) && Objects.equals(accountStatus, PresCureStatusEnum.WAIT_ASSERT.getCode())) {
            return ZERO_ZERO;
        }
        // 其他情况，都展示
        return String.format(OTHER_FORMAT, PresCureStatusEnum.getDisplayByCode(cureStatus), PresAccountStatusEnum.getDisplayByCode(accountStatus));
    }
}
