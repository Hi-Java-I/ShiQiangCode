package com.naiterui.ehp.bs.recommend.mapper.combination;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.drstrong.health.common.request.combination.CombinationPrescriptionListReq;
import com.drstrong.health.common.request.combination.QueryCombinationPrescriptionRequest;
import com.naiterui.ehp.bs.recommend.bean.combination.CombinationPrescriptionEntity;
import com.naiterui.ehp.bs.recommend.dto.CombinationPrescriptionInfoDTO;
import io.lettuce.core.dynamic.annotation.Param;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * @Author Zan
 * @Create 2024/12/31 10:59
 * @ClassName: CombinationPrescriptionMapper
 * @Description : 组合方主表Mapper
 */
@Mapper
public interface CombinationPrescriptionMapper extends BaseMapper<CombinationPrescriptionEntity> {

    List<CombinationPrescriptionInfoDTO> queryCombinationAndDetail(@Param("recomTemplateSnList") List<String> recomTemplateSnList);

    IPage<CombinationPrescriptionEntity> saleCombinationList(Page<CombinationPrescriptionEntity> pageParam, @Param("request") CombinationPrescriptionListReq request);

    IPage<CombinationPrescriptionEntity> queryCombinationPage(Page<CombinationPrescriptionEntity> pageParam, @Param("request") QueryCombinationPrescriptionRequest request);
}
