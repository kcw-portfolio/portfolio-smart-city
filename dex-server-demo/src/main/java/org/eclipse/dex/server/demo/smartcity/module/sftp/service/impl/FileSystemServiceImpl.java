package org.eclipse.dex.server.demo.smartcity.module.sftp.service.impl;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Arrays;

import org.apache.commons.lang3.StringUtils;
import org.eclipse.dex.server.demo.config.AppConfig;
import org.eclipse.dex.server.demo.smartcity.module.sftp.service.FileSystemService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.jcraft.jsch.Channel;
import com.jcraft.jsch.ChannelSftp;
import com.jcraft.jsch.JSch;
import com.jcraft.jsch.JSchException;
import com.jcraft.jsch.Session;
import com.jcraft.jsch.SftpException;

public class FileSystemServiceImpl implements FileSystemService {

    private static final Logger LOG = LoggerFactory.getLogger(FileSystemServiceImpl.class);

    private static final String SESSION_CONFIG_STRICT_HOST_KEY_CHECKING = "StrictHostKeyChecking";

	String root = AppConfig.getProperties().getProperty("sftpRoot").trim();
	String host = AppConfig.getProperties().getProperty("sftpHost").trim();
	String userName = AppConfig.getProperties().getProperty("sftpUsername").trim();
	String password = AppConfig.getProperties().getProperty("sftpPassword").trim();
	String port = AppConfig.getProperties().getProperty("sftpPort").trim();
	String protocol = AppConfig.getProperties().getProperty("sftpProtocol").trim();
	String privateKey = null/*AppConfig.getProperties().getProperty("sftpPrivateKey").trim()*/;
	String passPhrase = null/*AppConfig.getProperties().getProperty("sftpPassPhrase").trim()*/;
	String sessionStrictHostKeyChecking = AppConfig.getProperties().getProperty("sftpSessionStrictHostKeyChecking").trim();
	String sessionConnectTimeout = AppConfig.getProperties().getProperty("sftpSessionConnectTimeout").trim();
	String channelConnectedTimeout = AppConfig.getProperties().getProperty("sftpChannelConnectedTimeout").trim();
	
    @Override
    public boolean uploadFile(String targetPath, InputStream inputStream) throws Exception {
        ChannelSftp sftp = this.createSftp();
        try {
            LOG.info("config : " + root);
            sftp.lcd(root);
            LOG.info("Change path to {}", root);

            int index = targetPath.lastIndexOf("/");
            String fileDir = targetPath.substring(0, index);
            LOG.info("fileDir : " + fileDir);
            String fileName = targetPath.substring(index + 1);
            boolean dirs = this.createDirs(fileDir, sftp);
            if (!dirs) {
                LOG.error("Remote path error. path:{}", targetPath);
                throw new Exception("Upload File failure");
            }
            sftp.put(inputStream, fileName);
            return true;
        } catch (Exception e) {
            LOG.error("Upload file failure. TargetPath: {}", targetPath, e);
            throw new Exception("Upload File failure");
        } finally {
            this.disconnect(sftp);
        }
    }

    @Override
    public boolean uploadFile(String targetPath, File file) throws Exception {
        return this.uploadFile(targetPath, new FileInputStream(file));
    }

    @Override
    public File downloadFile(String targetPath) throws Exception {
        ChannelSftp sftp = this.createSftp();
        OutputStream outputStream = null;
        try {
            sftp.cd(root);
            LOG.info("Change path to {}", root);

            File file = new File(targetPath.substring(targetPath.lastIndexOf("/") + 1));

            outputStream = new FileOutputStream(file);
            sftp.get(targetPath, outputStream);
            LOG.info("Download file success. TargetPath: {}", targetPath);
            return file;
        } catch (Exception e) {
            LOG.error("Download file failure. TargetPath: {}", targetPath, e);
            throw new Exception("Download File failure");
        } finally {
            if (outputStream != null) {
                outputStream.close();
            }
            this.disconnect(sftp);
        }
    }

    @Override
    public boolean deleteFile(String targetPath) throws Exception {
        ChannelSftp sftp = null;
        try {
            sftp = this.createSftp();
            sftp.cd(root);
            sftp.rm(targetPath);
            return true;
        } catch (Exception e) {
            LOG.error("Delete file failure. TargetPath: {}", targetPath, e);
            throw new Exception("Delete File failure");
        } finally {
            this.disconnect(sftp);
        }
    }

    private boolean createDirs(String dirPath, ChannelSftp sftp) {
        LOG.info(dirPath + " : ");
        if (dirPath != null && !dirPath.isEmpty()
                && sftp != null) {
            String[] dirs = Arrays.stream(dirPath.split("/"))
                    .filter(StringUtils::isNotBlank)
                    .toArray(String[]::new);

            for (String dir : dirs) {
                try {
                    sftp.cd(dir);
                    LOG.info("Change directory {}", dir);
                } catch (Exception e) {
                    try {
                        sftp.mkdir(dir);
                        LOG.info("Create directory {}", dir);
                    } catch (SftpException e1) {
                        LOG.error("Create directory failure, directory:{}", dir, e1);
                        e1.printStackTrace();
                    }
                    try {
                        sftp.cd(dir);
                        LOG.info("Change directory {}", dir);
                    } catch (SftpException e1) {
                        LOG.error("Change directory failure, directory:{}", dir, e1);
                        e1.printStackTrace();
                    }
                }
            }
            return true;
        }
        return false;
    }

    private Session createSession(JSch jsch, String host, String username, Integer port) throws Exception {
        Session session = null;

        if (port <= 0) {
            session = jsch.getSession(username, host);
        } else {
            session = jsch.getSession(username, host, port);
        }

        if (session == null) {
            throw new Exception(host + " session is null");
        }

        session.setConfig(SESSION_CONFIG_STRICT_HOST_KEY_CHECKING, sessionStrictHostKeyChecking);
        return session;
    }


    private ChannelSftp createSftp() throws Exception {
        LOG.info("enter1");
        JSch jsch = new JSch();
        LOG.info("Try to connect sftp[" + userName + "@" + host + "], use password[" + password + "]");

        Session session = createSession(jsch, host, userName, Integer.parseInt(port));
        session.setPassword(password);
        session.connect(Integer.parseInt(sessionConnectTimeout));

        LOG.info("Session connected to {}.", host);

        Channel channel = session.openChannel(protocol);
        channel.connect(Integer.parseInt(channelConnectedTimeout));

        LOG.info("Channel created to {}.", host);

        return (ChannelSftp) channel;
    }

    private ChannelSftp connectByKey() throws Exception {
        JSch jsch = new JSch();

        if (StringUtils.isNotBlank(privateKey)) {
            if (StringUtils.isNotBlank(passPhrase)) {
                jsch.addIdentity(privateKey, passPhrase);
            } else {
                jsch.addIdentity(privateKey);
            }
        }
        LOG.info("Try to connect sftp[" + userName + "@" + host + "], use private key[" + privateKey
                + "] with passphrase[" + passPhrase + "]");

        Session session = createSession(jsch, host, userName, Integer.parseInt(port));

        session.connect(Integer.parseInt(sessionConnectTimeout));
        LOG.info("Session connected to " + host + ".");

        Channel channel = session.openChannel(protocol);
        channel.connect(Integer.parseInt(channelConnectedTimeout));
        LOG.info("Channel created to " + host + ".");
        return (ChannelSftp) channel;
    }

    private void disconnect(ChannelSftp sftp) {
        try {
            if (sftp != null) {
                if (sftp.isConnected()) {
                    sftp.disconnect();
                } else if (sftp.isClosed()) {
                    LOG.info("sftp is closed already");
                }
                if (null != sftp.getSession()) {
                    sftp.getSession().disconnect();
                }
            }
        } catch (JSchException e) {
            e.printStackTrace();
        }
    }
}
