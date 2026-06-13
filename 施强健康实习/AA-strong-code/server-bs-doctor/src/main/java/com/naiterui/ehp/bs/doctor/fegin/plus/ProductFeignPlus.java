package com.naiterui.ehp.bs.doctor.fegin.plus;

import cn.hutool.core.util.StrUtil;
import com.drstrong.health.product.model.dto.DictDTO;
import com.drstrong.health.product.model.response.result.ResultVO;
import com.drstrong.health.product.remote.api.product.ProductBussinessRemoteApi;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;


@Component
@Slf4j
public class ProductFeignPlus {

    @Resource
    private ProductBussinessRemoteApi productBussinessRemoteApi;

    /**
     * 根据字典类型获取字典数据
     *
     * @param dictType
     * @return
     */
    public List<DictDTO> getDictByType(String dictType) {
        try {
            if (StrUtil.isBlank(dictType)) {
                return Lists.newArrayList();
            }
            ResultVO<List<DictDTO>> resultVO = productBussinessRemoteApi.getDictByType(dictType);
            if (Objects.isNull(resultVO) || Objects.isNull(resultVO.getData())) {
                return Lists.newArrayList();
            }
            return resultVO.getData();
        } catch (Exception e) {
            log.error("invoke productRemoteFacade.getDictByType an error occurred,param:{}", dictType, e);
            return Lists.newArrayList();
        }
    }
}
