package com.hzx.game.net.handler;

import com.google.protobuf.Message;
import com.google.protobuf.TextFormat;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;

@ChannelHandler.Sharable
public class ProtobufPrintHandler extends SimpleChannelInboundHandler<Message> {

    @Override
    protected void channelRead0(ChannelHandlerContext ctx, Message msg) throws Exception {
        String text = TextFormat.printer().escapingNonAscii(false).printToString(msg);
        System.out.println("收到消息:" + text);
        ctx.fireChannelRead(msg);
    }

}
