package com.eaiextend.utils;

import com.jcraft.jsch.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.util.Properties;

/**
 * SFTP 工具类
 * 
 * 提供 SFTP 文件上传、下载、删除等功能
 */
public class SftpUtil {

    private static final Logger LOGGER = LoggerFactory.getLogger(SftpUtil.class);

    private Session session;
    private ChannelSftp channel;

    public void connect(String host, int port, String username, String password) throws JSchException {
        JSch jsch = new JSch();
        session = jsch.getSession(username, host, port);
        session.setPassword(password);

        Properties config = new Properties();
        config.put("StrictHostKeyChecking", "no");
        session.setConfig(config);

        session.connect();
        channel = (ChannelSftp) session.openChannel("sftp");
        channel.connect();

        LOGGER.info("SFTP connected to {}:{}", host, port);
    }

    public void connect(String host, int port, String username, String privateKey, String passphrase) throws JSchException {
        JSch jsch = new JSch();
        jsch.addIdentity(privateKey, passphrase);

        session = jsch.getSession(username, host, port);
        Properties config = new Properties();
        config.put("StrictHostKeyChecking", "no");
        session.setConfig(config);

        session.connect();
        channel = (ChannelSftp) session.openChannel("sftp");
        channel.connect();

        LOGGER.info("SFTP connected to {}:{} using private key", host, port);
    }

    public void upload(String localFile, String remoteDir) throws SftpException, FileNotFoundException {
        File file = new File(localFile);
        if (!file.exists()) {
            throw new FileNotFoundException("Local file not found: " + localFile);
        }

        try {
            channel.cd(remoteDir);
        } catch (SftpException e) {
            channel.mkdir(remoteDir);
            channel.cd(remoteDir);
        }

        channel.put(new FileInputStream(file), file.getName());
        LOGGER.info("Uploaded file: {} to {}", localFile, remoteDir);
    }

    public void upload(InputStream inputStream, String remotePath) throws SftpException {
        channel.put(inputStream, remotePath);
        LOGGER.info("Uploaded stream to {}", remotePath);
    }

    public void download(String remoteFile, String localDir) throws SftpException, IOException {
        File localFile = new File(localDir, new File(remoteFile).getName());
        FileOutputStream fos = new FileOutputStream(localFile);
        channel.get(remoteFile, fos);
        fos.close();
        LOGGER.info("Downloaded file: {} to {}", remoteFile, localDir);
    }

    public InputStream downloadToStream(String remoteFile) throws SftpException {
        return channel.get(remoteFile);
    }

    public void delete(String remoteFile) throws SftpException {
        channel.rm(remoteFile);
        LOGGER.info("Deleted remote file: {}", remoteFile);
    }

    public void deleteDirectory(String remoteDir) throws SftpException {
        channel.rmdir(remoteDir);
        LOGGER.info("Deleted remote directory: {}", remoteDir);
    }

    public boolean exists(String remotePath) {
        try {
            channel.lstat(remotePath);
            return true;
        } catch (SftpException e) {
            return false;
        }
    }

    public void disconnect() {
        if (channel != null && channel.isConnected()) {
            channel.disconnect();
        }
        if (session != null && session.isConnected()) {
            session.disconnect();
        }
        LOGGER.info("SFTP disconnected");
    }
}