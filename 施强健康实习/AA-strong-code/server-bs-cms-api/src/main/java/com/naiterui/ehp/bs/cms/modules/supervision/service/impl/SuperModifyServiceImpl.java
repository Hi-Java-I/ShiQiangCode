package com.naiterui.ehp.bs.cms.modules.supervision.service.impl;

import com.naiterui.ehp.bs.cms.common.utils.ResponseEntity;
import com.naiterui.ehp.bs.cms.modules.supervision.enums.SubjectEnum;
import com.naiterui.ehp.bs.cms.modules.supervision.service.IProvinceIndicatorsDateUpdateService;
import com.naiterui.ehp.bs.cms.modules.supervision.service.SuperModifyService;
import com.naiterui.ehp.bs.cms.modules.supervision.utils.HisResponseTO;
import com.naiterui.ehp.bs.cms.modules.supervision.vo.DeptIndicatorsReq;
import com.naiterui.ehp.bs.cms.modules.supervision.vo.DistributionEnterprisesReq;
import com.naiterui.ehp.bs.cms.modules.supervision.vo.DoctorIndicatorsReq;
import com.naiterui.ehp.bs.cms.modules.supervision.vo.DrugCategoryReq;
import com.naiterui.ehp.bs.cms.modules.supervision.vo.UnitIndicatorsReq;
import com.naiterui.ehp.bs.cms.modules.user.bo.record.RecordInfoBO;
import com.naiterui.ehp.bs.cms.modules.user.bo.record.RecordUserInfoBO;
import com.naiterui.ehp.bs.cms.modules.user.bo.record.ReocrdUserBaseInfoBO;
import com.naiterui.ehp.bs.cms.modules.user.mapper.DoctorMapper;
import com.naiterui.ehp.bs.cms.modules.user.vo.DoctorBaseInfoVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * @Auther: lw
 * @Date: 2020/6/13
 * @Description:
 */
@Service
public class SuperModifyServiceImpl implements SuperModifyService {
    @Autowired
    private IProvinceIndicatorsDateUpdateService postService;
    @Autowired
    private DoctorMapper doctorMapper;
    
    @Override
    public ResponseEntity<HisResponseTO> uploadUnitIndicators() {
        UnitIndicatorsReq vo = new UnitIndicatorsReq();
        return postService.uploadUnitIndicators(vo);
    }

    @Override
    public ResponseEntity<HisResponseTO> uploadDeptIndicators() {
        DeptIndicatorsReq vo = new DeptIndicatorsReq();
        vo.setDeptType("1");
        vo.setSubjectCode("03.02");
        vo.setSubjectName("消化内科专业");
        vo.setDeptID("03");
        vo.setDeptName("内科");
        vo.setDeputyDoctorCertID("310106199003071558");
        vo.setDeputyDoctorName("医生303");
        vo.setPrincipalDoctorCertID("310106199003079576");
        vo.setPrincipalDoctorName("医生301");
        List<DeptIndicatorsReq> list = new ArrayList<>();
        list.add(vo);
        return postService.uploadDeptIndicators(list);
    }

    @Override
    public ResponseEntity<HisResponseTO> uploadDoctorIndicators(RecordInfoBO recordInfo) {
        List<DoctorIndicatorsReq> list = new ArrayList<>();
        DoctorIndicatorsReq vo = new DoctorIndicatorsReq();
        //用户基础信息
        ReocrdUserBaseInfoBO userBaseInfo = recordInfo.getUserBaseInfo();
        //用户附加信息
        RecordUserInfoBO userInfo = recordInfo.getUserInfo();
        vo.setDoctorID(String.valueOf(userBaseInfo.getUserId()));
        vo.setDoctorName(String.valueOf(userBaseInfo.getName()));
        vo.setDoctorCertID(String.valueOf(userBaseInfo.getIdCardNum()));
        vo.setSex("3");
        //查询医生信息
        DoctorBaseInfoVO sqlBase = doctorMapper.getById(userBaseInfo.getUserId());
        vo.setSubjectCode(SubjectEnum.codeByName(userInfo.getPracScopeApproval()));
        vo.setSubjectName(userInfo.getPracScopeApproval());
        vo.setDeptID(String.valueOf(sqlBase.getDepartmentId()));
        vo.setDeptName(String.valueOf(sqlBase.getDepartmentName()));
        vo.setDoctorCertCode(userBaseInfo.getCertNum());
        vo.setDoctorWorkCode(userBaseInfo.getPracNum());
        vo.setFirstWorkUnitId(userInfo.getHospitalCode());
        vo.setFirstAreaName(userInfo.getHospitalName());
        vo.setDoctorUnitName(vo.getOrganName());
        vo.setDoctorWorkDate(userInfo.getPracIssue());
        vo.setDoctorWorkType("1");
        vo.setMobile(userBaseInfo.getPhone());
        vo.setDoctorTileID(String.valueOf(superTitle(userBaseInfo.getTitleId())));
        vo.setDoctorTile(superTitleName(Integer.valueOf(vo.getDoctorTileID())));
        list.add(vo);
        return postService.uploadDoctorIndicators(list);
    }

    /**
     * 职称转为监管的
     * @param titleId
     * @return
     */
    public int superTitle(int titleId){
        //0医师，1副主任医师，2主任医师，3主治医师，4主院医师
        if(titleId == 0){
            return 26;
        }else if(titleId == 1){
            return 2;
        }else if(titleId == 2){
            return 1;
        }else if(titleId == 3){
            return 3;
        }else{
            return 4;
        }
    }
    
    /**
     * 职称转为监管的
     * @param titleId
     * @return
     */
    public String superTitleName(int titleId){
        //0医师，1副主任医师，2主任医师，3主治医师，4主院医师
        if(titleId == 26){
            return "医师";
        }else if(titleId == 2){
            return "副主任医师";
        }else if(titleId == 1){
            return "主任医师";
        }else if(titleId == 3){
            return "主治医师";
        }else{
            return "住院医师";
        }
    }
    
    @Override
    public ResponseEntity<HisResponseTO> uploadDrugCatalogue(List<DrugCategoryReq> list) {
        return postService.uploadDrugCatalogue(list);
    }

    @Override
    public ResponseEntity<HisResponseTO> uploadDistributionEnterprises() {
        DistributionEnterprisesReq vo = new DistributionEnterprisesReq();
        vo.setPharmEnterprisesCode("749FC81F-5E63-20190516A0927");
        vo.setPharmEnterprisesName("互联网医院");
        vo.setIsOwnLogistics(1);
        vo.setValidFlag("1");
        List<DistributionEnterprisesReq> list = new ArrayList<>();
        list.add(vo);
        return  postService.uploadDistributionEnterprises(list);
    }
}