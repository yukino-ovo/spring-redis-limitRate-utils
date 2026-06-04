package common_tools_utils;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.read.listener.PageReadListener;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

@Slf4j
@Component
public class ExcelUtil {
    //封装一个excel工具类，顺表了解这方面的知识，省的以后用。
    //sheet都为1,也可以作为参数传一个string，作为sheet。不过一般用不到


    //TODO：封装1.从本地传excel到浏览器中去。也就是用户下载一个excel。
    /*
     * 1. 浏览器导出 Excel（最常用）
     * 场景：后台管理系统点击【导出】按钮，浏览器直接下载文件
     *
     * @param response  Http响应对象，用于往浏览器写文件
     * @param fileName  下载时的文件名（不需要带 .xlsx）
     * @param clazz     导出的实体类（字段上加 @ExcelProperty）
     * @param dataList  要导出的数据列表
     */
    public static <T> void exportWeb(HttpServletResponse response, String fileName, Class<T>clazz, List<T>dataList) throws IOException {
        //设置响应类型为excel，数据是本地获取的list，也就是那边点击导出，我就将数据准备好，然后调用这个方法。
        //这都是固定写法，无需更改。
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("utf-8");
        // 编码文件名，防止中文乱码
        String encodedFileName = null;
        try {
            encodedFileName = URLEncoder.encode(fileName, StandardCharsets.UTF_8.name()).replaceAll("\\+", "%20");
        } catch (UnsupportedEncodingException e) {
            log.error("错误了");
        }
        response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + encodedFileName + ".xlsx");
        //链式调用的解释，先获取输出流，我们要把数据输出到浏览器，实体类，实体类数据，导出到第一页sheet1。这都是在设置，等待doWrite的时候才真正开始写。
        EasyExcel.write(response.getOutputStream(),clazz).sheet("sheet1").doWrite(dataList);
    }
    /*
     * 2. 导出 Excel 到服务器本地文件
     * 场景：后台定时任务生成报表、保存到服务器磁盘
     *
     * @param filePath  保存路径，如: /data/excel/user.xlsx
     * @param clazz     实体类
     * @param dataList  数据
     */
    //生成数据，然后存入目标文件excel里，相当于往excel里储存数据
    public static <T> void exportFile(String filePath,Class<T>clazz,List<T>dataList){
        EasyExcel.write(filePath,clazz).sheet("sheet1").doWrite(dataList);
    }
    /*
     * 3. 从本地文件导入 Excel（读服务器上的文件）
     *
     * @param filePath  Excel 文件路径
     * @param clazz     要映射的实体类
     * @return          解析后的对象列表
     */
    //从excel里获取数据到本地
    public static <T> List<T> importFile(String filePath,Class<T>clazz){
        return EasyExcel.read(filePath,clazz,new PageReadListener<T>(dataList->{})).sheet("sheet1").doReadSync();
    }
    /*
     * 4. 从输入流导入 Excel（浏览器上传文件专用）
     * 场景：前端上传 Excel 文件，后端接收 MultipartFile，获取 InputStream 导入
     *
     * @param is      文件输入流
     * @param clazz   实体类
     * @return        解析后的列表
     */
    public static <T> List<T> importStream(InputStream is,Class<T>clazz){
        //pageR的这个类的作用就是读取一行数据之后的处理监听。
        return EasyExcel.read(is,clazz,new PageReadListener<T>(dataList->{})).sheet("sheet1").doReadSync();
    }
}
