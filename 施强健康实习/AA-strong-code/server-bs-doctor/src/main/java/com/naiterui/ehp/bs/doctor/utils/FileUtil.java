package com.naiterui.ehp.bs.doctor.utils;

import cn.strong.common.enums.ErrorCode;
import cn.strong.common.exception.BusinessRequestException;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.web.multipart.MultipartFile;

import java.util.Objects;

/**
 * Created by IntelliJ IDEA
 * User: Administrator
 * Date: 2024/7/23
 * Time: 11:03
 * @author Administrator
 */
@Slf4j
public class FileUtil {

    /**
     * 上传的最大的限制
     */
    private static final Integer UPLOAD_MAX_ROW = 100000;

    /**
     * 检查上传的文件格式
     * @param file 上传的文件
     */
    public static void checkImportFile(MultipartFile file) {
        String filename = file.getOriginalFilename();
        if (Objects.nonNull(filename) && !filename.endsWith("xls") && !filename.endsWith("xlsx") && !filename.endsWith("csv")) {
            throw new BusinessRequestException(ErrorCode.of("文件不是excel文件"));
        }
        try {
            XSSFWorkbook wb = new XSSFWorkbook(file.getInputStream());
            XSSFSheet sheet = wb.getSheetAt(0);
            if (null != sheet) {
                int rowCount = sheet.getLastRowNum();
                if (rowCount > UPLOAD_MAX_ROW) {
                    throw new BusinessRequestException(ErrorCode.of("导入数据最大" + UPLOAD_MAX_ROW + "条"));
                }
            }
        } catch (Exception e) {
            log.error("读取excel错误，fileName:{}", file.getOriginalFilename(), e);
        }
    }
}
