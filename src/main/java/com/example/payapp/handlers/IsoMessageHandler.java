package com.example.payapp.handlers;

import com.example.payapp.service.IsoProcessorService;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import org.springframework.stereotype.Component;

import java.util.concurrent.CompletableFuture;

@Component
@ChannelHandler.Sharable
public class IsoMessageHandler extends ChannelInboundHandlerAdapter {
    private final IsoProcessorService isoProcessorService;
    public IsoMessageHandler(IsoProcessorService isoProcessorService) {
        this.isoProcessorService = isoProcessorService;
    }

    @Override
    public void channelRead(ChannelHandlerContext ctx, Object msg) {

        ByteBuf buffer = (ByteBuf) msg;
        System.out.println("In channelRead: ");

        byte[] requestBytes = new byte[buffer.readableBytes()];
        buffer.readBytes(requestBytes);

        byte[] response = isoProcessorService.process(requestBytes);
        System.out.println("Response length: " + response.length);

        ByteBuf resp = Unpooled.wrappedBuffer(response);
        ctx.writeAndFlush(resp);
    }
}
