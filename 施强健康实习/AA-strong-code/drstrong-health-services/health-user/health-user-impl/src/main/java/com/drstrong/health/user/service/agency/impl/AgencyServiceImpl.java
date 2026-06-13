package com.drstrong.health.user.service.agency.impl;

import com.drstrong.health.user.dao.AgencyDao;
import com.drstrong.health.user.entity.AgencyEntity;
import com.drstrong.health.user.service.agency.IAgencyService;
import com.drstrong.health.user.vo.AgencyVO;
import com.google.common.collect.Lists;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * @ClassName: AgencyServiceImpl
 * @Author:fant
 * @Description: 机构服务接口实现类
 * @Date:Create in 15:23 2022/9/20
 * @version: v1.0临税
 */
@Service
public class AgencyServiceImpl implements IAgencyService {
    @Resource
    private AgencyDao agencyDao;

    @Override
    public List<AgencyVO> selectAllAgency() {
        List<AgencyEntity> agencyEntities = agencyDao.selectAllAgency();
        List<AgencyVO> resultList = Lists.newArrayListWithExpectedSize(agencyEntities.size());
        agencyEntities.forEach(agencyEntity -> {
            AgencyVO agencyVO = new AgencyVO();
            agencyVO.setId(agencyEntity.getId());
            agencyVO.setLevel(agencyEntity.getLevel());
            agencyVO.setName(agencyEntity.getName());
            agencyVO.setPhysicalHospital(agencyEntity.getPhysicalHospital());
            resultList.add(agencyVO);
        });
        return resultList;
    }
}
