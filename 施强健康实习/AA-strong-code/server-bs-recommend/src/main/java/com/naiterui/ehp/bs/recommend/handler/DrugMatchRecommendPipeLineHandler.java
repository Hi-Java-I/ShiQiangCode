package com.naiterui.ehp.bs.recommend.handler;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.drstrong.health.common.enums.DelFlagEnum;
import com.drstrong.health.common.enums.RecommendPrescriptionCustomConfigTypeEnum;
import com.drstrong.health.common.request.prescription.RpMatchRecommendRequest;
import com.naiterui.ehp.bs.recommend.bean.MedicineRecommendedCustomConfigEntity;
import com.naiterui.ehp.bs.recommend.mapper.MedicineRecommendedCustomConfigMapper;
import com.naiterui.ehp.bs.recommend.service.MedicineRecommendedCustomConfigService;
import com.naiterui.ehp.bs.recommend.service.properties.RecommendConfigProperties;
import com.naiterui.ehp.bs.recommend.service.strategy.BestRecommendContext;
import com.naiterui.ehp.bs.recommend.service.strategy.BestResultRecommendStrategy;
import com.naiterui.ehp.bs.recommend.service.strategy.DrugMatchRecommendContext;
import com.naiterui.ehp.bs.recommend.service.strategy.DrugMatchRecommendStrategy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
public class DrugMatchRecommendPipeLineHandler {

    @Resource
    private RecommendConfigProperties recommendConfigProperties;

    @Resource
    private DrugMatchRecommendContext drugMatchRecommendContext;

    @Resource
    private BestRecommendContext bestRecommendContext;

    @Resource
    private MedicineRecommendedCustomConfigMapper medicineRecommendedCustomConfigMapper;

    /**
     * 顺序执行药品匹配推荐
     *
     * @param matchRecommendRequest
     */
    public void matchExecute(RpMatchRecommendRequest matchRecommendRequest) {

        if (recommendIt(matchRecommendRequest.getUcDoctorId())) {
            log.info("黑名单配置医生不执行药品匹配,ucDoctorId:{}", matchRecommendRequest.getUcDoctorId());
            return;
        }

        List<RecommendConfigProperties.DrugRecommendConfig> drugRecommendConfigs = recommendConfigProperties.getDrugRecommendConfigs();

        if (CollUtil.isEmpty(drugRecommendConfigs)) {
            log.info("为设置药品推荐配置项");
            return;
        }

        //推荐排序处理
        drugRecommendConfigs = drugRecommendConfigs.stream().filter(c -> c.getWeight() > 0)
                .sorted(Comparator.comparingInt(RecommendConfigProperties.DrugRecommendConfig::getWeight).reversed())
                .collect(Collectors.toList());

        for (RecommendConfigProperties.DrugRecommendConfig drugRecommendConfig : drugRecommendConfigs) {
            DrugMatchRecommendStrategy stateStrategy = drugMatchRecommendContext.getStateStrategy(drugRecommendConfig.getRpRecommendType());
            stateStrategy.getMatchRecommendResult(matchRecommendRequest);
        }
    }

    private boolean recommendIt(Long ucDoctorId) {
        LambdaQueryWrapper<MedicineRecommendedCustomConfigEntity> queryWrapper = new LambdaQueryWrapper<MedicineRecommendedCustomConfigEntity>()
                .eq(MedicineRecommendedCustomConfigEntity::getConfigType, RecommendPrescriptionCustomConfigTypeEnum.MEDICINE_RECOMMENDED_TYPE.getType())
                .eq(MedicineRecommendedCustomConfigEntity::getUcUserId, ucDoctorId)
                .eq(MedicineRecommendedCustomConfigEntity::getDelFlag, DelFlagEnum.NO.getValue());
        List<MedicineRecommendedCustomConfigEntity> medicineRecommendedCustomConfigEntities = medicineRecommendedCustomConfigMapper.selectList(queryWrapper);
        return CollUtil.isNotEmpty(medicineRecommendedCustomConfigEntities);
    }


    /**
     * 推荐处方、套餐最优推荐
     *
     * @param type
     * @param codes
     * @param num
     * @return
     */
    public String bestRecommendExecute(Integer type, List<String> codes, Integer num) {
        List<RecommendConfigProperties.BestResultConfig> bestResultConfigs = recommendConfigProperties.getBestResultConfigs();
        try {
            if (CollUtil.isNotEmpty(bestResultConfigs)) {
                //推荐排序处理
                RecommendConfigProperties.BestResultConfig bestResultConfig = bestResultConfigs.stream()
                        .sorted(Comparator.comparingInt(RecommendConfigProperties.BestResultConfig::getWeight).reversed()).findFirst().get();

                BestResultRecommendStrategy stateStrategy = bestRecommendContext.getStateStrategy(bestResultConfig.getBestResultType());
                return stateStrategy.getBestResultRecommend(type, codes, num);
            }
        } catch (Exception e) {
            log.error("匹配最优结果获取异常,type:{},codes:{},num:{}", type, codes, num, e);
        }
        return StrUtil.EMPTY;
    }
}
