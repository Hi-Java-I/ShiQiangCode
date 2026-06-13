package com.naiterui.ehp.bs.recommend.gb21;

import com.alibaba.fastjson.JSONObject;
import com.ancun.netsign.model.ApiRespBody;
import com.ancun.netsign.model.UserInput;
import com.drstrong.health.common.utils.DateUtil;
import com.drstrong.health.common.utils.StringUtils;
import com.naiterui.ehp.bs.recommend.bean.ChineseDiagnosis;
import com.naiterui.ehp.bs.recommend.bean.MedicationRecomDetail;
import com.naiterui.ehp.bs.recommend.dao.IChineseDiagnosisDao;
import com.naiterui.ehp.bs.recommend.dao.impl.ChineseDiagnosisDaoImpl;
import com.naiterui.ehp.bs.recommend.mq.service.RecommendMqService;
import com.naiterui.ehp.bs.recommend.service.IChineseDiagnosisService;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.poi.openxml4j.exceptions.InvalidFormatException;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.orm.hibernate5.HibernateTemplate;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.io.*;
import java.util.*;
import java.util.stream.Collectors;

@RunWith(SpringJUnit4ClassRunner.class)
@SpringBootTest
public class ExcelTest {
    @Autowired
    private IChineseDiagnosisDao chineseDiagnosisDao;
    @Autowired
    private ChineseDiagnosisDaoImpl chineseDiagnosisDaoimpl;
    @Autowired
    private HibernateTemplate hibernateTemplate;

    @Resource
    private RecommendMqService recommendMqService;

    @Test
    public void test() throws IOException, InvalidFormatException {

//      recommendMqService.sendSignForInvalidEventMqMsg("R001523042100005",6049611L,6028572L);
    }

    @Test
    public void handleChineseDiagnois() throws IOException, InvalidFormatException {
        String filename = "E:\\GB21_chinese_diagnosis.xls";
        String title = "GB21中医诊断库";
        FileOutputStream output = null;
        File file = new File("C:\\Users\\admin\\Desktop\\诊断库更新\\数据处理\\GB21中医诊断ALL.xlsx");
        FileInputStream fileInputStream = new FileInputStream(file);
        MultipartFile multipartFile = new MockMultipartFile(file.getName(), file.getName(),
                "application/sql", fileInputStream);
        InputStream is = multipartFile.getInputStream();
        Workbook wb = WorkbookFactory.create(is);
        is.close();
        List<GB21ChineseDiagnosis> list = ExportExcelGb21.parseWorkbookGb21(wb);
        for (GB21ChineseDiagnosis diagnosis : list) {
            List<ChineseDiagnosis> chineseDiagnosisList = chineseDiagnosisDao.findByCode(diagnosis.getGb95DiagnosisCode());
            if (CollectionUtils.isEmpty(chineseDiagnosisList)) {
                diagnosis.setIfExist("否");
            }
        }
        String rowName[] = {
                "中医证候名代码医保版（GB95版）",
                "中医证候名医保版（GB95版）",
                "中医证候名代码医保2.0版（GB21版）",
                "中医证候名医保2.0版（GB21版）",
                "可选用词医保2.0版（GB21版）",
                "中医证候名代码医保2.0版（GB21版）",
                "中医证候名医保2.0版（GB21版）",
                "可选用词医保2.0版（GB21版）",
                "备注",
                "线上诊断库是否存在"
        };
        try {
            output = new FileOutputStream(filename);
            ExportExcelGb21 excel21 = new ExportExcelGb21(title, rowName, list);
            excel21.export(output);
        } catch (Exception e) {
            e.printStackTrace();
        }
        output.flush();
        output.close();
    }

    @Test
    public void handleOnlineChineseDiagnosis() throws IOException, InvalidFormatException {

        String filename = "E:\\GB95_chinese_diagnosis.xls";
        String title = "GB95中医诊断库";
        FileOutputStream output = null;
        File file = new File("C:\\Users\\admin\\Desktop\\诊断库更新\\数据处理\\GB21中医诊断ALL.xlsx");
        FileInputStream fileInputStream = new FileInputStream(file);
        MultipartFile multipartFile = new MockMultipartFile(file.getName(), file.getName(),
                "application/sql", fileInputStream);
        InputStream is = multipartFile.getInputStream();
        Workbook wb = WorkbookFactory.create(is);
        is.close();
        List<GB21ChineseDiagnosis> list = ExportExcelGb21.parseWorkbookGb21(wb);
        Map<String, List<GB21ChineseDiagnosis>> gB21ChineseDiagnosisGroup = list.stream().collect(Collectors.groupingBy(GB21ChineseDiagnosis::getGb95DiagnosisCode));
        List<ChineseDiagnosis> chineseDiagnosisList = chineseDiagnosisDao.findAll();
        Map<String, List<ChineseDiagnosis>> chineseDiagnosisGroup = chineseDiagnosisList.stream().collect(Collectors.groupingBy(ChineseDiagnosis::getCode));
        List<ChineseDiagnosisGB95> gb95List = new ArrayList<>();
        for (Map.Entry<String, List<ChineseDiagnosis>> entry : chineseDiagnosisGroup.entrySet()) {
            String code = entry.getKey();
            List<ChineseDiagnosis> diagnoses = entry.getValue();
            diagnoses.forEach(d -> {
                ChineseDiagnosisGB95 gb95 = new ChineseDiagnosisGB95();
                gb95.setIfExist("是");
                if (gB21ChineseDiagnosisGroup.get(code) == null || (gB21ChineseDiagnosisGroup.get(code) != null && diagnoses.size() != gB21ChineseDiagnosisGroup.get(code).size())) {
                    gb95.setIfExist("否");
                }
                BeanUtils.copyProperties(d, gb95);
                gb95List.add(gb95);
            });
        }
        String rowName[] = {
                "id",
                "GB95诊断编码",
                "GB95诊断编名",
                "GB21是否存在"
        };
        try {
            output = new FileOutputStream(filename);
            ExportExcelGb95 excel95 = new ExportExcelGb95(title, rowName, gb95List);
            excel95.export(output);
        } catch (Exception e) {
            e.printStackTrace();
        }
        output.flush();
        output.close();
    }

    @Test
    @Transactional(readOnly = false)
    public void setChineseDiagnosis() throws IOException, InvalidFormatException {
        File file = new File("C:\\Users\\admin\\Desktop\\诊断库更新\\GB21_chinese_diagnosis.xls");
        FileInputStream fileInputStream = new FileInputStream(file);
        MultipartFile multipartFile = new MockMultipartFile(file.getName(), file.getName(),
                "application/sql", fileInputStream);
        InputStream is = multipartFile.getInputStream();
        Workbook wb = WorkbookFactory.create(is);
        is.close();
        //GB21诊断文件
        List<GB21ChineseDiagnosis> list = ExportExcelGb21.parseWorkbookGb21(wb);
        //线上所有诊断
        List<ChineseDiagnosis> chineseDiagnosisList = chineseDiagnosisDao.findAll();
        List<String> diagnosisName = chineseDiagnosisList.stream().map(ChineseDiagnosis::getName).collect(Collectors.toList());

        Set<Long> ids = new HashSet<Long>() {{
            add(2305L);
            add(2304L);
            add(2299L);
            add(2298L);
            add(2296L);
            add(2302L);
            add(2303L);
            add(2306L);
            add(2300L);
            add(2301L);
            add(2297L);
            add(2295L);
        }};
        for (ChineseDiagnosis chineseDiagnosis : chineseDiagnosisList) {
            if (ids.contains(chineseDiagnosis.getId())) {
                chineseDiagnosis.setGb21Name(chineseDiagnosis.getName());
                chineseDiagnosis.setGb21Code(chineseDiagnosis.getCode());
                chineseDiagnosis.setChangedAt(DateUtil.getCurrentDate());
                chineseDiagnosisDao.update(chineseDiagnosis);
                System.out.println("处理了一条西医诊断数据");
                continue;
            }
            for (GB21ChineseDiagnosis gb21 : list) {
                if (chineseDiagnosis.getName().equals(gb21.getGb95DiagnosisName()) && chineseDiagnosis.getCode().equals(gb21.getGb95DiagnosisCode())) {
                    chineseDiagnosis.setGb21Code(gb21.getGb21DiagnosisCode());
                    chineseDiagnosis.setGb21Name(gb21.getGb21DiagnosisName());
                    chineseDiagnosis.setChangedAt(DateUtil.getCurrentDate());
                    if (!StringUtils.isEmpty(gb21.getGb21Alias())) {
                        chineseDiagnosis.setSynonym(gb21.getGb21Alias());
                    }
                    chineseDiagnosisDao.update(chineseDiagnosis);
                    System.out.println("处理了一条中医诊断");
                    if("1对2".equals(gb21.getRemark())){
                        ChineseDiagnosis dia = new ChineseDiagnosis();
                        dia.setCode(chineseDiagnosis.getCode());
                        dia.setName(chineseDiagnosis.getName());
                        dia.setGb21Code(gb21.getGb21DiagnosisCodeTwo());
                        dia.setGb21Name(gb21.getGb21DiagnosisNameTwo());
                        dia.setSynonym(gb21.getGb21AliasTwo());
                        dia.setPinyin("");
                        dia.setParentId(0L);
                        dia.setCreatedAt(DateUtil.getCurrentDate());
                        dia.setChangedAt(DateUtil.getCurrentDate());
                        dia.setCreatedBy("system");
                        dia.setChangedBy("system");
                        dia.setVersion(0);
                        chineseDiagnosisDao.save(dia);
                        System.out.println("新增了1对2");
                    }
                }
            }
        }

        list.forEach(d -> {
            if(!diagnosisName.contains(d.getGb95DiagnosisName())){
                ChineseDiagnosis cd = new ChineseDiagnosis();
                cd.setCode(d.getGb95DiagnosisCode());
                cd.setName(d.getGb95DiagnosisName());
                cd.setGb21Code(d.getGb21DiagnosisCode());
                cd.setGb21Name(d.getGb21DiagnosisName());
                cd.setSynonym("");
                cd.setPinyin("");
                cd.setParentId(0L);
                cd.setCreatedAt(DateUtil.getCurrentDate());
                cd.setChangedAt(DateUtil.getCurrentDate());
                cd.setCreatedBy("system");
                cd.setChangedBy("system");
                cd.setVersion(0);
                chineseDiagnosisDao.save(cd);
                System.out.println("新增GB21诊断");
            }
        });
    }
}
