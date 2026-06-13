package com.naiterui.ehp.bs.recommend.controller.diagnosis;

import java.util.List;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.naiterui.common.redis.RedisUtil;
import com.naiterui.ehp.bp.support.exception.BaseExceptionCodes;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.recommend.service.IDrDiagnosisService;
import com.naiterui.ehp.bs.recommend.util.PropertyValueConstants;
import com.naiterui.ehp.bs.recommend.vo.diagnosis.ThirdDiagnosisSyncVO;

/**
 * @author guoyongxiang
 * @date 2018/11/19 15:15
 * @since 1.0.0
 * @Desc 施强没有用到这个逻辑
 */
@RequestMapping("third/diagnosis")
@RestController
@Deprecated
public class ThirdDiagnosisController {

    private Logger LOGGER = LoggerFactory.getLogger(ThirdDiagnosisController.class);

    @Autowired
    private IDrDiagnosisService drDiagnosisService;

    //TODO: 暂时没有用到
    @RequestMapping("sync")
    public String sync(@RequestBody List<ThirdDiagnosisSyncVO> vo){
        LOGGER.info("药品适应关键字同步start size:{}", vo.size());
        long start = System.currentTimeMillis();
        if(vo.isEmpty()){
            LOGGER.warn("药品适应关键字同步，列表为空");
            return PublicService.returnValue(BaseExceptionCodes.PARAM_ERROR);
        }
        Integer effectiveSku = drDiagnosisService.sync(vo);
        LOGGER.info("药品适应关键字同步end.cost:{}, size:{}, 有效保存:{}", System.currentTimeMillis()-start, vo.size(), effectiveSku);
        return PublicService.returnValue(BaseExceptionCodes.SUCCESS);
    }

    //TODO: 暂时没有用到
    @RequestMapping("sku/indication")
    public ResponseVO<Set<String>> getIndication(Long skuId){
        Set<String> medicIndicationKeywordSet =  RedisUtil.hashOps().hgetObject(PropertyValueConstants.REDIS_MEDIC_DIAGNOSIS_KEY, skuId + "");
        return PublicService.returnResponseVO(medicIndicationKeywordSet);
    }
}
