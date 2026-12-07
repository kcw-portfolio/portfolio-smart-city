package org.eclipse.dex.server.demo.smartcity.module.s112v;

import org.eclipse.dex.server.demo.smartcity.base.services.Er112vService;
import org.eclipse.dex.server.demo.smartcity.base.services.ErEventService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.ChannelOption;
import io.netty.channel.ChannelPipeline;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioServerSocketChannel;

public class NettySocketServer_112v {

	private static final Logger LOG = LoggerFactory.getLogger(NettySocketServer_112v.class);

	private int port;
	private Er112vService er112vService;
	private ErEventService erEventService;
	// 부모 스레드, 자식 스레드
	private EventLoopGroup bossGroup = new NioEventLoopGroup(1);
	private EventLoopGroup workerGroup = new NioEventLoopGroup();
	private ChannelFuture f;

	public NettySocketServer_112v(int port, Er112vService er112vService, ErEventService erEventService) {
		this.port = port;
		this.er112vService = er112vService;
		this.erEventService = erEventService;
	}

	public void run() {

		bossGroup = new NioEventLoopGroup(1);
		workerGroup = new NioEventLoopGroup();

		ServerBootstrap b = new ServerBootstrap();
		b.group(bossGroup, workerGroup).channel(NioServerSocketChannel.class)
				.childHandler(new ChannelInitializer<SocketChannel>() {
					@Override
					public void initChannel(SocketChannel ch) throws Exception {
						ChannelPipeline pipeline = ch.pipeline();
						// handler setting
						pipeline.addLast(new NettySocketServerHandler_112v(er112vService, erEventService));
					}
				}).option(ChannelOption.SO_BACKLOG, 128).childOption(ChannelOption.SO_KEEPALIVE, true);

		try {
			f = b.bind(port).sync();
			f.channel().closeFuture().sync();
		} catch (InterruptedException e) {
			LOG.info(e.getMessage());
			stop();
		} catch (Exception e) {
			LOG.info(e.getMessage());
		}

	}

	public void stop() {

		try {
			// shutdown EventLoopGroup
			bossGroup.shutdownGracefully().sync();
			workerGroup.shutdownGracefully().sync();
		} catch (InterruptedException e) {
			LOG.info(e.getMessage());
		} catch (Exception e) {
			LOG.info(e.getMessage());
		}

	}

}
