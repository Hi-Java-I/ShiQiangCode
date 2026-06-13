package com.naiterui.ehp.bs.cms.modules.report.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import com.naiterui.ehp.bs.cms.modules.report.vo.RecordDayInfoVO;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.springframework.transaction.annotation.Transactional;

/**
 * 每日处方和销售汇总数据
 */
@DS(DsName.EHP)
public interface ExportRecommendAndOrderDayReportMapper {

    /**
     * 中药配方颗粒处方情况 - 处方医生数
     *
     * @param startTime
     * @param endTime
     * @return
     */
    @Select("SELECT " +
            " count(DISTINCT a.doctor_id) " +
            "FROM " +
            " recom_audit_log a " +
            "JOIN dr_medication_recom r ON a.recom_id = r.id " +
            "WHERE " +
            "a.created_at >= #{startTime} " +
            "AND a.created_at <= #{endTime} " +
            "AND r.recom_type = 2")
    @Transactional(readOnly = true)
    Long chineseDoctorNum(@Param("startTime") String startTime, @Param("endTime") String endTime);


    /**
     * 中药配方颗粒处方情况 - 总处方单数
     *
     * @param startTime
     * @param endTime
     * @return
     */
    @Select("SELECT " +
            "count(*) " +
            "FROM " +
            "recom_audit_log a " +
            "JOIN dr_medication_recom r ON a.recom_id = r.id " +
            "WHERE " +
            "a.created_at >= #{startTime}" +
            "AND a.created_at <= #{endTime} " +
            "AND r.recom_type = 2")
    @Transactional(readOnly = true)
    Long chineseAllRecomNum(@Param("startTime") String startTime, @Param("endTime") String endTime);


    /**
     * 中药配方颗粒处方情况 - 购买处方数
     *
     * @param startTime
     * @param endTime
     * @return
     */
    @Select("SELECT " +
            "count(*) " +
            "FROM " +
            "recom_audit_log a " +
            "JOIN dr_medication_recom r ON a.recom_id = r.id " +
            "WHERE " +
            "a.created_at >= #{startTime} " +
            "AND a.created_at <= #{endTime} " +
            "AND r.recom_type = 2 " +
            "AND r.status in(1,2,3)")
    @Transactional(readOnly = true)
    Long chineseBuyRecommedNum(@Param("startTime") String startTime, @Param("endTime") String endTime);

    /**
     * 平台总处方情况 - 处方医生数
     *
     * @param startTime
     * @param endTime
     * @return
     */
    @Select("SELECT " +
            "count(DISTINCT doctor_id) " +
            "FROM " +
            "recom_audit_log " +
            "WHERE " +
            "created_at >= #{startTime} " +
            "AND created_at <= #{endTime}")
    @Transactional(readOnly = true)
    Long doctorNum(@Param("startTime") String startTime, @Param("endTime") String endTime);


    /**
     * 平台总处方情况 - 总处方单数
     *
     * @param startTime
     * @param endTime
     * @return
     */
    @Select("SELECT " +
            "count(*) " +
            "FROM " +
            "recom_audit_log " +
            "WHERE " +
            "created_at >=  #{startTime} " +
            "AND created_at <= #{endTime} ")
    @Transactional(readOnly = true)
    Long allRecomNum(@Param("startTime") String startTime, @Param("endTime") String endTime);


    /**
     * 平台总处方情况 - 购买处方数
     *
     * @param startTime
     * @param endTime
     * @return
     */
    @Select("SELECT " +
            "count(*) " +
            "FROM " +
            "recom_audit_log a " +
            "JOIN dr_medication_recom r ON a.recom_id = r.id " +
            "WHERE " +
            "a.created_at >=  #{startTime} " +
            "AND a.created_at <=  #{endTime} " +
            "AND r.status in(1,2,3)")
    @Transactional(readOnly = true)
    Long buyRecomNum(@Param("startTime") String startTime, @Param("endTime") String endTime);

    /**
     * 中药配方颗粒日销售额
     */
    @Transactional(readOnly = true)
    Long chineseSalesFee(@Param("day") String day);

    /**
     * 日销售额
     */
    @Transactional(readOnly = true)
    Long salesFee(@Param("day") String day);

    /**
     * 月销售额
     */
    @Transactional(readOnly = true)
    Long monthSalesFee(@Param("month") String month);

    /**
     * 销售额 - 总销售额
     */
    @Transactional(readOnly = true)
    Long totalSalesFee();

    /**
     * 日和月新特药销售额
     */
    @Transactional(readOnly = true)
    RecordDayInfoVO selectSpecialFee(@Param("day") String day, @Param("month") String month);

}
