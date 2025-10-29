package com.hzx.game.net;

import com.hzx.game.net.handler.LogicHandler;
import com.hzx.game.net.handler.ProtobufPrintHandler;
import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import io.netty.handler.codec.protobuf.ProtobufDecoder;
import io.netty.handler.codec.protobuf.ProtobufEncoder;
import io.netty.handler.logging.LogLevel;
import io.netty.handler.logging.LoggingHandler;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class LogicTcpServer {

    private static final int PORT = 9002;

    private final StateSyncMgr stateSyncMgr;

    @PostConstruct
    public void start() {
        NioEventLoopGroup boss = new NioEventLoopGroup(1);
        NioEventLoopGroup work = new NioEventLoopGroup();
        ServerBootstrap b = new ServerBootstrap()
                .group(boss, work)
                .channel(NioServerSocketChannel.class)
                .childHandler(new ChannelInitializer<SocketChannel>() {
                    @Override
                    protected void initChannel(SocketChannel channel) throws Exception {
                        channel.pipeline()
//                                .addLast(new LoggingHandler(LogLevel.INFO))
                                .addLast(new ProtobufDecoder(msg.MsgProtocol.MoveReq.getDefaultInstance()))
                                .addLast(new ProtobufEncoder())
                                .addLast(new ProtobufPrintHandler())
                                .addLast(new LogicHandler(stateSyncMgr));
                    }
                });
        b.bind(PORT).syncUninterruptibly();
        System.out.println("Logic TCP listen " + PORT);

    }

}
