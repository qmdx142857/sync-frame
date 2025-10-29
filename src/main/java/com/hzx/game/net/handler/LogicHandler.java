package com.hzx.game.net.handler;

import com.hzx.game.net.StateSyncMgr;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import lombok.RequiredArgsConstructor;

@ChannelHandler.Sharable
@RequiredArgsConstructor
public class LogicHandler extends SimpleChannelInboundHandler<msg.MsgProtocol.MoveReq> {

    private final StateSyncMgr syncMgr;

    @Override
    protected void channelRead0(ChannelHandlerContext ctx, msg.MsgProtocol.MoveReq req) throws Exception {
        long pid = req.getPlayerId();
        syncMgr.onMove(pid, req.getDx(), req.getDy());

        System.out.println("【Logic】收到 MoveReq playerId=" + req.getPlayerId());
        // 可以回执给客户端
        ctx.writeAndFlush(msg.MsgProtocol.MoveReq.newBuilder()
                .setPlayerId(pid)
                .setDx(syncMgr.getX(pid))
                .setDy(syncMgr.getY(pid))
                .build());
    }

    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) throws Exception {
        cause.printStackTrace();
        ctx.close();
    }
}
