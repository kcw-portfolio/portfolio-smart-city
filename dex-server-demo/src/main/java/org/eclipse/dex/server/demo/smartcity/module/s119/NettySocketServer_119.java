package org.eclipse.dex.server.demo.smartcity.module.s119;

import org.eclipse.dex.server.demo.smartcity.base.services.Er119Service;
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

public class NettySocketServer_119 {

	private static final Logger LOG = LoggerFactory.getLogger(NettySocketServer_119.class);

	private int port;
	private Er119Service er119Service;
	private ErEventService erEventService;
	// 부모 스레드, 자식 스레드
	private EventLoopGroup bossGroup = new NioEventLoopGroup(1);
	private EventLoopGroup workerGroup = new NioEventLoopGroup();
	private ChannelFuture f;

	public NettySocketServer_119(int port, Er119Service er119Service, ErEventService erEventService) {
		this.port = port;
		this.er119Service = er119Service;
		this.erEventService = erEventService;
	}

	public void run() {

		// 부모 스레드, 자식 스레드
		bossGroup = new NioEventLoopGroup(1);
		workerGroup = new NioEventLoopGroup();

		// ServerBootstrap - 서버 어플리케이션을 위한 부트스트랩
		ServerBootstrap b = new ServerBootstrap();
		// group() - 스레드 그룹 초기화 ( 부모, 자식 )
		// Parent - 클라이언트의 요청 수락 스레드
		// Child - IO, Event 처리 스레드
		b.group(bossGroup, workerGroup)
				// channel() - 소켓의 입출력 모드 설정 (NioServerSocketChannel은 논블록킹모드)
				.channel(NioServerSocketChannel.class)
				// childHandler() - 소켓 채널로 송수신되는 데이터를 가공
				.childHandler(new ChannelInitializer<SocketChannel>() {
					@Override
					public void initChannel(SocketChannel ch) throws Exception {
						// 채널 파이프라인 생성
						ChannelPipeline pipeline = ch.pipeline();
						// handler setting
						pipeline.addLast(new NettySocketServerHandler_119(er119Service, erEventService));
					}
				})
				// option() - 서버 소켓의 옵션
				.option(ChannelOption.SO_BACKLOG, 128)
				// childOption() - 클라이언트 소켓의 옵션
				.childOption(ChannelOption.SO_KEEPALIVE, true);

		try {
			f = b.bind(port).sync();
			f.channel().closeFuture().sync();
		} catch (InterruptedException e) {
//			System.out.println("인터럽트");
			LOG.info(e.getMessage());
			stop();
		} catch (Exception e) {
//			System.out.println("일반");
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
