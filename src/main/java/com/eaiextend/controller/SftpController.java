package com.eaiextend.controller;

import com.eaiextend.bean.HttpRequestResult;
import com.eaiextend.utils.FileUtil;
import com.eaiextend.utils.SftpUtil;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.FileInputStream;
import java.util.HashMap;
import java.util.Map;

/**
 * SFTP 文件传输控制器
 * 
 * 提供文件上传、下载、删除等接口
 */
@RestController
@RequestMapping("/sftp")
public class SftpController {

    @PostMapping("/upload")
    public HttpRequestResult uploadFile(
            @RequestParam("file") MultipartFile file,
            @RequestParam("host") String host,
            @RequestParam("port") int port,
            @RequestParam("username") String username,
            @RequestParam("password") String password,
            @RequestParam("remoteDir") String remoteDir) {

        if (file.isEmpty()) {
            return HttpRequestResult.error(400, "File is empty");
        }

        SftpUtil sftpUtil = new SftpUtil();
        try {
            sftpUtil.connect(host, port, username, password);
            
            File tempFile = File.createTempFile("upload_", file.getOriginalFilename());
            file.transferTo(tempFile);
            
            sftpUtil.upload(tempFile.getAbsolutePath(), remoteDir);
            
            tempFile.delete();
            sftpUtil.disconnect();
            
            return HttpRequestResult.success().put("filename", file.getOriginalFilename());
        } catch (Exception e) {
            return HttpRequestResult.error(500, e.getMessage());
        } finally {
            sftpUtil.disconnect();
        }
    }

    @GetMapping("/download")
    public HttpRequestResult downloadFile(
            @RequestParam("host") String host,
            @RequestParam("port") int port,
            @RequestParam("username") String username,
            @RequestParam("password") String password,
            @RequestParam("remoteFile") String remoteFile,
            @RequestParam("localDir") String localDir) {

        SftpUtil sftpUtil = new SftpUtil();
        try {
            sftpUtil.connect(host, port, username, password);
            sftpUtil.download(remoteFile, localDir);
            sftpUtil.disconnect();
            
            return HttpRequestResult.success().put("remoteFile", remoteFile);
        } catch (Exception e) {
            return HttpRequestResult.error(500, e.getMessage());
        } finally {
            sftpUtil.disconnect();
        }
    }

    @DeleteMapping("/delete")
    public HttpRequestResult deleteFile(
            @RequestParam("host") String host,
            @RequestParam("port") int port,
            @RequestParam("username") String username,
            @RequestParam("password") String password,
            @RequestParam("remoteFile") String remoteFile) {

        SftpUtil sftpUtil = new SftpUtil();
        try {
            sftpUtil.connect(host, port, username, password);
            sftpUtil.delete(remoteFile);
            sftpUtil.disconnect();
            
            return HttpRequestResult.success();
        } catch (Exception e) {
            return HttpRequestResult.error(500, e.getMessage());
        } finally {
            sftpUtil.disconnect();
        }
    }
}