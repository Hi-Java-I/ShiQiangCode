package com.drstrong.health.datasync.service.ehp.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.datasync.dao.mybatis.ehp.DrLicenceMapper;
import com.drstrong.health.datasync.model.ehp.entity.DrLicence;
import com.drstrong.health.datasync.service.ehp.DrLicenceService;
import org.springframework.stereotype.Service;

@Service
public class DrLicenceServiceImpl extends ServiceImpl<DrLicenceMapper, DrLicence> implements DrLicenceService {

}
