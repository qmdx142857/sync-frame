package com.hzx.game.net.client.handler;

import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import msg.MsgProtocol;

import java.util.List;

public class PlayerMoveHandler extends SimpleChannelInboundHandler<msg.MsgProtocol.SyncFrame> {

    private final long playerId;

    public PlayerMoveHandler(long playerId) {
        this.playerId = playerId;
    }

    @Override
    protected void channelRead0(ChannelHandlerContext ctx, MsgProtocol.SyncFrame frame) throws Exception {
        List<MsgProtocol.PlayerSnap> playersList = frame.getPlayersList();
        for (MsgProtocol.PlayerSnap snap : playersList) {
            if (snap.getPlayerId() == playerId) {
                System.out.println("玩家 " + playerId + " 帧 " + frame.getFrameId() + " 位置 x=" + snap.getX() + " y=" + snap.getY());
            }
        }
    }

}
