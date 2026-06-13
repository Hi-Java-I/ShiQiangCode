package com.drstrong.health.datasync.service.ehp.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.datasync.dao.mybatis.ehp.DrHospitalMapper;
import com.drstrong.health.datasync.model.ehp.entity.DrHospital;
import com.drstrong.health.datasync.service.ehp.DrHospitalService;
import org.springframework.stereotype.Service;

@Service
public class DrHospitalServiceImpl extends ServiceImpl<DrHospitalMapper, DrHospital> implements DrHospitalService {

}
