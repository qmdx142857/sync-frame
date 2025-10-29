package com.hzx.game.net;

import com.hzx.game.dto.Player;
import io.netty.channel.Channel;
import io.netty.channel.group.ChannelGroup;
import io.netty.channel.group.DefaultChannelGroup;
import io.netty.util.concurrent.GlobalEventExecutor;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

@Component
public class StateSyncMgr {

    private final Map<Long, Player> players = new ConcurrentHashMap<>();

    private final ChannelGroup clients = new DefaultChannelGroup(GlobalEventExecutor.INSTANCE);

    private final ScheduledExecutorService executor = Executors.newSingleThreadScheduledExecutor();

    private int frameId = 0;

    @PostConstruct
    public void startTick() {
        executor.scheduleAtFixedRate(this::broadcast, 0, 500, TimeUnit.MILLISECONDS);
    }

    private void broadcast() {
        msg.MsgProtocol.SyncFrame.Builder builder = msg.MsgProtocol.SyncFrame.newBuilder().setFrameId(frameId++);
        players.values().forEach(p -> builder.addPlayers(
                msg.MsgProtocol.PlayerSnap.newBuilder()
                        .setPlayerId(p.getId())
                        .setX(p.getX())
                        .setY(p.getY())
                        .setHp(p.getHp()))
        );
        System.out.println("【广播】帧 " + (frameId - 1) + " 玩家数量=" + builder.getPlayersCount());
        clients.writeAndFlush(builder.build());
    }

    public void onMove(long pid, long dx, long dy) {
        Player player = players.computeIfAbsent(pid, Player::new);
        player.setX(player.getX() + dx);
        player.setY(player.getY() + dy);
    }

    public long getX(long pid) {
        return players.computeIfAbsent(pid, Player::new).getX();
    }

    public long getY(long pid) {
        return players.computeIfAbsent(pid, Player::new).getY();
    }

    public void addClient(Channel ch) {
        clients.add(ch);
    }

}
