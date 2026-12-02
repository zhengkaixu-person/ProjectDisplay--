package com.zkxproject.project_display.controller;

import com.zkxproject.project_display.common.Result;
import com.zkxproject.project_display.exception.BusinessException;
import com.zkxproject.project_display.security.CurrentUser;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/file")
public class FileController {
    private final Path uploadDir;

    public FileController(@Value("${app.upload-dir}") String uploadDir) {
        this.uploadDir = Path.of(uploadDir).toAbsolutePath().normalize();
    }

    @PostMapping("/uploadImage")
    public Result<Map<String,String>> uploadImage(
            @AuthenticationPrincipal CurrentUser currentUser,
            @RequestParam("file") MultipartFile file
            ){
        if(currentUser == null) {
            throw new BusinessException(
                    HttpStatus.UNAUTHORIZED,"请先登录"
            );
        }
        if(!"ADMIN".equals(currentUser.role())){
            throw new BusinessException(
                    HttpStatus.FORBIDDEN,"仅限管理员添加"
            );
        }

        if(file.isEmpty()) {
            throw new BusinessException(
                    HttpStatus.BAD_REQUEST,"上传文件不能为空"
            );
        }

        if(file.getSize()>5*1024*1024) {
            throw new BusinessException(
                    HttpStatus.BAD_REQUEST,"上传文件不能超过5MB"
            );
        }

        try{
            /*
            * 下方函数体前定义 extension 用于存储扩展名
            * */
            String extension;
            /*
            * 前端给后端传文件，传输的是MultipartFile格式(多组件（类型）文件）
            * MultipartFile是Spring用来接收多种请求方式来上传文件的代表形式
            * MultipartFile.getInputStream() 是将这个格式转成InputStream输入流，方便后续处理。要注意这个方法会爆出IOException
            *
            *
            * 当文件转成输入流的时候，我们需要处理图像，那么就需要引入ImageInputStream 通过 ImageIO.createImageInputSteam()把我们的输入流转成图像流
            *
            * */
            try(
                    InputStream input = file.getInputStream();
                    ImageInputStream image = ImageIO.createImageInputStream(input);
            ){
                if(image==null){
                    throw new BusinessException(HttpStatus.BAD_REQUEST,"无法识别图片");
                }
                /*
                * Iterator - 是迭代器的意思，用来逐个去除一组元素。本质上就是一个会向前移动的游标
                * 一般常用两个方法hasNext() 判断是否有下一个元素
                * next() 取出下一个元素
                * ImageIO.getImageReaders(image)
                * 这是ImageIO包里一个判断是否可以解析的函数
                * 通过传入image（图像输入流）经过算法匹配，得出对应的可以读取这个图像的图片读取器
                * 如果我们的迭代器readers.hasNext()为空，表示这个图像目前无法读取
                * */
                Iterator<ImageReader> readers = ImageIO.getImageReaders(image);
                if(!readers.hasNext()) {
                    throw new BusinessException(
                            HttpStatus.BAD_REQUEST,"文件不是支持的图片"
                    );
                }
                /*
                * 通过迭代器Iterator 获取 图片提取器
                * */
                ImageReader reader = readers.next();
                try{
                    /*
                    * 通过reader读取器获取扩展名
                    * */
                    extension = reader.getFormatName().toLowerCase();
                }finally {
                    /*
                    * 记得关闭读取器
                    * */
                    reader.dispose();
                }

            } catch (IOException e) {
                throw new BusinessException(
                        HttpStatus.INTERNAL_SERVER_ERROR,e.getMessage()
                );
            }
            /*
            * 判断扩展名是否是png/jpeg
            * */
            if(!"png".equals(extension)&& !"jpeg".equals(extension)) {
                throw new BusinessException(
                        HttpStatus.BAD_REQUEST,"仅支持PNG、JPG图片"
                );
            }
            /*
            * UUID随机生成一个文件名
            * */
            String fileName = UUID.randomUUID() + "." + extension;
            /*
            * uploadDir 是我们application.yml中配置的app.upload-dir
            * Files.createDirectories(uploadDir)判断uploadDir是否存在
            * 如果不存在，就创建一个
            * */

            Files.createDirectories(uploadDir);

            /*
            * Path中的resolve()函数起了一个拼接的作用
            * */

            Path target = uploadDir.resolve(fileName);
            try(
                    InputStream input = file.getInputStream();
                    ){
                /*
                * Files.copy(input,target)
                * 将输入流input，复制到目标文件中target，写入磁盘
                * */
                Files.copy(input, target);
            }
            return Result.success(Map.of("url","/uploads"+fileName));
        } catch (IOException e) {
            throw new BusinessException(
                    HttpStatus.INTERNAL_SERVER_ERROR,"图片保存失败"
            );
        }

    }
}
