package com.hzx.game.net.client;

import com.hzx.game.net.client.handler.PlayerMoveHandler;
import io.netty.bootstrap.Bootstrap;
import io.netty.channel.Channel;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioSocketChannel;
import io.netty.handler.codec.protobuf.ProtobufDecoder;
import io.netty.handler.codec.protobuf.ProtobufEncoder;

import java.util.Random;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

public class PlayerSession {

    private static final String HOST = "127.0.0.1";
    private static final int PORT = 9002;

    private final EventLoopGroup worker;
    private final long playerId;
    private final Random random = new Random();
    private Channel channel;
    private ScheduledExecutorService mover; // 定时移动

    public PlayerSession(EventLoopGroup worker, long playerId) {
        this.worker = worker;
        this.playerId = playerId;
    }

    public void connect() {
        Bootstrap bootstrap = new Bootstrap()
                .group(worker)
                .channel(NioSocketChannel.class)
                .handler(new ChannelInitializer<SocketChannel>() {
                    @Override
                    protected void initChannel(SocketChannel channel) throws Exception {
                        channel.pipeline()
                                .addLast(new ProtobufEncoder())
                                .addLast(new ProtobufDecoder(msg.MsgProtocol.SyncFrame.getDefaultInstance()))
                                .addLast(new PlayerMoveHandler(playerId));
                    }
                });

        channel = bootstrap.connect(HOST, PORT).syncUninterruptibly().channel();
        System.out.println("玩家 " + playerId + " 已连接");

        // 每秒移动一次
        mover = new ScheduledThreadPoolExecutor(1);
        mover.scheduleWithFixedDelay(this::move, 0, 5, TimeUnit.SECONDS);
    }

    public void disconnect() {
        mover.shutdownNow();
        if (channel != null) {
            channel.close();
        }
        System.out.println("玩家 " + playerId + " 断开");
    }

    private void move() {
        if (channel.isActive()) {
            msg.MsgProtocol.MoveReq req = msg.MsgProtocol.MoveReq.newBuilder()
                    .setPlayerId(playerId)
                    .setDx(random.nextInt(100))
                    .setDy(random.nextInt(100))
                    .build();
            channel.writeAndFlush(req);
        }
    }

}
