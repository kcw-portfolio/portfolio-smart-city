package org.eclipse.dex.server.demo.config;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.security.KeyStore;
import java.util.Properties;

import org.eclipse.dex.server.demo.DexServerDemo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class AppConfig {

	private static final Logger LOG = LoggerFactory.getLogger(AppConfig.class);

	/** The supported version of the specification */
	private static final String VERSION = "1.0";

	/** The default CoAP port for unsecured CoAP communication */
	private static final int DEFAULT_COAP_PORT = 5683;

	/** The default CoAP port for secure CoAP communication */
	private static final int DEFAULT_COAP_SECURE_PORT = 5684;

	private static final String DEFAULT_KEYSTORE_TYPE = KeyStore.getDefaultType();

	private static final String DEFAULT_KEYSTORE_ALIAS = "gwanak";

	private static final String DEFAULT_WEB_DIRECTORY = DexServerDemo.class.getClassLoader().getResource("webapp").toExternalForm();

	private static final String DEFAULT_DATABASE_KIND = "postgresql";

	private static final String DEFAULT_DB_PATH = "127.0.0.1:5432/gwanak";

	////add platform option
	private static final String DEFAULT_PLATFORM = "lwm2m";
	////add platform option

	//add sms option
	private static final Integer SMS_USE_CLASS = 1;

	private static final String SMS_SENDER = "0625305352";

	private static final String SMS_URL_1 = "https://apis.aligo.in/send/";

	private static final String SMS_URL_2 = "https://apis.aligo.in/remain";

	private static final String SMS_KEY = "xljas6f3xqsxdautpft41llnfv9r9z81";

	private static final String SMS_USER_ID = "imrbiz01";
	//add sms option
	
	//add smartcity file directory option
	private static final String SMARTCITY_TEMP_DIR = "./smartcity/tmp";
	
	private static final String SMARTCITY_UPLOAD_DIR = "./smartcity/upload";
	//add smartcity file directory option
	
	//add sftp option
	private static final String SFTP_PROTOCOL = "sftp";
	private static final String SFTP_HOST = "192.168.1.14";
	private static final String SFTP_PORT = "22";
	private static final String SFTP_USERNAME = "kcw";
	private static final String SFTP_PASSWORD = "2345";
	private static final String SFTP_ROOT = "C:/home/wenmedia/FTP/image/watch";
	private static final String SFTP_PRIVATE_KEY = "";
	private static final String SFTP_PASSPHRASE = "";
	private static final String SFTP_SESSION_STRICT_HOST_KEY_CHECKING = "no";
	private static final String SFTP_SESSION_CONNECT_TIMEOUT = "15000";
	private static final String SFTP_CHANNEL_CONNECTED_TIMEOUT = "15000";

	private static Properties appAroperties = new Properties();

	//Set Config File Job Start & End--------------------------
	public static void loadConfig(String configPath) {
		try {

			String appConfigPath = null;

			checkConfigFileExist(configPath); //make config file
			appConfigPath = (configPath == null || "".equals(configPath)) ? "application.properties" : configPath;

			InputStream is = new FileInputStream(appConfigPath);
			appAroperties.load(new InputStreamReader(is, "UTF-8"));

			//################### database setting ###################
			if (appAroperties.getProperty("serverBuildVersion") == null || appAroperties.getProperty("serverBuildVersion").length() == 0) {
				appAroperties.setProperty("serverBuildVersion", "1.0.0");
			}

			//################### additional lwm2m model path ###################
			if (appAroperties.getProperty("modelPath") == null || appAroperties.getProperty("modelPath").length() == 0) {
				appAroperties.setProperty("modelPath", "./definitions");
			}

			//################### database setting ###################
			if (appAroperties.getProperty("databaseKind") == null || appAroperties.getProperty("databaseKind").length() == 0) {
				appAroperties.setProperty("databaseKind", DEFAULT_DATABASE_KIND);
			}

			if (appAroperties.getProperty("databasePath") == null || appAroperties.getProperty("databasePath").length() == 0) {
				appAroperties.setProperty("databasePath", DEFAULT_DB_PATH);
			}

			if (appAroperties.getProperty("databaseId") == null || appAroperties.getProperty("databaseId").length() == 0) {
				appAroperties.setProperty("databaseId", "");
			}

			if (appAroperties.getProperty("databasePassword") == null || appAroperties.getProperty("databasePassword").length() == 0) {
				appAroperties.setProperty("databasePassword", "");
			}

			if (appAroperties.getProperty("sqlFilePath") == null || appAroperties.getProperty("sqlFilePath").length() == 0) {
				appAroperties.setProperty("sqlFilePath", "");
			}

			//################### coap setting ###################
			if (appAroperties.getProperty("coaphostAddress") == null || appAroperties.getProperty("coaphostAddress").length() == 0) {
				appAroperties.setProperty("coaphostAddress", "0.0.0.0/0.0.0.0");
			}

			if (appAroperties.getProperty("coapHostPort") == null || appAroperties.getProperty("coapHostPort").length() == 0) {
				appAroperties.setProperty("coapHostPort", String.valueOf(DEFAULT_COAP_PORT));
			}

			//################### coaps setting ###################

			if (appAroperties.getProperty("secureCoaphostAddress") == null || appAroperties.getProperty("secureCoaphostAddress").length() == 0) {
				appAroperties.setProperty("secureCoaphostAddress", "");
			}
			if (appAroperties.getProperty("secureCoaphostPort") == null || appAroperties.getProperty("secureCoaphostPort").length() == 0) {
				appAroperties.setProperty("secureCoaphostPort", String.valueOf(DEFAULT_COAP_SECURE_PORT));
			}

			//################### x.509 setting ###################
			if (appAroperties.getProperty("keystore") == null || appAroperties.getProperty("keystore").length() == 0) {
				appAroperties.setProperty("keystore", "");
			}

			if (appAroperties.getProperty("keystorePass") == null || appAroperties.getProperty("keystorePass").length() == 0) {
				appAroperties.setProperty("keystorePass", "");
			}

			if (appAroperties.getProperty("keystoreType") == null || appAroperties.getProperty("keystoreType").length() == 0) {
				appAroperties.setProperty("keystoreType", DEFAULT_KEYSTORE_TYPE);
			}

			if (appAroperties.getProperty("keystoreAlias") == null || appAroperties.getProperty("keystoreAlias").length() == 0) {
				appAroperties.setProperty("keystoreAlias", DEFAULT_KEYSTORE_ALIAS);
			}

			//################### jetty setting ###################
			if (appAroperties.getProperty("webhost") == null || appAroperties.getProperty("webhost").length() == 0) {
				//appAroperties.setProperty("webhost", "0.0.0.0");
				appAroperties.setProperty("webhost", "localhost");
			}

			if (appAroperties.getProperty("webport") == null || appAroperties.getProperty("webport").length() == 0) {
				appAroperties.setProperty("webport", String.valueOf(8080));
			}

			if (appAroperties.getProperty("webDirectory") == null || appAroperties.getProperty("webDirectory").length() == 0) {
				appAroperties.setProperty("webDirectory", "");
			}

			if (appAroperties.getProperty("sessionTimeout") == null || appAroperties.getProperty("sessionTimeout").length() == 0) {
				appAroperties.setProperty("sessionTimeout", "1800");
			}

			//################### https setting ###################
			if (appAroperties.getProperty("secureWebPort") == null || appAroperties.getProperty("secureWebPort").length() == 0) {
				appAroperties.setProperty("secureWebPort", String.valueOf(8443));
			}
			if (appAroperties.getProperty("secureWebStorePath") == null || appAroperties.getProperty("secureWebStorePath").length() == 0) {
				appAroperties.setProperty("secureWebStorePath", "");
			}
			if (appAroperties.getProperty("secureWebStorePass") == null || appAroperties.getProperty("secureWebStorePass").length() == 0) {
				appAroperties.setProperty("secureWebStorePass", "");
			}
			if (appAroperties.getProperty("secureWebStoreManagerPass") == null || appAroperties.getProperty("secureWebStoreManagerPass").length() == 0) {
				appAroperties.setProperty("secureWebStoreManagerPass", "");
			}

			//################### debug mode setting ###################
			if (appAroperties.getProperty("debugMode") == null || appAroperties.getProperty("debugMode").length() == 0) {
				appAroperties.setProperty("debugMode", "");
			}

			if (appAroperties.getProperty("devMode") == null || appAroperties.getProperty("devMode").length() == 0) {
				appAroperties.setProperty("devMode", "");
			}

			//################### etc server setting ###################
			//server version
			if (appAroperties.getProperty("serverVersion") == null || appAroperties.getProperty("serverVersion").length() == 0) {
				appAroperties.setProperty("serverVersion", "1.0");
			}

			//Use Api Auth
			if (appAroperties.getProperty("useApiAuth") == null || appAroperties.getProperty("useApiAuth").length() == 0) {
				appAroperties.setProperty("useApiAuth", "true");
			}

			if (appAroperties.getProperty("startObserve") == null || appAroperties.getProperty("startObserve").length() == 0) {
				appAroperties.setProperty("startObserve", "false");
			}

			if (appAroperties.getProperty("observationExtendMode") == null || appAroperties.getProperty("observationExtendMode").length() == 0) {
				appAroperties.setProperty("observationExtendMode", "false");
			}

			//# Use Client Resource Update(default : true).
			if (appAroperties.getProperty("clientUpdate") == null || appAroperties.getProperty("clientUpdate").length() == 0) {
				appAroperties.setProperty("clientUpdate", "true");
			}

			//# Use Client Resource Update(default : true).
			if (appAroperties.getProperty("locationUpdate") == null || appAroperties.getProperty("locationUpdate").length() == 0) {
				appAroperties.setProperty("locationUpdate", "false");
			}

			//# Use Client Current Time Setting[3/0/13](default : false).
			if (appAroperties.getProperty("clientTimeSet") == null || appAroperties.getProperty("clientTimeSet").length() == 0) {
				appAroperties.setProperty("clientTimeSet", "false");
			}

			//redis url
			if (appAroperties.getProperty("redisUrl") == null || appAroperties.getProperty("redisUrl").length() == 0) {
				appAroperties.setProperty("redisUrl", "");
			}

			if (appAroperties.getProperty("dataRecord") == null || appAroperties.getProperty("dataRecord").length() == 0) {
				appAroperties.setProperty("dataRecord", "true");
			}

			if (appAroperties.getProperty("currentDataRecord") == null || appAroperties.getProperty("currentDataRecord").length() == 0) {
				appAroperties.setProperty("currentDataRecord", "true");
			}

			if (appAroperties.getProperty("tempDirectory") == null || appAroperties.getProperty("tempDirectory").length() == 0) {
				appAroperties.setProperty("tempDirectory", "");
			}

			if (appAroperties.getProperty("uploadDirectory") == null || appAroperties.getProperty("uploadDirectory").length() == 0) {
				appAroperties.setProperty("uploadDirectory", "");
			}
			
			//################### smartcity upload setting #####################
			
			if (appAroperties.getProperty("tempSmartCityDirectory") == null || appAroperties.getProperty("tempSmartCityDirectory").length() == 0) {
				appAroperties.setProperty("tempSmartCityDirectory", "");
			}

			if (appAroperties.getProperty("uploadSmartCityDirectory") == null || appAroperties.getProperty("uploadSmartCityDirectory").length() == 0) {
				appAroperties.setProperty("uploadSmartCityDirectory", "");
			}			

			//################### scheduling setting ###################            
			if (appAroperties.getProperty("schedulingUse") == null || appAroperties.getProperty("schedulingUse").length() == 0) {
				appAroperties.setProperty("schedulingUse", "false");
			}
			if (appAroperties.getProperty("schedulingUseType") == null || appAroperties.getProperty("schedulingUseType").length() == 0) {
				appAroperties.setProperty("schedulingUseType", "ft");
			}
			if (appAroperties.getProperty("schedulingExpressionDeleteFile") == null || appAroperties.getProperty("schedulingExpressionDeleteFile").length() == 0) {
				appAroperties.setProperty("schedulingExpressionDeleteFile", "0 0/1 * 1/1 * ? *");
			}
			//#################### sms setting ########################
			if (appAroperties.getProperty("smsUseClass") == null || appAroperties.getProperty("smsUseClass").length() == 0) {
				appAroperties.setProperty("smsUseClass", String.valueOf(SMS_USE_CLASS));
			}
			if (appAroperties.getProperty("smsSender") == null || appAroperties.getProperty("smsSender").length() == 0) {
				appAroperties.setProperty("smsSender", SMS_SENDER);
			}
			if (appAroperties.getProperty("smsUrl1") == null || appAroperties.getProperty("smsUrl1").length() == 0) {
				appAroperties.setProperty("smsUrl1", SMS_URL_1);
			}
			if (appAroperties.getProperty("smsUrl2") == null || appAroperties.getProperty("smsUrl2").length() == 0) {
				appAroperties.setProperty("smsUrl2", SMS_URL_2);
			}
			if (appAroperties.getProperty("smsKey") == null || appAroperties.getProperty("smsKey").length() == 0) {
				appAroperties.setProperty("smsKey", SMS_KEY);
			}
			if (appAroperties.getProperty("smsUserId") == null || appAroperties.getProperty("smsUserId").length() == 0) {
				appAroperties.setProperty("smsUserId", SMS_USER_ID);
			}
			//#################### sftp setting ########################
			if (appAroperties.getProperty("sftpProtocol") == null || appAroperties.getProperty("sftpProtocol").length() == 0) {
				appAroperties.setProperty("sftpProtocol", SFTP_PROTOCOL);
			}
			if (appAroperties.getProperty("sftpHost") == null || appAroperties.getProperty("sftpHost").length() == 0) {
				appAroperties.setProperty("sftpHost", SFTP_HOST);
			}
			if (appAroperties.getProperty("sftpPort") == null || appAroperties.getProperty("sftpPort").length() == 0) {
				appAroperties.setProperty("sftpPort", SFTP_PORT);
			}
			if (appAroperties.getProperty("sftpUsername") == null || appAroperties.getProperty("sftpUsername").length() == 0) {
				appAroperties.setProperty("sftpUsername", SFTP_USERNAME);
			}
			if (appAroperties.getProperty("sftpPassword") == null || appAroperties.getProperty("sftpPassword").length() == 0) {
				appAroperties.setProperty("sftpPassword", SFTP_PASSWORD);
			}
			if (appAroperties.getProperty("sftpRoot") == null || appAroperties.getProperty("sftpRoot").length() == 0) {
				appAroperties.setProperty("sftpRoot", SFTP_ROOT);
			}
			if (appAroperties.getProperty("sftpPrivateKey") == null || appAroperties.getProperty("sftpPrivateKey").length() == 0) {
				appAroperties.setProperty("sftpPrivateKey", SFTP_PRIVATE_KEY);
			}
			if (appAroperties.getProperty("sftpPassphrase") == null || appAroperties.getProperty("sftpPassphrase").length() == 0) {
				appAroperties.setProperty("sftpPassphrase", SFTP_PASSPHRASE);
			}
			if (appAroperties.getProperty("sftpSessionStrictHostKeyChecking") == null || appAroperties.getProperty("sftpSessionStrictHostKeyChecking").length() == 0) {
				appAroperties.setProperty("sftpSessionStrictHostKeyChecking", SFTP_SESSION_STRICT_HOST_KEY_CHECKING);
			}
			if (appAroperties.getProperty("sftpSessionConnectTimeout") == null || appAroperties.getProperty("sftpSessionConnectTimeout").length() == 0) {
				appAroperties.setProperty("sftpSessionConnectTimeout", SFTP_SESSION_CONNECT_TIMEOUT);
			}
			if (appAroperties.getProperty("sftpChannelConnectedTimeout") == null || appAroperties.getProperty("sftpChannelConnectedTimeout").length() == 0) {
				appAroperties.setProperty("sftpChannelConnectedTimeout", SFTP_CHANNEL_CONNECTED_TIMEOUT);
			}
			

			is.close();

			File tempDirectory = new File(appAroperties.getProperty("tempDirectory"));
			File uploadDirectory = new File(appAroperties.getProperty("uploadDirectory"));
			File tempSmartCityDirectory = new File(appAroperties.getProperty("tempSmartCityDirectory"));
			File uploadSmartCityDirectory = new File(appAroperties.getProperty("uploadSmartCityDirectory"));

			if (!tempDirectory.exists()) {
				tempDirectory.mkdirs();
			}
			
			if (!uploadDirectory.exists()) {
				uploadDirectory.mkdirs();
			}
			
			if (!tempSmartCityDirectory.exists()) {
				tempSmartCityDirectory.mkdirs();
			}

			if (!uploadSmartCityDirectory.exists()) {
				uploadSmartCityDirectory.mkdirs();
			}
			
		} catch (Exception e) {
			LOG.error("ConfigProperties Parsing failed.  Reason: " + e.getMessage());
			e.printStackTrace();
		}
	}

	public static void checkConfigFileExist(String configPath) {
    	File config_file = null;
    	
    	if(configPath != null && !"".equals(configPath)) {
    		config_file = new File(configPath);	
    	}
    	else {
    		config_file = new File("application.properties");	
    	}
    	FileWriter fw = null;
		
		if(!config_file.exists()) {
			
			try {
				fw = new FileWriter(config_file, true);
				//// add platform option
				fw.write("################### Server Info ###################\r\n" + 
						"# Write Server Build Version.\r\n" + 
						"serverBuildVersion=1.0.0"+"\r\n" +
						"\r\n" +
						"################### database setting ###################\r\n" + 
						"# Set Kind. Default: postgresql\r\n" + 
						"databaseKind="+DEFAULT_DATABASE_KIND+"\r\n" +
						"\r\n" +
						"# Set the DataBase Path for server. Default: 127.0.0.1:5432/ems-db\r\n" + 
						"databasePath=127.0.0.1:5432/smartcandle\r\n" +
						"\r\n" +
						"# Set the DataBase UserId for server.\r\n" + 
						"databaseId=\r\n" +
						"\r\n" + 
						"# Set the DataBase UserPassword for server\r\n" + 
						"databasePassword=\r\n" +
						"\r\n" +
						"# Set SqlFilePath.(The value of scriptFileCheck should be set to true.) \r\n" + 
						"sqlfilepath=/DB/import.sql\r\n" + 
						"\r\n" + 
						"################### coap setting ###################\r\n" + 
						"# Set the local CoAP address. Default: any local address\r\n" + 
						"coaphostAddress=0.0.0.0/0.0.0.0\r\n" + 
						"\r\n" + 
						"# Set the local CoAP port. Default: LwM2m.DEFAULT_COAP_PORT\r\n" + 
						"coapHostPort=5683\r\n" + 
						"\r\n" +
						"################### coaps setting ###################\r\n" + 
						"# Set the secure local CoAP address. Default: any local address.\r\n" + 
						"secureCoaphostAddress=0.0.0.0/0.0.0.0\r\n" + 
						"\r\n" + 
						"# Set the secure local CoAP port. Default: LwM2m.DEFAULT_COAP_SECURE_PORT\r\n" + 
						"secureCoaphostPort=5684\r\n" + 
						"\r\n" + 
						"################### x.509 setting ###################\r\n" +
						"# Set the key store file. If set, X.509 mode is enabled, otherwise built-in RPK credentials are used.\r\n" + 
						"keystore=\r\n" + 
						"\r\n" + 
						"# Set the key store password.\r\n" + 
						"keystorePass=\r\n" + 
						"\r\n" + 
						"# Set the key store type. Default: DEFAULT_KEYSTORE_TYPE\r\n" + 
						"keystoreType=\r\n" + 
						"\r\n" +
						"# Set the key store alias to use for server credentials. Default:DEFAULT_KEYSTORE_ALIAS\r\n" + 
						"keystoreAlias=\r\n" + 
						"\r\n" +
						"# Set the key store alias password to use.\r\n" + 
						"keystoreAliasPass=\r\n" +		
						"\r\n" +
						"################### jetty setting ###################\r\n" + 
						"# Set the HTTP address for web server. Default: any local address. Default: any local address.\r\n" + 
						"webhost=0.0.0.0\r\n" + 
						"\r\n" +
						"# Set the HTTP port for web server. Default: 8080.\r\n" + 
						"webport=1810\r\n" + 
						"\r\n" + 
						"# Set the web directory for web server. Default: webapp resource directory.\r\n" + 
						"webDirectory=\r\n" + 
						"\r\n" +	
						"################### https setting ###################\r\n" + 
						"# Set the HTTPS port for web server. Default: 8443.\r\n" + 
						"secureWebPort=1443\r\n" + 
						"\r\n" +
						"# Set the key store file for https certification.\r\n" + 
						"secureWebStorePath=\r\n" + 
						"\r\n" + 
						"# Set the key store password for https certification.\r\n" + 
						"secureWebStorePass=\r\n" + 
						"\r\n" + 
						"# Set an manager password for https authentication.\r\n" + 
						"secureWebStoreManagerPass=\r\n" + 
						"\r\n" +						
						"################### debug mode setting ###################\r\n" +
						"# Set the debug mode option(space/debug). Default : space.\r\n" + 
						"debugMode=\r\n" + 
						"\r\n" +
						"################### dev mode setting ###################\r\n" +
						"# Set the developer mode option(space/dev). Default : space.\r\n" + 
						"devMode=\r\n" + 
						"\r\n" +
						"################### etc server setting ###################\r\n" + 
						"# Set the version for server. Default: 1.0.\r\n" + 
						"serverVersion=1.0\r\n" + 
						"\r\n" +
						"# User Start saved observation.\r\n" + 
						"startObserve=false\r\n" + 
						"\r\n" + 
						"# Use Client Resource Update(default : true).\r\n" + 
						"clientUpdate=true\r\n" + 
						"\r\n" +
						"# Use Client Location Resource Update(default : false).\r\n" + 
						"locationUpdate=false\r\n" +
						"\r\n" +
						"# Set Platform(lwm2m/eiot). Default: lwm2m.\r\n" + 
						"platform=lwm2m\r\n" + 
						"\r\n" +				
						"# Use Save DataRecord. Default: true.\r\n" + 
						"dataRecord=true\r\n" + 
						"\r\n" +
						"################### file upload setting ###################\r\n" + 
						"# Set the file temporary directory.\r\n" + 
						"tempDirectory=c:/temp\r\n" + 
						"\r\n" +
						"# Set the file upload directory.\r\n" + 
						"uploadDirectory=c:/files\r\n" + 
						"\r\n" +
						"################### smartcity file upload setting ###################\r\n" + 
						"# Set the smartcity file temporary directory.\r\n" + 
						"tempSmartCityDirectory="+SMARTCITY_TEMP_DIR+"\r\n" + 
						"\r\n" +
						"# Set the smartcity file upload directory.\r\n" + 
						"uploadSmartCityDirectory="+SMARTCITY_UPLOAD_DIR+"\r\n" + 
						"\r\n" +
						"################### scheduling setting ###################\r\n" + 
						"# Set the use Shceduling. Default: false\r\n" + 
						"schedulingUse=false\r\n" + 
						"\r\n" + 
						"# Set the Shceduling type. Default: ft\r\n" +
						"schedulingUseType=ft\r\n" + 
						"\r\n" + 
						"# Set the Shceduling Expression or interval. Default: 0 0/1 * 1/1 * ? *(fixTime)\r\n" +
						"#schedulingExpressionDeleteFile=5 * * * * ? *\r\n" + 
						"schedulingExpressionDeleteFile=0 0/1 * 1/1 * ? *\r\n" + 
						"\r\n" +
						"################### sms setting ###################\r\n" +
						"# Set the smsUseClass.\r\n" +
						"smsUseClass="+SMS_USE_CLASS+"\r\n" +
						"\r\n" +
						"# Set the smsSender.\r\n" +
						"smsSender="+SMS_SENDER+"\r\n" +
						"\r\n" +
						"# Set the smsUrl1.\r\n" +
						"smsUrl1="+SMS_URL_1+"\r\n" +
						"\r\n" +
						"# Set the smsUrl2.\r\n" +
						"smsUrl2="+SMS_URL_2+"\r\n" +
						"\r\n" +
						"# Set the smsKey.\r\n" +
						"smsKey="+SMS_KEY+"\r\n" +
						"\r\n" +
						"# Set the smsUserId.\r\n" +
						"smsUserId="+SMS_USER_ID+"\r\n" +
						"\r\n" +
						"################### sftp setting ###################\r\n" +
						"# Set sftpProtocol sftp.\r\n" +
						"sftpProtocol="+SFTP_PROTOCOL+"\r\n" +
						"\r\n" +
						"# Set the sftpHost.\r\n" +
						"sftpHost="+SFTP_HOST+"\r\n" +
						"\r\n" +
						"# Set the sftpPort.\r\n" +
						"sftpPort="+SFTP_PORT+"\r\n" +
						"\r\n" +
						"# Set the sftpUsername.\r\n" +
						"sftpUsername="+SFTP_USERNAME+"\r\n" +
						"\r\n" +
						"# Set the sftpPassword.\r\n" +
						"sftpPassword="+SFTP_PASSWORD+"\r\n" +
						"\r\n" +
						"# Set the sftpRoot.\r\n" +
						"sftpRoot="+SFTP_ROOT+"\r\n" +
						"\r\n" +
						"# Set the sftpPrivateKey.\r\n" +
						"sftpPrivateKey="+SFTP_PRIVATE_KEY+"\r\n" +
						"\r\n" +
						"# Set the sftpPassphrase.\r\n" +
						"sftpPassphrase="+SFTP_PASSPHRASE+"\r\n" +
						"\r\n" +
						"# Set the sftpSessionStrictHostKeyChecking.\r\n" +
						"sftpSessionStrictHostKeyChecking="+SFTP_SESSION_STRICT_HOST_KEY_CHECKING+"\r\n" +
						"\r\n" +
						"# Set the sftpSessionConnectTimeout.\r\n" +
						"sftpSessionConnectTimeout="+SFTP_SESSION_CONNECT_TIMEOUT+"\r\n" +
						"\r\n" +
						"# Set the sftpChannelConnectedTimeout.\r\n" +
						"sftpChannelConnectedTimeout="+SFTP_CHANNEL_CONNECTED_TIMEOUT+"\r\n" +
						"\r\n" +
						"");
				BufferedWriter out = new BufferedWriter(fw);
				out.newLine();
				
				fw.flush();
				out.close();
				fw.close(); 
				
				System.out.println("The file is created.");
			} catch (IOException e) {				
				e.printStackTrace();
				LOG.error("checkConfigFileExist error : " + e.getMessage());
			}			 
						
		}  
    }

	public static Properties getProperties() {
		return appAroperties;
	}

	public static void printConfig() {
		LOG.info("######################## Config Print Start #############################");
		LOG.info("********************* Server Info *********************");
		LOG.info("serverBuildVersion : " + appAroperties.getProperty("serverBuildVersion"));
		LOG.info("********************* database setting *********************");
		LOG.info("databaseKind : " + appAroperties.getProperty("databaseKind"));
		LOG.info("databasePath : " + appAroperties.getProperty("databasePath"));
		LOG.info("databaseId : " + appAroperties.getProperty("databaseId"));
		LOG.info("databasePassword : " + appAroperties.getProperty("databasePassword"));
		LOG.info("sqlFilePath : " + appAroperties.getProperty("sqlFilePath"));
		LOG.info("********************* coap setting *********************");
		LOG.info("coaphostAddress : " + appAroperties.getProperty("coaphostAddress"));
		LOG.info("coapHostPort : " + appAroperties.getProperty("coapHostPort"));
		LOG.info("********************* coaps setting *********************");
		LOG.info("secureCoaphostAddress : " + appAroperties.getProperty("secureCoaphostAddress"));
		LOG.info("secureCoaphostPort : " + appAroperties.getProperty("secureCoaphostPort"));
		LOG.info("********************* x.509 setting *********************");
		LOG.info("keystore : " + appAroperties.getProperty("keystore"));
		LOG.info("keystorePass : " + appAroperties.getProperty("keystorePass"));
		LOG.info("keystoreType : " + appAroperties.getProperty("keystoreType"));
		LOG.info("keystoreAlias : " + appAroperties.getProperty("keystoreAlias"));
		LOG.info("keystoreAliasPass : " + appAroperties.getProperty("keystoreAliasPass"));
		LOG.info("********************* jetty setting *********************");
		LOG.info("webhost : " + appAroperties.getProperty("webhost"));
		LOG.info("webport : " + appAroperties.getProperty("webport"));
		LOG.info("webDirectory : " + appAroperties.getProperty("webDirectory"));
		LOG.info("********************* https setting *********************");
		LOG.info("secureWebPort : " + appAroperties.getProperty("secureWebPort"));
		LOG.info("secureWebStorePath : " + appAroperties.getProperty("secureWebStorePath"));
		LOG.info("secureWebStorePass : " + appAroperties.getProperty("secureWebStorePass"));
		LOG.info("secureWebStoreManagerPass : " + appAroperties.getProperty("secureWebStoreManagerPass"));
		LOG.info("********************* debug mode setting *********************");
		LOG.info("debugMode : " + appAroperties.getProperty("debugMode"));
		LOG.info("********************* dev mode setting *********************");
		LOG.info("devMode : " + appAroperties.getProperty("devMode"));
		LOG.info("********************* etc server setting *********************");
		LOG.info("startObserve : " + appAroperties.getProperty("startObserve"));
		LOG.info("autoObservationPath : " + appAroperties.getProperty("autoObservationPath"));
		LOG.info("observationExtendMode : " + appAroperties.getProperty("observationExtendMode"));
		LOG.info("clientUpdate : " + appAroperties.getProperty("clientUpdate"));
		LOG.info("locationUpdate : " + appAroperties.getProperty("locationUpdate"));
		LOG.info("dataRecord : " + appAroperties.getProperty("dataRecord"));
		LOG.info("currentDataRecord : " + appAroperties.getProperty("currentDataRecord"));
		LOG.info("********************* file upload setting *********************");
		LOG.info("tempDirectory : " + appAroperties.getProperty("tempDirectory"));
		LOG.info("uploadDirectory : " + appAroperties.getProperty("uploadDirectory"));
		LOG.info("********************* scheduling setting *********************");
		LOG.info("schedulingUse : " + appAroperties.getProperty("schedulingUse"));
		LOG.info("schedulingUseType : " + appAroperties.getProperty("schedulingUseType"));
		LOG.info("schedulingExpressionDeleteFile : " + appAroperties.getProperty("schedulingExpressionDeleteFile"));
        LOG.info("********************* sms setting *****************************");
		LOG.info("smsUseClass : " + appAroperties.getProperty("smsUseClass"));
		LOG.info("smsSender : " + appAroperties.getProperty("smsSender"));
		LOG.info("smsUrl1 : " + appAroperties.getProperty("smsUrl1"));
		LOG.info("smsUrl2 : " + appAroperties.getProperty("smsUrl2"));
		LOG.info("smsKey : " + appAroperties.getProperty("smsKey"));
		LOG.info("smsUserId : " + appAroperties.getProperty("smsUserId"));
        LOG.info("********************* smartcity fileupload setting *****************************");
		LOG.info("tempSmartCityDirectory : " + appAroperties.getProperty("tempSmartCityDirectory"));
		LOG.info("uploadSmartCityDirectory : " + appAroperties.getProperty("uploadSmartCityDirectory"));
		LOG.info("######################## Config Print End #############################\n");

	}

}
