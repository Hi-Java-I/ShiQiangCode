package com.naiterui.ehp.bs.cms.modules.oms.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import com.naiterui.ehp.bs.cms.modules.oms.dto.EvaluationUpdateDTO;
import com.naiterui.ehp.bs.cms.modules.oms.entity.EfEvaluation;
import com.naiterui.ehp.bs.cms.modules.oms.vo.EfEvaluationVO;
import com.naiterui.ehp.bs.cms.modules.oms.vo.InitEvaluationTempReceiveVO;
import com.naiterui.ehp.bs.cms.modules.oms.vo.OrderVO;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;


/**
 * <p>
 * 评价 Mapper 接口
 * </p>
 *
 * @author lx
 * @since 2022-04-12
 */
@DS(DsName.EHP)
public interface EfEvaluationMapper extends BaseMapper<EfEvaluation> {


    Set<Long> getSizeLimit(LocalDateTime localDateTime);

    /**
     * 批量自动审核
     * @param ids
     */
    void batchUpdate(@Param("ids") Set<Long> ids);

    /**
     * 查找批量更新失败的数据
     * @param ids
     * @return
     */
    Set<Long> getSizeLimitFail(@Param("ids")Set<Long> ids);

    /**
     * 查找审核通过的评价
     * @param evaluationIdList
     * @return
     */
    List<Long> getAuditIds(@Param("list")List<Long> evaluationIdList);

    /**
     * 查找审核通过的评价
     * @param evaluationIdList
     * @return
     */
    List<Long> selectChosenIds(@Param("list")List<Long> evaluationIdList);



    /**
     * 获取未初始化id
     * @return
     */
    List<EfEvaluation> getUnInit();

    /**
     * 批量更新 5000条数据
     * @param list
     * @param type
     */
    void updateInitEvaluationLimit(@Param("list") List<OrderVO> list, @Param("type")Integer type);

    /**
     * 批量更新医生老id 名字 及患者老Id名字
     * @param evaluations
     */
    void batchUpdateOldId(@Param("list")List<EfEvaluationVO> evaluations);

    /**
     * 获取id集合中已评价的数量
     *
     * @param idList
     * @return
     */
    Integer getEvaluateNumberByIdList(@Param("list") List<Long> idList);

    /**
     * 批量审核评价
     *
     * @param evaluationUpdateDTO
     * @return
     */
    Boolean updateAuditEfEvaluation(@Param("evaluationUpdateDTO") EvaluationUpdateDTO evaluationUpdateDTO);

    /**
     * 批量精选评价
     *
     * @param evaluationUpdateDTO
     * @return
     */
    Boolean updateChosenEfEvaluation(@Param("evaluationUpdateDTO") EvaluationUpdateDTO evaluationUpdateDTO);

    /**
     * 获取医助名字
     * @return
     */
    List<Long> getasdAssitstant();



    /**
     * 获取数量
     * @return
     */
    Integer selectEvaluationCount();

    /**
     * 获取一月前未评价的
     * @param localDateTime
     * @return
     */
    Set<Long> getAutoSizeLimit(LocalDateTime localDateTime);

    /**
     * 批量评价且审核
     * @param ids
     */
    void batchAutoUpdate(@Param("ids")Set<Long> ids);

    /**
     * 查找未评价数据
     * @param ids
     * @return
     */
    Set<Long> getAutoSizeLimitSuccess(@Param("ids")Set<Long> ids);

    /**
     * 一次性接口 处理历史数据用
     * @param consultIds
     * @return
     */
    List<InitEvaluationTempReceiveVO> getEvaluationInfosByConsultIds(@Param("consultIds") List<Long> consultIds);

    int handleEvaluationAgencyId();
}
