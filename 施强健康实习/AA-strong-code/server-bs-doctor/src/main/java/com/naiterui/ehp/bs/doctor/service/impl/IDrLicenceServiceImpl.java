package com.naiterui.ehp.bs.doctor.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.naiterui.ehp.bp.domain.Licence;
import com.naiterui.ehp.bs.doctor.mapper.DrLicenceMapper;
import com.naiterui.ehp.bs.doctor.service.IDrLicenceService;
import org.springframework.stereotype.Service;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2022/12/16
 */
@Service
public class IDrLicenceServiceImpl extends ServiceImpl<DrLicenceMapper, Licence> implements IDrLicenceService {


    @Override
    public void saveOrUpdateLicence(Licence licence) {
        this.saveOrUpdate(licence);
    }
}
