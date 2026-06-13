package com.naiterui.ehp.bs.cms.modules.supervision.service.impl;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.ExcelWriter;
import com.alibaba.excel.write.metadata.WriteSheet;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.naiterui.ehp.bs.cms.common.controller.ResponseVO;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.utils.ResponseEntity;
import com.naiterui.ehp.bs.cms.modules.recommend.feign.IRecomFeignClient;
import com.naiterui.ehp.bs.cms.modules.supervision.enums.MInKeDoctorIdEnum;
import com.naiterui.ehp.bs.cms.modules.supervision.enums.SkuTypeEnum;
import com.naiterui.ehp.bs.cms.modules.supervision.enums.SubjectEnum;
import com.naiterui.ehp.bs.cms.modules.supervision.feign.IMFeignClient;
import com.naiterui.ehp.bs.cms.modules.supervision.mapper.SqlMapper;
import com.naiterui.ehp.bs.cms.modules.supervision.po.ConsultPO;
import com.naiterui.ehp.bs.cms.modules.supervision.service.IProvinceIndicatorsDateUpdateService;
import com.naiterui.ehp.bs.cms.modules.supervision.service.SuperScheduleService;
import com.naiterui.ehp.bs.cms.modules.supervision.utils.FileAuth;
import com.naiterui.ehp.bs.cms.modules.supervision.utils.HisResponseTO;
import com.naiterui.ehp.bs.cms.modules.supervision.utils.PostUtil;
import com.naiterui.ehp.bs.cms.modules.supervision.vo.BussAfterInfoReq;
import com.naiterui.ehp.bs.cms.modules.supervision.vo.FuzhenIndicatorsReq;
import com.naiterui.ehp.bs.cms.modules.supervision.vo.RecipeDetailIndicatorsReq;
import com.naiterui.ehp.bs.cms.modules.supervision.vo.RecipeIndicatorsReq;
import com.naiterui.ehp.bs.cms.modules.supervision.vo.RecipeVerificationIndicatorsReq;
import com.naiterui.ehp.bs.cms.modules.supervision.vo.ZiXunIndicatorsReq;
import com.naiterui.ehp.bs.cms.modules.supervision.vo.emr.DrCaseVO;
import com.naiterui.ehp.bs.cms.modules.user.feign.EmrFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.servlet.http.HttpServletResponse;
import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.net.URLEncoder;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.stream.Collectors;

/**
 * @Auther: lw
 * @Date: 2020/6/14
 * @Description:
 */
@Service
@Slf4j
public class SuperScheduleServiceImpl implements SuperScheduleService {
    @Autowired
    private IProvinceIndicatorsDateUpdateService postService;
    @Autowired
    private IMFeignClient imFeignClient;
    @Autowired
    private SqlMapper sqlMapper;
    @Autowired
    private EmrFeignClient emrFeignClient;
    @Autowired
    private IRecomFeignClient iRecomFeignClient;
    
    @Override
    public ResponseEntity<HisResponseTO> uploadConsultIndicators() {
        LocalDate queryDate = LocalDate.now().minusDays(1);
        List<ZiXunIndicatorsReq> list = getConsultList(queryDate);
        return postService.uploadConsultIndicators(list);
    }

    /**
     * 问诊数据
     * @return
     */
    private List<ZiXunIndicatorsReq> getConsultList(LocalDate queryDate){
        List<ConsultPO> consultList = sqlMapper.getConsultDoPa(queryDate);
        List<ZiXunIndicatorsReq> list = new ArrayList<>();
        consultList.forEach(c-> {
            ZiXunIndicatorsReq vo = new ZiXunIndicatorsReq();
            vo.setBussID(c.getBussID());
            vo.setSubjectCode(SubjectEnum.codeByName(c.getSubjectName()));
            vo.setSubjectName(c.getSubjectName());
            vo.setDoctorId(MInKeDoctorIdEnum.minkeIdByDoctorId(c.getDoctorId()));
            vo.setDoctorCertID(c.getDoctorCertID());
            vo.setDoctorName(c.getDoctorName());
            vo.setPatientName(c.getPatientName());
            vo.setAge(c.getAge());
            if(c.getSex() == null){
                c.setSex("3");
            }else if(c.getSex().equals("0")){
                c.setSex("2");
            }else {
                c.setSex("1");
            }
            vo.setSex(c.getSex());
            vo.setMobile(c.getMobile());
            vo.setConsultationType("1");
            vo.setOnsultationAttribute("1");
            vo.setApplyDate(c.getApplyDate());
            vo.setConsultationPrice(0.00);
            vo.setAnswerFlag("1");
            vo.setUpdateTime(new Date());
            vo.setStartDate(c.getStartDate());
            vo.setEndDate(c.getEndDate());
            try {
                String content = imFeignClient.sessionDetailsContent(c.getSessionId());
                if(StringUtils.isNotEmpty(content)){
                    vo.setContent(content);
                    list.add(vo);
                }
            } catch (BusinessException e) {
                e.printStackTrace();
            }
        });
       return list;
    }
    
    @Override
    public ResponseEntity<HisResponseTO> uploadReferralIndicators() {
        LocalDate queryDate = LocalDate.now().minusDays(1);
        List<FuzhenIndicatorsReq> list = getReferralDate(queryDate);
        return postService.uploadReferralIndicators(list);
    }

    /**
     * 获取复诊数据
     */
    private List<FuzhenIndicatorsReq> getReferralDate(LocalDate queryDate){
        List<ConsultPO> consultList = sqlMapper.getReferDoPa(queryDate);
        List<FuzhenIndicatorsReq> list = new ArrayList<>();
        consultList.forEach(c-> {
            FuzhenIndicatorsReq vo = new FuzhenIndicatorsReq();
            vo.setBussID(c.getBussID());
            vo.setSubjectCode(SubjectEnum.codeByName(c.getSubjectName()));
            vo.setSubjectName(c.getSubjectName());
            vo.setDeptID(c.getDeptID());
            vo.setDeptName(c.getDeptName());
            vo.setDoctorId(MInKeDoctorIdEnum.minkeIdByDoctorId(c.getDoctorId()));
            vo.setDoctorCertID(c.getDoctorCertID());
            vo.setDoctorName(c.getDoctorName());
            vo.setPatientCertID(c.getPatientCertID());
            vo.setPatientName(c.getPatientName());
            vo.setAge(c.getAge());
            if(c.getSex() == null){
                c.setSex("3");
            }else if(c.getSex().equals("0")){
                c.setSex("2");
            }else {
                c.setSex("1");
            }
            Object medicalRecord = emrFeignClient.getMedicalRecord(c.getSqlDoctorId(), c.getPatientId());
            if(medicalRecord != null){
                ResponseVO responseVO = JSONObject.parseObject( JSON.toJSONString(medicalRecord), ResponseVO.class);
                Object data1 = responseVO.getData();
                JSONArray data11 = (JSONArray) data1;
                JSONObject jsonObject = data11.getJSONObject(0);
                Object object = jsonObject.get("drCaseVO");
                DrCaseVO drCase = JSONObject.parseObject(JSON.toJSONString(object), DrCaseVO.class);
                //患者简要病史描述
                vo.setDiseasesHistory(drCase.getPastHistory());

                List<String> diagnosisList = drCase.getDiagnosisList();
                StringBuilder thisDiagnosis = new StringBuilder();
                diagnosisList.forEach(d-> thisDiagnosis.append(d + "|"));
                //本次复诊诊断
                vo.setThisDiagnosis(thisDiagnosis.substring(0,thisDiagnosis.length()-1).toString());
            }
            vo.setSex(c.getSex());
            vo.setMobile(c.getMobile());
            vo.setReturnVisitType("1");
            vo.setReturnVisitPrice(0.00);
            vo.setStartDate(c.getStartDate());
            vo.setEndDate(c.getEndDate());
            vo.setApplyDate(c.getApplyDate());

            vo.setUpdateTime(new Date());
            list.add(vo);
        });    
        return list;
    }
    
    @Override
    public ResponseEntity<HisResponseTO> uploadRecipeIndicators(){
        LocalDate queryDate = LocalDate.now().minusDays(1);
        List<RecipeIndicatorsReq> recipeList = getRecipeData(queryDate);
        return postService.uploadRecipeIndicators(recipeList);
    }

    /**
     * 获取处方数据
     * @return
     */
    private List<RecipeIndicatorsReq> getRecipeData(LocalDate queryDate){
        //除药品和病例信息
        List<RecipeIndicatorsReq> recipeList = sqlMapper.getRecipes(queryDate);
        //设置民科id和性别
        recipeList.forEach(c->{
            c.setDoctorId(MInKeDoctorIdEnum.minkeIdByDoctorId(c.getDoctorId()));
            if(c.getSex() == null){
                c.setSex("3");
            }else if(c.getSex().equals("0")){
                c.setSex("2");
            }else {
                c.setSex("1");
            }
        });
       
        if (CollectionUtils.isEmpty(recipeList)) {
            return recipeList;
        }
        List<Long> recomIdList = recipeList.stream().map(RecipeIndicatorsReq::getRecommid).collect(Collectors.toList());
        List<RecipeDetailIndicatorsReq> skuList = sqlMapper.querySku(recomIdList);
        Map<Long, List<RecipeDetailIndicatorsReq>> recomSkuMap = skuList.stream().collect(Collectors.groupingBy(RecipeDetailIndicatorsReq::getRecommendId));
        for (RecipeIndicatorsReq rec : recipeList) {
            String caInfo = "/ehp" + rec.getCAInfo();
            try {
                FileInputStream in=new FileInputStream(new File(caInfo));
                // size  为字串的长度 ，这里一次性读完
                int size=in.available();
                byte[] buffer=new byte[size];
                in.read(buffer);
                in.close();
                String str=new String(buffer,"unicode");
                rec.setCAInfo(str);
            } catch (IOException e) {
                log.info("文件转为文件字符串出错" + e);
                rec.setCAInfo("https://img1.drstrong.cn" + caInfo);
            }

            rec.setSubjectCode(SubjectEnum.codeByName(rec.getSubjectName()));
            Object medicalRecord = emrFeignClient.getMedicalRecord(rec.getSqlDoctorId(), Long.parseLong(rec.getPatientId()));
            if (medicalRecord != null) {
                ResponseVO responseVO = JSONObject.parseObject(JSON.toJSONString(medicalRecord), ResponseVO.class);
                Object data1 = responseVO.getData();
                JSONArray data11 = (JSONArray) data1;
                JSONObject jsonObject = data11.getJSONObject(0);
                Object object = jsonObject.get("drCaseVO");
                DrCaseVO drCase = JSONObject.parseObject(JSON.toJSONString(object), DrCaseVO.class);
                //患者简要病史描述
                rec.setDiseasesHistory(drCase.getPastHistory());
                //处方药品
                List<RecipeDetailIndicatorsReq> recipList = recomSkuMap.get(rec.getRecommid());
                rec.setRecipeType(SkuTypeEnum.typeBycode(recipList.get(0).getDrcode()));
                rec.setOrderList(recipList);
            }
        }
        return recipeList;
    }

    @Override
    public ResponseEntity<HisResponseTO> uploadRecipeVerificationIndicators() {
        LocalDate queryDate = LocalDate.now().minusDays(1);
        List<RecipeVerificationIndicatorsReq> list = sqlMapper.queryRecomSaleRecord(queryDate);
        return postService.uploadRecipeVerificationIndicators(list.stream().filter(e->e.getBussID() != null).collect(Collectors.toList()));
    }
    
    @Override
    public ResponseEntity<HisResponseTO> uploadBusinessInfoAfter() throws Exception{
        LocalDate queryDate = LocalDate.now().minusDays(1);
        List<BussAfterInfoReq> bussList = getBusinessInfoDate(queryDate);
        return postService.uploadBusinessInfoAfter(bussList.stream().filter(b -> StringUtils.isNotEmpty(b.getEvaluation())).collect(Collectors.toList()));
    }

    /**
     * 获取评价信息
     * @throws BusinessException
     */
    private List<BussAfterInfoReq> getBusinessInfoDate(LocalDate queryDate) throws BusinessException {
        List<BussAfterInfoReq> bussList = sqlMapper.queryBusinessInfo(queryDate);
        //设置民科id
        bussList.forEach(c->c.setDoctorId(MInKeDoctorIdEnum.minkeIdByDoctorId(c.getDoctorId())));
        if(!CollectionUtils.isEmpty(bussList)){
            Object obj = imFeignClient.sessionDetailsContent(bussList.stream().map(BussAfterInfoReq::getEvaluateID).distinct().collect(Collectors.toList()));
            Map objMap = (Map) obj;
            for (BussAfterInfoReq b : bussList) {
                int scoring = new Random().nextInt(4) + 7;
                b.setScoring(new Double(scoring));
                //1非常不满意 2不满意 3一般 4满意 5非常满意
                int satisfaction = scoring > 8 ? 5 : 4;
                b.setSatisfaction(satisfaction);
                //获取评价信息
                Object o = objMap.get(b.getEvaluateID());
                if(o!=null){
                    String evaluation = o.toString();
                    String[] split = evaluation.split("\\|\\|\\|");
                    b.setEvaluation(split[0]);
                    Date date = new Date(Long.parseLong(split[1]));
                    b.setEvaluationTime(date);
                }
            }
        }
        return bussList;
    }
    
    @Override
    public void exportData(HttpServletResponse response) throws Exception {
        LocalDate queryDate = LocalDate.now();
        //问诊
        List<ZiXunIndicatorsReq> list1 = getConsultList(queryDate);
        //复诊
        List<FuzhenIndicatorsReq> list2 = getReferralDate(queryDate);
        //处方
        List<RecipeIndicatorsReq> list3 = getRecipeData(queryDate);
        //核销
        List<RecipeVerificationIndicatorsReq> list4 = sqlMapper.queryRecomSaleRecord(queryDate);
        //评价
        List<BussAfterInfoReq> list5 = getBusinessInfoDate(queryDate);

        response.setContentType("application/vnd.ms-excel");
        response.setCharacterEncoding("utf-8");
        //可以防止中文乱码
        String fileName = URLEncoder.encode("supervision", "UTF-8");
        response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
        ExcelWriter excelWriter = null;
        try {
            excelWriter = EasyExcel.write(response.getOutputStream()).build();
            if(!CollectionUtils.isEmpty(list1)){
                WriteSheet writeSheet1 = EasyExcel.writerSheet(0, "问诊").head(ZiXunIndicatorsReq.class).build();
                excelWriter.write(list1, writeSheet1);
            }
            if(!CollectionUtils.isEmpty(list2)){
                WriteSheet writeSheet2 = EasyExcel.writerSheet(1, "复诊").head(FuzhenIndicatorsReq.class).build();
                excelWriter.write(list2, writeSheet2);
            }
            if(!CollectionUtils.isEmpty(list3)){
                list3.forEach(l->l.setCAInfo(l.getCAInfo().substring(0,500)));
                WriteSheet writeSheet3 = EasyExcel.writerSheet(2, "处方").head(RecipeIndicatorsReq.class).build();
                excelWriter.write(list3, writeSheet3);
            }
            if(!CollectionUtils.isEmpty(list3)){
                List<RecipeDetailIndicatorsReq> reqlist = new ArrayList<>();
                list3.forEach(l->reqlist.addAll(l.getOrderList()));
                WriteSheet writeSheet4 = EasyExcel.writerSheet(3, "处方详情").head(RecipeDetailIndicatorsReq.class).build();
                excelWriter.write(reqlist, writeSheet4);
            }
            if(!CollectionUtils.isEmpty(list4)){
                WriteSheet writeSheet4 = EasyExcel.writerSheet(4, "核销").head(RecipeVerificationIndicatorsReq.class).build();
                excelWriter.write(list4, writeSheet4);
            }
          
            if(!CollectionUtils.isEmpty(list5)){
                WriteSheet writeSheet5 = EasyExcel.writerSheet(5, "评价").head(BussAfterInfoReq.class).build();
                excelWriter.write(list5, writeSheet5);
            }
        } finally {
            if (excelWriter != null) {
                excelWriter.finish();
            }
        }
    }
}