/*******************************************************************************
 * Copyright (c) 2013-2015 Sierra Wireless and others.
 * 
 * All rights reserved. This program and the accompanying materials
 * are made available under the terms of the Eclipse Public License v2.0
 * and Eclipse Distribution License v1.0 which accompany this distribution.
 * 
 * The Eclipse Public License is available at
 *    http://www.eclipse.org/legal/epl-v20.html
 * and the Eclipse Distribution License is available at
 *    http://www.eclipse.org/org/documents/edl-v10.html.
 * 
 * Contributors:
 *     Sierra Wireless - initial API and implementation
 *     Bosch Software Innovations - added Redis URL support with authentication
 *     Firis SA - added mDNS services registering 
 *******************************************************************************/
package org.eclipse.dex.server.demo;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.net.BindException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.URI;
import java.security.Key;
import java.security.KeyStore;
import java.security.KeyStoreException;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.cert.Certificate;
import java.security.cert.X509Certificate;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.Enumeration;
import java.util.List;
import java.util.TimeZone;

import javax.jmdns.JmDNS;
import javax.jmdns.ServiceInfo;
import javax.servlet.DispatcherType;
import javax.servlet.MultipartConfigElement;
import javax.servlet.http.HttpServletRequest;

import org.apache.commons.cli.CommandLine;
import org.apache.commons.cli.DefaultParser;
import org.apache.commons.cli.HelpFormatter;
import org.apache.commons.cli.Options;
import org.apache.commons.cli.ParseException;
import org.eclipse.californium.core.network.config.NetworkConfig;
import org.eclipse.californium.core.network.config.NetworkConfig.Keys;
import org.eclipse.californium.scandium.config.DtlsConnectorConfig;
import org.eclipse.dex.core.LwM2m;
import org.eclipse.dex.core.node.codec.DefaultLwM2mNodeDecoder;
import org.eclipse.dex.core.node.codec.DefaultLwM2mNodeEncoder;
import org.eclipse.dex.core.node.codec.LwM2mNodeDecoder;
import org.eclipse.dex.core.util.SecurityUtil;
import org.eclipse.dex.server.californium.DexServer;
import org.eclipse.dex.server.californium.DexServerBuilder;
import org.eclipse.dex.server.californium.ext.ServerRunEventListener;
import org.eclipse.dex.server.californium.registration.CaliforniumRegistrationStore;
import org.eclipse.dex.server.demo.auto.LwM2mDBRecorder;
import org.eclipse.dex.server.demo.auto.ObservationInfoManager;
import org.eclipse.dex.server.demo.config.AppConfig;
import org.eclipse.dex.server.demo.config.JerseyConfig;
import org.eclipse.dex.server.demo.config.JerseySessionListener;
import org.eclipse.dex.server.demo.db.DeviceUpdater;
import org.eclipse.dex.server.demo.db.HibModelProvider;
import org.eclipse.dex.server.demo.db.HibRegistrationStore;
import org.eclipse.dex.server.demo.db.HibSecurityStore;
import org.eclipse.dex.server.demo.db.models.HierarchyItem;
import org.eclipse.dex.server.demo.enums.InternalPath;
import org.eclipse.dex.server.demo.enums.OS;
import org.eclipse.dex.server.demo.filters.ApiAuthFilter;
import org.eclipse.dex.server.demo.filters.CacheFilter;
import org.eclipse.dex.server.demo.interceptors.RepositoryInterceptor;
import org.eclipse.dex.server.demo.repositories.HierarchyItemRepository;
import org.eclipse.dex.server.demo.scheduler.FileDeleteScheduler;
import org.eclipse.dex.server.demo.scheduler.ScheduleConfig;
import org.eclipse.dex.server.demo.services.Lwm2mControlService;
import org.eclipse.dex.server.demo.servlet.ClientServlet;
import org.eclipse.dex.server.demo.servlet.CoapEventServlet;
import org.eclipse.dex.server.demo.servlet.EventServlet;
import org.eclipse.dex.server.demo.servlet.ObjectSpecServlet;
import org.eclipse.dex.server.demo.servlet.SecurityServlet;
import org.eclipse.dex.server.demo.smartcity.base.controllers.GetSituationListServlet;
import org.eclipse.dex.server.demo.smartcity.base.controllers.SetFileIdServlet;
import org.eclipse.dex.server.demo.smartcity.base.controllers.SetReceptPrcsOkServlet;
import org.eclipse.dex.server.demo.smartcity.base.controllers.SetRecvNoServlet;
import org.eclipse.dex.server.demo.smartcity.module.s112v.NettyController_112v;
import org.eclipse.dex.server.demo.smartcity.module.s119.NettyController_119;
import org.eclipse.dex.server.demo.smartcity.module.social.NettyController_Social;
import org.eclipse.dex.server.demo.smartcity.module.ws.WebSocket;
import org.eclipse.dex.server.demo.utils.HibernateUtil;
import org.eclipse.dex.server.demo.utils.JsonUtil;
import org.eclipse.dex.server.demo.utils.MagicLwM2mValueConverter;
import org.eclipse.dex.server.demo.utils.RefreshDB;
import org.eclipse.dex.server.demo.utils.ResultDataTable;
import org.eclipse.dex.server.demo.utils.SearchParam;
import org.eclipse.dex.server.demo.utils.SqlUtil;
import org.eclipse.dex.server.model.LwM2mModelProvider;
import org.eclipse.dex.server.redis.RedisRegistrationStore;
import org.eclipse.dex.server.redis.RedisSecurityStore;
import org.eclipse.dex.server.security.EditableSecurityStore;
import org.eclipse.jetty.http.HttpVersion;
import org.eclipse.jetty.server.Handler;
import org.eclipse.jetty.server.HttpConfiguration;
import org.eclipse.jetty.server.HttpConnectionFactory;
import org.eclipse.jetty.server.SecureRequestCustomizer;
import org.eclipse.jetty.server.Server;
import org.eclipse.jetty.server.ServerConnector;
import org.eclipse.jetty.server.SslConnectionFactory;
import org.eclipse.jetty.server.handler.ContextHandler;
import org.eclipse.jetty.server.handler.ContextHandlerCollection;
import org.eclipse.jetty.server.handler.ResourceHandler;
import org.eclipse.jetty.servlet.ErrorPageErrorHandler;
import org.eclipse.jetty.servlet.FilterHolder;
import org.eclipse.jetty.servlet.ServletHolder;
import org.eclipse.jetty.servlets.CrossOriginFilter;
import org.eclipse.jetty.util.ssl.SslContextFactory;
import org.eclipse.jetty.webapp.WebAppContext;
import org.eclipse.jetty.websocket.server.WebSocketHandler;
import org.eclipse.jetty.websocket.servlet.WebSocketServletFactory;
import org.glassfish.jersey.server.ServerProperties;
import org.glassfish.jersey.servlet.ServletContainer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.github.bohnman.squiggly.util.SquigglyUtils;

import redis.clients.jedis.Jedis;
import redis.clients.jedis.JedisPool;
import redis.clients.jedis.util.Pool;

public class DexServerDemo {

	static {
		// Define a default logback.configurationFile
		String property = System.getProperty("logback.configurationFile");
		if (property == null) {
			System.setProperty("logback.configurationFile", "logback-config.xml");
		}
	}

	private static final Logger LOG = LoggerFactory.getLogger(DexServerDemo.class);

	private final static String USAGE = "java -jar dex-server-demo.jar [OPTION]\n\n";

	private final static String DEFAULT_KEYSTORE_TYPE = KeyStore.getDefaultType();

	private final static String DEFAULT_KEYSTORE_ALIAS = "dex";
	
	// by kwon
	public static NettyController_119 nc_119;
	public static NettyController_112v nc_112v;
	public static NettyController_Social nc_social;

	public static void main(String[] args) throws FileNotFoundException {
		// Define options for command line tools
		Options options = new Options();

		final StringBuilder RPKChapter = new StringBuilder();
		RPKChapter.append("\n .");
		RPKChapter.append("\n .");
		RPKChapter.append("\n================================[ RPK ]=================================");
		RPKChapter.append("\n| By default Dex demo uses an embedded self-signed certificate and  |");
		RPKChapter.append("\n| trusts any client certificates allowing to use RPK or X509           |");
		RPKChapter.append("\n| at client side.                                                      |");
		RPKChapter.append("\n| To use RPK only with your own keys :                                 |");
		RPKChapter.append("\n|            -pubk -prik options should be used together.              |");
		RPKChapter.append("\n| To get helps about files format and how to generate it, see :        |");
		RPKChapter.append("\n| See https://github.com/eclipse/dex/wiki/Credential-files-format   |");
		RPKChapter.append("\n------------------------------------------------------------------------");

		final StringBuilder X509Chapter = new StringBuilder();
		X509Chapter.append("\n .");
		X509Chapter.append("\n .");
		X509Chapter.append("\n===============================[ X509 ]=================================");
		X509Chapter.append("\n| By default Dex demo uses an embedded self-signed certificate and  |");
		X509Chapter.append("\n| trusts any client certificates allowing to use RPK or X509           |");
		X509Chapter.append("\n| at client side.                                                      |");
		X509Chapter.append("\n| To use X509 with your own server key, certificate and truststore :   |");
		X509Chapter.append("\n|               [-cert, -prik], [-truststore] should be used together  |");
		X509Chapter.append("\n| To get helps about files format and how to generate it, see :        |");
		X509Chapter.append("\n| See https://github.com/eclipse/dex/wiki/Credential-files-format   |");
		X509Chapter.append("\n------------------------------------------------------------------------");

		final StringBuilder X509ChapterDeprecated = new StringBuilder();
		X509ChapterDeprecated.append("\n .");
		X509ChapterDeprecated.append("\n .");
		X509ChapterDeprecated.append("\n=======================[ X509 deprecated way]===========================");
		X509ChapterDeprecated.append("\n| By default Dex demo uses an embedded self-signed certificate and  |");
		X509ChapterDeprecated.append("\n| trusts any client certificates allowing to use RPK or X509           |");
		X509ChapterDeprecated.append("\n| at client side.                                                      |");
		X509ChapterDeprecated.append("\n| If you want to use your own server keys, certificates and truststore,|");
		X509ChapterDeprecated.append("\n| you can provide a keystore using :                                   |");
		X509ChapterDeprecated.append("\n|         -ks, -ksp, [-kst], [-ksa], -ksap should be used together     |");
		X509ChapterDeprecated.append("\n| To get helps about files format and how to generate it, see :        |");
		X509ChapterDeprecated.append("\n| See https://github.com/eclipse/dex/wiki/Credential-files-format   |");
		X509ChapterDeprecated.append("\n------------------------------------------------------------------------");

		options.addOption("h", "help", false, "Display help information.");
		options.addOption("lh", "coaphost", true, "Set the local CoAP address.\n  Default: any local address.");
		options.addOption("lp", "coapport", true,
				String.format("Set the local CoAP port.\n  Default: %d.", LwM2m.DEFAULT_COAP_PORT));
		options.addOption("slh", "coapshost", true, "Set the secure local CoAP address.\nDefault: any local address.");
		options.addOption("slp", "coapsport", true,
				String.format("Set the secure local CoAP port.\nDefault: %d.", LwM2m.DEFAULT_COAP_SECURE_PORT));
		options.addOption("wh", "webhost", true, "Set the HTTP address for web server.\nDefault: any local address.");
		options.addOption("wp", "webport", true, "Set the HTTP port for web server.\nDefault: 8080.");
		options.addOption("m", "modelsfolder", true, "A folder which contains object models in OMA DDF(.xml) format.");
		options.addOption("oc", "activate support of old/deprecated cipher suites.");
		options.addOption("r", "redis", true,
				"Use redis to store registration and securityInfo. \nThe URL of the redis server should be given using this format : 'redis://:password@hostname:port/db_number'\nExample without DB and password: 'redis://localhost:6379'\nDefault: redis is not used.");
		options.addOption("mdns", "publishDNSSdServices", false,
				"Publish dex's services to DNS Service discovery" + RPKChapter);
		options.addOption("pubk", true,
				"The path to your server public key file.\n The public Key should be in SubjectPublicKeyInfo format (DER encoding).");
		options.addOption("prik", true,
				"The path to your server private key file.\nThe private key should be in PKCS#8 format (DER encoding)."
						+ X509Chapter);
		options.addOption("cert", true,
				"The path to your server certificate file.\n"
						+ "The certificate Common Name (CN) should generally be equal to the server hostname.\n"
						+ "The certificate should be in X509v3 format (DER encoding).");
		options.addOption("truststore", true,
				"The path to a root certificate file to trust or a folder containing all the trusted certificates in X509v3 format (DER encoding).\n Default: All certificates are trusted which is only OK for a demo."
						+ X509ChapterDeprecated);
		options.addOption("ks", "keystore", true,
				"Set the key store file.\nIf set, X.509 mode is enabled, otherwise built-in RPK credentials are used.");
		options.addOption("ksp", "storepass", true, "Set the key store password.");
		options.addOption("kst", "storetype", true,
				String.format("Set the key store type.\nDefault: %s.", DEFAULT_KEYSTORE_TYPE));
		options.addOption("ksa", "alias", true, String.format(
				"Set the key store alias to use for server credentials.\nDefault: %s.\n All other alias referencing a certificate will be trusted.",
				DEFAULT_KEYSTORE_ALIAS));
		options.addOption("ksap", "keypass", true, "Set the key store alias password to use.");

		options.addOption("scf", "setConfigFile", true, "Set Config File.");

		HelpFormatter formatter = new HelpFormatter();
		formatter.setWidth(120);
		formatter.setOptionComparator(null);

		// Parse arguments
		CommandLine cl;
		try {
			cl = new DefaultParser().parse(options, args);
		} catch (ParseException e) {
			System.err.println("Parsing failed.  Reason: " + e.getMessage());
			formatter.printHelp(USAGE, options);
			return;
		}

		// Print help
		if (cl.hasOption("help")) {
			formatter.printHelp(USAGE, options);
			return;
		}

		// Abort if unexpected options
		if (cl.getArgs().length > 0) {
			System.err.println("Unexpected option or arguments : " + cl.getArgList());
			formatter.printHelp(USAGE, options);
			return;
		}

		// Abort if all RPK config is not complete
		boolean rpkConfig = false;
		if (cl.hasOption("pubk")) {
			if (!cl.hasOption("prik")) {
				System.err.println("pubk, prik should be used together to connect using RPK");
				formatter.printHelp(USAGE, options);
				return;
			} else {
				rpkConfig = true;
			}
		}

		// Abort if all X509 config is not complete
		boolean x509Config = false;
		if (cl.hasOption("cert")) {
			if (!cl.hasOption("prik")) {
				System.err.println("cert, prik should be used together to connect using X509");
				formatter.printHelp(USAGE, options);
				return;
			} else {
				x509Config = true;
			}
		}

		// Abort if prik is used without complete RPK or X509 config
		if (cl.hasOption("prik")) {
			if (!rpkConfig && !x509Config) {
				System.err.println("prik should be used with cert for X509 config OR pubk for RPK config");
				formatter.printHelp(USAGE, options);
				return;
			}
		}

		// get local address
		String localAddress = cl.getOptionValue("lh");
		String localPortOption = cl.getOptionValue("lp");
		Integer localPort = null;
		if (localPortOption != null) {
			localPort = Integer.parseInt(localPortOption);
		}

		// get secure local address
		String secureLocalAddress = cl.getOptionValue("slh");
		String secureLocalPortOption = cl.getOptionValue("slp");
		Integer secureLocalPort = null;
		if (secureLocalPortOption != null) {
			secureLocalPort = Integer.parseInt(secureLocalPortOption);
		}

		// get http address
		String webAddress = cl.getOptionValue("wh");
		String webPortOption = cl.getOptionValue("wp");
		int webPort = 8080;
		if (webPortOption != null) {
			webPort = Integer.parseInt(webPortOption);
		}

		// Get models folder
		String modelsFolderPath = cl.getOptionValue("m");

		// get the Redis hostname:port
		String redisUrl = cl.getOptionValue("r");

		// get RPK info
		PublicKey publicKey = null;
		PrivateKey privateKey = null;
		if (rpkConfig) {
			try {
				privateKey = SecurityUtil.privateKey.readFromFile(cl.getOptionValue("prik"));
				publicKey = SecurityUtil.publicKey.readFromFile(cl.getOptionValue("pubk"));
			} catch (Exception e) {
				System.err.println("Unable to load RPK files : " + e.getMessage());
				e.printStackTrace();
				formatter.printHelp(USAGE, options);
				return;
			}
		}

		// get X509 info
		X509Certificate certificate = null;
		if (cl.hasOption("cert")) {
			try {
				privateKey = SecurityUtil.privateKey.readFromFile(cl.getOptionValue("prik"));
				certificate = SecurityUtil.certificate.readFromFile(cl.getOptionValue("cert"));
			} catch (Exception e) {
				System.err.println("Unable to load X509 files : " + e.getMessage());
				e.printStackTrace();
				formatter.printHelp(USAGE, options);
				return;
			}
		}

		// get X509 info
		List<Certificate> trustStore = null;
		if (cl.hasOption("truststore")) {
			trustStore = new ArrayList<>();
			File input = new File(cl.getOptionValue("truststore"));

			// check input exists
			if (!input.exists())
				throw new FileNotFoundException(input.toString());

			// get input files.
			File[] files;
			if (input.isDirectory()) {
				files = input.listFiles();
			} else {
				files = new File[] { input };
			}
			for (File file : files) {
				try {
					trustStore.add(SecurityUtil.certificate.readFromFile(file.getAbsolutePath()));
				} catch (Exception e) {
					LOG.warn("Unable to load X509 files {}:{} ", file.getAbsolutePath(), e.getMessage());
				}
			}
		}

		// Get keystore parameters
		String keyStorePath = cl.getOptionValue("ks");
		String keyStoreType = cl.getOptionValue("kst", KeyStore.getDefaultType());
		String keyStorePass = cl.getOptionValue("ksp");
		String keyStoreAlias = cl.getOptionValue("ksa");
		String keyStoreAliasPass = cl.getOptionValue("ksap");

		// Get mDNS publish switch
		Boolean publishDNSSdServices = cl.hasOption("mdns");

		// Custom ..
		String configPath = null;
		if (cl.hasOption("scf")) {
			configPath = cl.getOptionValue("scf");
			LOG.info("<<<<<  config file : " + configPath + "  >>>>>\n");
		} else {
			LOG.error("configFile not found. use -scf option");
			System.exit(-1);
		}

		/** AppConfig **/
		AppConfig.loadConfig(configPath);
		AppConfig.printConfig();

		HibernateUtil.dbKind = AppConfig.getProperties().getProperty("databaseKind");
		HibernateUtil.dbPath = AppConfig.getProperties().getProperty("databasePath");
		HibernateUtil.dbId = AppConfig.getProperties().getProperty("databaseId");
		HibernateUtil.dbPwd = AppConfig.getProperties().getProperty("databasePassword");
		LOG.debug("Database : Path " + HibernateUtil.dbPath + ", dbId : " + HibernateUtil.dbId + ", dbPwd : "
				+ HibernateUtil.dbPwd);

		// DB Connection
		RefreshDB refreshDB = new RefreshDB();
		refreshDB.tryConnect();

		if (AppConfig.getProperties().getProperty("sqlFilePath") != null
				&& !"".equals(AppConfig.getProperties().getProperty("sqlFilePath"))) {
			SqlUtil.SqlFileExecute(AppConfig.getProperties().getProperty("sqlFilePath"));
		}

		/*
		 * // Get keystore parameters if
		 * (AppConfig.getProperties().getProperty("keystore").length() > 0) {
		 * keyStorePath = AppConfig.getProperties().getProperty("keystore"); }
		 * 
		 * if (AppConfig.getProperties().getProperty("keystorePass").length() > 0) {
		 * keyStorePass = AppConfig.getProperties().getProperty("keystorePass"); }
		 * 
		 * keyStoreType = AppConfig.getProperties().getProperty("keystoreType");
		 * keyStoreAlias = AppConfig.getProperties().getProperty("keystoreAlias");
		 * 
		 * if (AppConfig.getProperties().getProperty("keystoreAliasPass").length() > 0)
		 * { keyStoreAliasPass =
		 * AppConfig.getProperties().getProperty("keystoreAliasPass"); }
		 */

		localAddress = AppConfig.getProperties().getProperty("coaphostAddress");
		localPort = Integer.parseInt(AppConfig.getProperties().getProperty("coapHostPort"));

		secureLocalAddress = AppConfig.getProperties().getProperty("secureCoaphostAddress");
		secureLocalPort = Integer.parseInt(AppConfig.getProperties().getProperty("secureCoaphostPort"));

		try {
			createAndStartServer(webAddress, webPort, localAddress, localPort, secureLocalAddress, secureLocalPort,
					modelsFolderPath, redisUrl, publicKey, privateKey, certificate, trustStore, keyStorePath,
					keyStoreType, keyStorePass, keyStoreAlias, keyStoreAliasPass, publishDNSSdServices,
					cl.hasOption("oc"));
		} catch (BindException e) {
			System.err.println(
					String.format("Web port %s is already used, you could change it using 'webport' option.", webPort));
			formatter.printHelp(USAGE, options);
		} catch (Exception e) {
			LOG.error("Jetty stopped with unexpected error ...", e);
		}

	}

	public static void createAndStartServer(String webAddress, int webPort, String localAddress, Integer localPort,
			String secureLocalAddress, Integer secureLocalPort, String modelsFolderPath, String redisUrl,
			PublicKey publicKey, PrivateKey privateKey, X509Certificate certificate, List<Certificate> trustStore,
			String keyStorePath, String keyStoreType, String keyStorePass, String keyStoreAlias,
			String keyStoreAliasPass, Boolean publishDNSSdServices, boolean supportDeprecatedCiphers) throws Exception {
		// Prepare LWM2M server
		DexServerBuilder builder = new DexServerBuilder();
		builder.setEncoder(new DefaultLwM2mNodeEncoder());
		LwM2mNodeDecoder decoder = new DefaultLwM2mNodeDecoder();
		builder.setDecoder(decoder);

		// Create CoAP Config
		NetworkConfig coapConfig;
		File configFile = new File(NetworkConfig.DEFAULT_FILE_NAME);
		if (configFile.isFile()) {
			coapConfig = new NetworkConfig();
			coapConfig.load(configFile);
		} else {
			coapConfig = DexServerBuilder.createDefaultNetworkConfig();
			coapConfig.store(configFile);
		}
		builder.setCoapConfig(coapConfig);

		// ports from CoAP Config if needed
		builder.setLocalAddress(localAddress,
				localPort == null ? coapConfig.getInt(Keys.COAP_PORT, LwM2m.DEFAULT_COAP_PORT) : localPort);
		builder.setLocalSecureAddress(secureLocalAddress,
				secureLocalPort == null ? coapConfig.getInt(Keys.COAP_SECURE_PORT, LwM2m.DEFAULT_COAP_SECURE_PORT)
						: secureLocalPort);

		// Connect to redis if needed
		Pool<Jedis> jedis = null;
		if (redisUrl != null) {
			// TODO support sentinel pool and make pool configurable
			jedis = new JedisPool(new URI(redisUrl));
		}

		// Create DTLS Config
		DtlsConnectorConfig.Builder dtlsConfig = new DtlsConnectorConfig.Builder();
		dtlsConfig.setRecommendedCipherSuitesOnly(!supportDeprecatedCiphers);

		X509Certificate serverCertificate = null;

		X509Certificate[] serverX509CertChain = null;
		Certificate[] trustedCertificateArray = null;
		PublicKey serverPubKey = null;

		if (certificate != null) {
			// use X.509 mode (+ RPK)
			serverCertificate = certificate;
			builder.setPrivateKey(privateKey);
			builder.setCertificateChain(new X509Certificate[] { serverCertificate });
		} else if (publicKey != null) {
			// use RPK only
			builder.setPublicKey(publicKey);
			builder.setPrivateKey(privateKey);
		} else if (keyStorePath != null) {
			LOG.warn(
					"Keystore way [-ks, -ksp, -kst, -ksa, -ksap] is DEPRECATED for dex demo and will probably be removed soon, please use [-cert, -prik, -truststore] options");

			// Deprecated way : Set up X.509 mode (+ RPK)
			try {
				KeyStore keyStore = KeyStore.getInstance(keyStoreType);
				try (FileInputStream fis = new FileInputStream(keyStorePath)) {
					keyStore.load(fis, keyStorePass == null ? null : keyStorePass.toCharArray());
					List<Certificate> trustedCertificates = new ArrayList<>();
					for (Enumeration<String> aliases = keyStore.aliases(); aliases.hasMoreElements();) {
						String alias = aliases.nextElement();
						if (keyStore.isCertificateEntry(alias)) {
							trustedCertificates.add(keyStore.getCertificate(alias));
						} else if (keyStore.isKeyEntry(alias) && alias.equals(keyStoreAlias)) {
							List<X509Certificate> x509CertificateChain = new ArrayList<>();
							Certificate[] certificateChain = keyStore.getCertificateChain(alias);
							if (certificateChain == null || certificateChain.length == 0) {
								LOG.error("Keystore alias must have a non-empty chain of X509Certificates.");
								System.exit(-1);
							}

							for (Certificate cert : certificateChain) {
								if (!(cert instanceof X509Certificate)) {
									LOG.error("Non-X.509 certificate in alias chain is not supported: {}", cert);
									System.exit(-1);
								}
								x509CertificateChain.add((X509Certificate) cert);
							}

							Key key = keyStore.getKey(alias,
									keyStoreAliasPass == null ? new char[0] : keyStoreAliasPass.toCharArray());
							if (!(key instanceof PrivateKey)) {
								LOG.error("Keystore alias must have a PrivateKey entry, was {}",
										key == null ? null : key.getClass().getName());
								System.exit(-1);
							}

							privateKey = (PrivateKey) key;
							serverPubKey = keyStore.getCertificate(alias).getPublicKey();
							serverX509CertChain = x509CertificateChain
									.toArray(new X509Certificate[x509CertificateChain.size()]);

							builder.setPrivateKey((PrivateKey) key);
							serverCertificate = (X509Certificate) keyStore.getCertificate(alias);
							builder.setCertificateChain(serverX509CertChain);
						}
					}

					builder.setSSLContext(keyStore, keyStorePass.toCharArray());
					builder.setTrustedCertificates(
							trustedCertificates.toArray(new Certificate[trustedCertificates.size()]));
				}
			} catch (KeyStoreException | IOException e) {
				LOG.error("Unable to initialize X.509.", e);
				System.exit(-1);
			}
		}

		if (publicKey == null && serverCertificate == null) {
			// public key or server certificated is not defined
			// use default embedded credentials (X.509 + RPK mode)
			try {
				PrivateKey embeddedPrivateKey = SecurityUtil.privateKey
						.readFromResource("credentials/server_privkey.der");
				serverCertificate = SecurityUtil.certificate.readFromResource("credentials/server_cert.der");
				builder.setPrivateKey(embeddedPrivateKey);
				builder.setCertificateChain(new X509Certificate[] { serverCertificate });
			} catch (Exception e) {
				LOG.error("Unable to load embedded X.509 certificate.", e);
				System.exit(-1);
			}
		}

		// Define trust store
		if (serverCertificate != null && keyStorePath == null) {
			if (trustStore != null && !trustStore.isEmpty()) {
				builder.setTrustedCertificates(trustStore.toArray(new Certificate[trustStore.size()]));
			} else {
				// by default trust all
				builder.setTrustedCertificates(new X509Certificate[0]);
			}
		}

		// Set DTLS Config
		builder.setDtlsConfig(dtlsConfig);

		// Define model provider
		LwM2mModelProvider modelProvider = new HibModelProvider();
		builder.setObjectModelProvider(modelProvider);

		// Set securityStore & registrationStore
		EditableSecurityStore securityStore;
		CaliforniumRegistrationStore hibRegistrationStore = null;

		// Client Object - 3 Update
		boolean clientUpdate = Boolean.parseBoolean(AppConfig.getProperties().getProperty("clientUpdate"));

		// Client Object 6 Update
		boolean locationUpdate = Boolean.parseBoolean(AppConfig.getProperties().getProperty("locationUpdate"));

		// Device Updater(manufacturer(/3/0/0), modelNumber(/3/0/1),
		// serialNumber(/3/0/2), firmwareVersion(/3/0/3), latitude(/6/0/0),
		// longitude(/6/0/1))
		DeviceUpdater deviceUpdater = (clientUpdate || locationUpdate) ? new DeviceUpdater(locationUpdate) : null;

		if (jedis == null) {
			securityStore = new HibSecurityStore(privateKey, serverPubKey, serverCertificate, serverX509CertChain,
					trustedCertificateArray);
			hibRegistrationStore = new HibRegistrationStore(deviceUpdater);
			builder.setRegistrationStore(hibRegistrationStore);
		} else {
			// use Redis Store
			securityStore = new RedisSecurityStore(jedis);
			builder.setRegistrationStore(new RedisRegistrationStore(jedis));
		}
		builder.setSecurityStore(securityStore);

		// use a magic converter to support bad type send by the UI.
		builder.setEncoder(new DefaultLwM2mNodeEncoder(new MagicLwM2mValueConverter()));

		// Create and start LWM2M server
		DexServer lwServer = builder.build();

		if (clientUpdate || locationUpdate) {
			deviceUpdater.setLwServer(lwServer);
		}

		final ObservationInfoManager observationInfoManager = new ObservationInfoManager(lwServer);

		String configWebAddress = AppConfig.getProperties().getProperty("webhost");
		String configWebPort = AppConfig.getProperties().getProperty("webport");
		String configWebDirectory = AppConfig.getProperties().getProperty("webDirectory");

		if (configWebDirectory == null || configWebDirectory.length() <= 0) {
			configWebDirectory = DexServerDemo.class.getClassLoader().getResource("webapp").toExternalForm();
		}

		if (configWebAddress != null) {
			webAddress = configWebAddress;
		}

		if (configWebPort != null) {
			webPort = Integer.parseInt(configWebPort);
		}

		// Now prepare Jetty
		InetSocketAddress jettyAddr;
		if (webAddress == null) {
			jettyAddr = new InetSocketAddress(webPort);
		} else {
			jettyAddr = new InetSocketAddress(webAddress, webPort);
		}
		Server server = new Server(jettyAddr);
		WebAppContext root = new WebAppContext();

		root.setInitParameter("org.eclipse.jetty.servlet.Default.dirAllowed", "false");

		JerseyConfig jerseyConfig = new JerseyConfig(lwServer, observationInfoManager, hibRegistrationStore,
				modelProvider);
		ServletContainer servletContainer = new ServletContainer(jerseyConfig);

		ServletHolder sh = new ServletHolder(servletContainer);
		sh.setInitOrder(1);
		sh.setInitParameter(ServerProperties.PROVIDER_PACKAGES,
				InternalPath.ROOT_PATH.getPackagePath() + ";io.swagger.jaxrs.json;io.swagger.jaxrs.listing");

		root.getInitParams().put("org.eclipse.jetty.servlet.Default.useFileMappedBuffer", "false");

		root.setContextPath("/");

		root.addServlet(sh, "/api/*");
//		root.addServlet(sh, "/getSituationList.json");
//		 root.addServlet(sh, "/*");

		root.setResourceBase(configWebDirectory);

		// ResourceCollection resources = new ResourceCollection(new Resource[] {
		// new PathResource(new File(configWebDirectory))
		// });
		//
		// root.setBaseResource(resources);

		root.setParentLoaderPriority(true);
		ErrorPageErrorHandler errorMapper = new ErrorPageErrorHandler() {
			@Override
			public String getErrorPage(HttpServletRequest request) {
				// if (!request.getRequestURI().startsWith("/api/")) {
				if (!request.getRequestURI().startsWith(AppConfig.getProperties().getProperty("apiPrefix").trim())
						|| !request.getRequestURI()
								.contains(AppConfig.getProperties().getProperty("targetApi").trim())) {
					return super.getErrorPage(request);
				} else {
					return null;
				}
			}
		};

		errorMapper.addErrorPage(404, "/");

		root.setErrorHandler(errorMapper);

		ContextHandler swaggerContexthandler = new ContextHandler();
		swaggerContexthandler.setContextPath("/swagger");

		ResourceHandler rh1 = new ResourceHandler();

		rh1.setResourceBase(DexServerDemo.class.getClassLoader().getResource("webapp/swagger").toExternalForm());

		swaggerContexthandler.setHandler(rh1);

		ContextHandlerCollection contexts = new ContextHandlerCollection();
		contexts.setHandlers(new Handler[] { root, swaggerContexthandler });

		root.addEventListener(new JerseySessionListener());

		server.setHandler(contexts);

		/* crossdoamin */
		FilterHolder corsHolder = new FilterHolder(CrossOriginFilter.class);
		corsHolder.setInitParameter(CrossOriginFilter.ALLOWED_ORIGINS_PARAM, "*");
		corsHolder.setInitParameter(CrossOriginFilter.ACCESS_CONTROL_ALLOW_ORIGIN_HEADER, "*");
		corsHolder.setInitParameter(CrossOriginFilter.ALLOWED_METHODS_PARAM, "GET,POST,HEAD,DELETE,PUT,PATCH,OPTIONS");
		corsHolder.setInitParameter(CrossOriginFilter.ALLOWED_HEADERS_PARAM,
				"X-Requested-With,Content-Type,Accept,Origin,__setxhr_");
		corsHolder.setName("cross-origin");

		root.addFilter(corsHolder, "*", EnumSet.allOf(DispatcherType.class));
		root.addFilter(new FilterHolder(ApiAuthFilter.class), "/api/*", EnumSet.allOf(DispatcherType.class));
//		root.addFilter(new FilterHolder(ApiAuthFilter.class), "/*", EnumSet.allOf(DispatcherType.class));
		root.addFilter(new FilterHolder(CacheFilter.class), "/index.html", EnumSet.allOf(DispatcherType.class));

		String apiVersion = "";
		String apiURL = "/api";

		if (apiVersion != null && !"".equals(apiVersion)) {
			apiURL = "/" + apiVersion;
		}

		LwM2mDBRecorder recorder = new LwM2mDBRecorder();

		// Create Servlet
		EventServlet eventServlet = new EventServlet(lwServer, lwServer.getSecuredAddress().getPort());
		ServletHolder eventServletHolder = new ServletHolder(eventServlet);
		root.addServlet(eventServletHolder, apiURL + "/events");

		CoapEventServlet coapEventServlet = new CoapEventServlet(lwServer, lwServer.getSecuredAddress().getPort());
		ServletHolder coapEventServletHolder = new ServletHolder(coapEventServlet);
		root.addServlet(coapEventServletHolder, apiURL + "/events/coap");

		ServletHolder clientServletHolder = new ServletHolder(
				new ClientServlet(lwServer, observationInfoManager, recorder));
		clientServletHolder.getRegistration().setMultipartConfig(new MultipartConfigElement("data/tmp"));
		root.addServlet(clientServletHolder, apiURL + "/origin/clients/*");

		// new Servlet
		ServletHolder getSituationListServletHolder = new ServletHolder(new GetSituationListServlet());
		root.addServlet(getSituationListServletHolder, "/getSituationList.json");

		ServletHolder setRecvNoServletHolder = new ServletHolder(new SetRecvNoServlet());
		root.addServlet(setRecvNoServletHolder, "/setRecvNo.json");

		ServletHolder setReceptPrcsOkServletHolder = new ServletHolder(new SetReceptPrcsOkServlet());
		root.addServlet(setReceptPrcsOkServletHolder, "/setReceptPrcsOk.json");

		ServletHolder setFileIdServlethholer = new ServletHolder(new SetFileIdServlet());
		root.addServlet(setFileIdServlethholer, "/setFileId.json");

		ServletHolder securityServletHolder;
		if (publicKey != null) {
			securityServletHolder = new ServletHolder(new SecurityServlet(securityStore, publicKey));
		} else {
			securityServletHolder = new ServletHolder(new SecurityServlet(securityStore, serverCertificate));
		}
		root.addServlet(securityServletHolder, "/api/origin/security/*");

		ServletHolder objectSpecServletHolder = new ServletHolder(
				new ObjectSpecServlet(lwServer.getModelProvider(), lwServer.getRegistrationService()));
		root.addServlet(objectSpecServletHolder, "/api/origin/objectspecs/*");

		// Register a service to DNS-SD
		if (publishDNSSdServices) {

			// Create a JmDNS instance
			JmDNS jmdns = JmDNS.create(InetAddress.getLocalHost());

			// Publish Dex HTTP Service
			ServiceInfo httpServiceInfo = ServiceInfo.create("_http._tcp.local.", "dex", webPort, "");
			jmdns.registerService(httpServiceInfo);

			// Publish Dex CoAP Service
			ServiceInfo coapServiceInfo = ServiceInfo.create("_coap._udp.local.", "dex", localPort, "");
			jmdns.registerService(coapServiceInfo);

			// Publish Dex Secure CoAP Service
			ServiceInfo coapSecureServiceInfo = ServiceInfo.create("_coaps._udp.local.", "dex", secureLocalPort, "");
			jmdns.registerService(coapSecureServiceInfo);
		}

		// ===========================================================
		// https Setting Start
		// ----------------------------------------------------------

		String osStr = System.getProperty("os.name").toUpperCase();
		OS os = null;
		if (osStr.indexOf("WIN") >= 0) {
			os = OS.WINDOWS;
		} else if (osStr.indexOf("NUX") >= 0) {
			os = OS.LINUX;
		}

		int secureWebPort = 8443;
		secureWebPort = Integer.parseInt(AppConfig.getProperties().getProperty("secureWebPort"));
		String httpsStorePath = AppConfig.getProperties().getProperty("secureWebStorePath");
		String httpsStorePass = AppConfig.getProperties().getProperty("secureWebStorePass");
		String httpsStoreManagerPass = AppConfig.getProperties().getProperty("secureWebStoreManagerPass");

		/* HTTPS 설정 */

		SslContextFactory contextFactory = new SslContextFactory();

		boolean isHTTPSMode = (httpsStorePath != null && !"".equals(httpsStorePath));

		if (isHTTPSMode) {
			contextFactory.setKeyStorePath("file:" + (OS.WINDOWS.equals(os) ? "/" : "") + httpsStorePath);
			LOG.debug("KeyStorePath = file:" + (OS.WINDOWS.equals(os) ? "/" : "") + httpsStorePath);
			contextFactory.setKeyStorePassword(httpsStorePass);
			contextFactory.setKeyManagerPassword(httpsStoreManagerPass);
		}

		SslConnectionFactory sslConnectionFactory = new SslConnectionFactory(contextFactory,
				org.eclipse.jetty.http.HttpVersion.HTTP_1_1.asString());

		HttpConfiguration config = new HttpConfiguration();
		config.setSecureScheme("https");
		config.setSecurePort(secureWebPort);
		config.setOutputBufferSize(32786);
		config.setRequestHeaderSize(8192);
		config.setResponseHeaderSize(8192);
		HttpConfiguration sslConfiguration = new HttpConfiguration(config);
		sslConfiguration.addCustomizer(new SecureRequestCustomizer());
		HttpConnectionFactory httpConnectionFactory = new HttpConnectionFactory(sslConfiguration);

		ServerConnector connector = new ServerConnector(server, sslConnectionFactory, httpConnectionFactory);
		connector.setPort(secureWebPort);

		server.addConnector(connector);

		// ----------------------------------------------------------
		// https Setting End
		// ===========================================================

		lwServer.setServerRunEventListener(new ServerRunEventListener() {

			boolean isStartObs = Boolean.parseBoolean(AppConfig.getProperties().getProperty("startObserve"));

			@Override
			public void onPreStart() {
				recorder.setServer(lwServer);
				Lwm2mControlService.addDataRecorder(recorder);
			}

			@Override
			public void onAfterStart() {
				// 서버 timeZone셋팅
				TimeZone.setDefault(TimeZone.getTimeZone("Asia/Seoul"));

				if (isStartObs) {
					observationInfoManager.startSavedObservation();
				}

				ScheduleConfig scheduleConfig = getScheduleConfig();
				try {
					// scheduleConfig 관련 추가
					if (scheduleConfig != null) {
						LOG.info("scheduleConfig exist.");
						// FileDelete 스케줄러 Start
						FileDeleteScheduler fileDeleteScheduler = new FileDeleteScheduler(scheduleConfig);
						fileDeleteScheduler.start();
					} else {
						LOG.info("scheduleConfig is null");
					}
				} catch (Exception e) {
					e.getStackTrace();
					LOG.error("scheduler error : " + e.getMessage());
				}

			}

			@Override
			public void onPreStop() {

			}

			@Override
			public void onAfterStop() {

			}
		});

		/**
		 * // Execute Socket Thread by Kwon no.1 int _119Port =
		 * Integer.parseInt(AppConfig.getProperties().getProperty("_119Port").trim());
		 * int _112vPort =
		 * Integer.parseInt(AppConfig.getProperties().getProperty("_112vPort").trim());
		 * int mgPort =
		 * Integer.parseInt(AppConfig.getProperties().getProperty("mgPort").trim());
		 * 
		 * NettyController_119 controller_119 = new NettyController_119(_119Port);
		 * NettyController_112v controller_112v = new NettyController_112v(_112vPort);
		 * NettyController_Social controller_social = new
		 * NettyController_Social(mgPort);
		 * 
		 * controller_119.start(); controller_112v.start(); controller_social.start();
		 */

		// Add WebSocket Handler by Kwon
		int wsPort = Integer.parseInt(AppConfig.getProperties().getProperty("wsPort"));
		int wssPort = Integer.parseInt(AppConfig.getProperties().getProperty("wssPort"));

		// Websocket Settings Type No.1 - by Kwon

		Server wsServer;

		/* WSS 설정 */
		if (isHTTPSMode) {
			wsServer = new Server();
			SslContextFactory wsSslContextFactory = new SslContextFactory();
			wsSslContextFactory.setKeyStorePath("file:" + (OS.WINDOWS.equals(os) ? "/" : "") + httpsStorePath);
			wsSslContextFactory.setKeyStorePassword(httpsStorePass);
			wsSslContextFactory.setKeyManagerPassword(httpsStoreManagerPass);
			SslConnectionFactory wsSslConnectionFactory = new SslConnectionFactory(wsSslContextFactory,
					HttpVersion.HTTP_1_1.asString());
			HttpConnectionFactory wsHttpConnectionFactory = new HttpConnectionFactory(new HttpConfiguration());
			ServerConnector wsSslConnector = new ServerConnector(wsServer, wsSslConnectionFactory,
					wsHttpConnectionFactory);
			// wsSslConnector.setHost("localhost");
			wsSslConnector.setPort(wssPort);
			wsServer.addConnector(wsSslConnector);
		} else {
			InetSocketAddress wsAddr;
			if (webAddress == null) {
				wsAddr = new InetSocketAddress(wsPort);
			} else {
				wsAddr = new InetSocketAddress(webAddress, wsPort);
			}
			wsServer = new Server(wsAddr);
		}

		WebSocketHandler wsHandler = new WebSocketHandler() {
			@Override
			public void configure(WebSocketServletFactory factory) {
				factory.getPolicy().setIdleTimeout(Long.MAX_VALUE);
				factory.register(WebSocket.class);
			};
		};

		wsServer.setHandler(wsHandler);
		wsServer.start();
		LOG.info("ws server started at {}.", wsServer.getURI());

		// Start Jetty & Dex
		lwServer.start();
		server.start();
		LOG.info("Web server started at {}.", server.getURI());
		
		// 계층 이벤트를 통해 소켓 쓰레드 구동
		bootSocketListenStart();
	}

	private static ScheduleConfig getScheduleConfig() {

		ScheduleConfig scheduleConfig = null;
		// 스케줄링 사용 설정
		boolean useScheduling = false;
		String schedulingType = null;
		String schedulingExpressionDeleteFile = null;

		useScheduling = Boolean.parseBoolean(AppConfig.getProperties().getProperty("schedulingUse"));
		LOG.info("useScheduling : " + String.valueOf(useScheduling));

		if (useScheduling) {
			schedulingType = AppConfig.getProperties().getProperty("schedulingUseType");
			schedulingExpressionDeleteFile = AppConfig.getProperties().getProperty("schedulingExpressionDeleteFile");
			LOG.info("useScheduling is true schedulingType : " + schedulingType);
			LOG.info("useScheduling is true schedulingExpressionDeleteFile : " + schedulingExpressionDeleteFile);

			scheduleConfig = new ScheduleConfig(1, "DeleteFileTemporary", schedulingExpressionDeleteFile,
					schedulingType, "Scheduling Config for Delete FileTemporary ", 1);
		}
		return scheduleConfig;
	}
	
	public static void socketListenStart(String type) {
		
		if (type.equalsIgnoreCase("119")) {
			int _119Port = Integer.parseInt(AppConfig.getProperties().getProperty("_119Port").trim());
			DexServerDemo.nc_119 = new NettyController_119(_119Port);
			DexServerDemo.nc_119.start();
		} else if (type.equalsIgnoreCase("112v")) {
			int _112vPort = Integer.parseInt(AppConfig.getProperties().getProperty("_112vPort").trim());
			DexServerDemo.nc_112v = new NettyController_112v(_112vPort);
			DexServerDemo.nc_112v.start();
		} else if (type.equalsIgnoreCase("mg")) {
			int _mgPort = Integer.parseInt(AppConfig.getProperties().getProperty("mgPort").trim());
			DexServerDemo.nc_social = new NettyController_Social(_mgPort);
			DexServerDemo.nc_social.start();
		} else if (type.equalsIgnoreCase("010")) {
			// 테스트용
			int _119Port = Integer.parseInt(AppConfig.getProperties().getProperty("_119Port").trim());
			DexServerDemo.nc_119 = new NettyController_119(_119Port);
			DexServerDemo.nc_119.start();
		}
		
	}
	
	public static void socketListenTerminate(String type) {
		
		if (type.equalsIgnoreCase("119")) {
			DexServerDemo.nc_119.interrupt();
		} else if (type.equalsIgnoreCase("112v")) {
			DexServerDemo.nc_112v.interrupt();
		} else if (type.equalsIgnoreCase("mg")) {
			DexServerDemo.nc_social.interrupt();
		} else if (type.equalsIgnoreCase("010")) {
			// 테스트용
			DexServerDemo.nc_119.interrupt();
		}
		
	}
	
	public static void bootSocketListenStart() {
		
		SearchParam searchParam = new SearchParam();
		HierarchyItemRepository repository = RepositoryInterceptor.generateRepository(HierarchyItemRepository.class);
		ResultDataTable result = repository.findAllByIdOfHierarchyGroupAndDepth("events", 0l, searchParam);
		String filterJsonString = JsonUtil.getFilterJsonString(result, null);	
		// System.out.println(filterJsonString);
		
		if (filterJsonString.contains("119") & filterJsonString.contains("긴급출동")) {
			DexServerDemo.socketListenStart("119");
		}
		
		if (filterJsonString.contains("112") & filterJsonString.contains("긴급영상")) {
			DexServerDemo.socketListenStart("112v");
		}
		
		if (filterJsonString.contains("사회적") & filterJsonString.contains("약자")) {
			DexServerDemo.socketListenStart("mg");
		}
		
	}

}
