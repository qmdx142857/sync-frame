package com.hzx.game.net.client;

import io.netty.channel.EventLoopGroup;
import io.netty.channel.nio.NioEventLoopGroup;

import java.util.ArrayList;
import java.util.List;

public class PlayerManager {

    private final int playerCount = 2;
    private final List<PlayerSession> sessions = new ArrayList<>();
    private final EventLoopGroup group = new NioEventLoopGroup(1);

    public void start() throws InterruptedException {
        for (int i = 0; i < playerCount; i++) {
            PlayerSession session = new PlayerSession(group, i + 1);
            sessions.add(session);
            session.connect();
            Thread.sleep(200);
        }

        // 阻塞主线程，JVM 退出时统一关
        Runtime.getRuntime().addShutdownHook(new Thread(this::shutdown));
    }

    private void shutdown() {
        sessions.forEach(PlayerSession::disconnect);
        group.shutdownGracefully();
    }

}
