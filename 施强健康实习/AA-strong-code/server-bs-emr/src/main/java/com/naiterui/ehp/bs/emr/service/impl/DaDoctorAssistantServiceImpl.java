package com.naiterui.ehp.bs.emr.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.enums.YesNoEnum;
import com.drstrong.health.user.vo.doctorassistant.DaDoctorAssistantVO;

import com.naiterui.ehp.bs.emr.entity.mysql.DaDoctorAssistant;
import com.naiterui.ehp.bs.emr.mapper.DaDoctorAssistantMapper;
import com.naiterui.ehp.bs.emr.service.IDaDoctorAssistantService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DaDoctorAssistantServiceImpl extends ServiceImpl<DaDoctorAssistantMapper, DaDoctorAssistant> implements IDaDoctorAssistantService {


}
