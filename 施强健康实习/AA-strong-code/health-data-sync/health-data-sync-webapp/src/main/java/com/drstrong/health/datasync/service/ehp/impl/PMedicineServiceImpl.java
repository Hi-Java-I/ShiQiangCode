package com.drstrong.health.datasync.service.ehp.impl;

import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.datasync.dao.mybatis.ehp.PMedicineMapper;
import com.drstrong.health.datasync.model.ehp.entity.PMedicine;
import com.drstrong.health.datasync.service.ehp.PMedicineService;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 药品表 服务实现类
 * </p>
 *
 * @author mybatis plus generator
 * @since 2022-11-10
 */
@Service
public class PMedicineServiceImpl extends ServiceImpl<PMedicineMapper, PMedicine> implements PMedicineService {

    /**
     * 根据productId查询西药信息
     *
     * @param productId
     * @author liuqiuyi
     * @date 2024/1/29 14:54
     */
    @Override
    public PMedicine queryByProductId(Long productId) {
        if (ObjectUtil.isNull(productId)) {
            return null;
        }
        return lambdaQuery().eq(PMedicine::getProductId, productId).one();
    }
}
