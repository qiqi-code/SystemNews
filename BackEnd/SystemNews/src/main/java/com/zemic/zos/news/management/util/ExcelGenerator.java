package com.zemic.zos.news.management.util;

import com.actionsoft.apps.resource.plugin.profile.DCPluginProfile;
import com.actionsoft.bpms.server.UserContext;
import com.actionsoft.bpms.server.fs.DCContext;
import com.actionsoft.bpms.server.fs.file.WriteDCFile;
import com.actionsoft.exception.AWSDataAccessException;
import com.actionsoft.sdk.local.SDK;
import com.zemic.zos.news.management.constant.SystemNewsConstant;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.*;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

public class ExcelGenerator {
//    public static void main(String[] args) {
//        // 创建工作簿
//        Workbook workbook = new XSSFWorkbook();
//        // 创建工作表
//        Sheet sheet = workbook.createSheet("出行统计数据");
//
//        // 创建行（第一行）
//        Row row = sheet.createRow(0);
//
//        // 创建单元格并设置值（第一行第一列）
//        Cell cell = row.createCell(0);
//        cell.setCellValue("Hello, Excel!");
//
//        // 写入文件
//        try (FileOutputStream fileOut = new FileOutputStream("出行统计.xlsx")) {
//            workbook.write(fileOut);
//        } catch (IOException e) {
//            e.printStackTrace();
//        } finally {
//            try {
//                workbook.close();
//            } catch (IOException e) {
//                e.printStackTrace();
//            }
//        }
//    }


    public static ByteArrayOutputStream createExcelFile(List<Map<Integer, String>> rows) {
        List<String> columns = new ArrayList<>(Arrays.asList("申请单号", "申请人", "申请时间", "出发地点",
                "目的地", "乘车人", "车牌号", "车辆来源", "发车时间", "还车时间", "还车里程"));
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("ExampleSheet");
            Row header = sheet.createRow(0);
            for (int i = 0; i < columns.size(); i++) {
                Cell cellHeader = header.createCell(i);
                cellHeader.setCellValue(columns.get(i));
            }
            for (int i = 0; i < rows.size(); i++) {
                Row row = sheet.createRow(i + 1);
                for (int j = 0; j < columns.size(); j++) {
                    Cell cell = row.createCell(j);
                    cell.setCellValue(rows.get(i).get(j));
                }
            }
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            workbook.write(bos);
            return bos;

        } catch (IOException e) {
            throw new AWSDataAccessException("文件生成失败", e);
        }
    }

    public static String generateExcelFile(UserContext userContext, List<Map<Integer, String>> rows) {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("出行数据");
            for (int i = 0; i < rows.size(); i++) {
                Row row = sheet.createRow(i);
                Map<Integer, String> rowData = rows.get(i);
                for (Integer columnIndex : rowData.keySet()) {

                    Cell cell = row.createCell(columnIndex);
                    cell.setCellValue(rows.get(i).get(columnIndex));
                }
            }
            // 保存Excel文件到系统
            File file = File.createTempFile("出行记录", ".xlsx");
            FileOutputStream out = new FileOutputStream(file);
            workbook.write(out);
            out.flush();
            //将临时文件文件上传至文件系统
            DCPluginProfile dcPluginProfile = SDK.getDCAPI().getDCProfile(SystemNewsConstant.APP_ID, SystemNewsConstant.RepositoryName);
            DCContext dcContext = new DCContext(userContext, dcPluginProfile, SystemNewsConstant.APP_ID, "TempDownloadFile", userContext.getUID(), file.getName());
            WriteDCFile.getInstance().write(new DataInputStream(Files.newInputStream(file.toPath())), dcContext);
//            SDK.getLogAPI().consoleInfo("dcContext.getDownloadURL()" + dcContext.getDownloadURL());
            return dcContext.getDownloadURL();
        } catch (IOException e) {
            throw new AWSDataAccessException("文件生成失败", e);
        }
    }
}
