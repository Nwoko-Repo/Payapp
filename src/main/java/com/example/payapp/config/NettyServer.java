package com.example.payapp.config;

import com.example.payapp.handlers.IsoMessageHandler;
import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import io.netty.handler.codec.LengthFieldBasedFrameDecoder;
import io.netty.handler.codec.LengthFieldPrepender;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

@Component
public class NettyServer {
    private final IsoMessageHandler messageHandler;
    @Value("${server.port}")
    private int serverPort;

    public NettyServer(IsoMessageHandler messageHandler) {
        this.messageHandler = messageHandler;
    }

    @PostConstruct
    public void start() throws InterruptedException {

        EventLoopGroup boss = new NioEventLoopGroup();
        EventLoopGroup worker = new NioEventLoopGroup();

        ServerBootstrap bootstrap = new ServerBootstrap();

        bootstrap.group(boss, worker)
                .channel(NioServerSocketChannel.class)
                .childHandler(new ChannelInitializer<SocketChannel>() {
                    @Override
                    protected void initChannel(SocketChannel ch) {
                        ch.pipeline()
                                .addLast(new LengthFieldBasedFrameDecoder(
                                        2048,  // max frame length
                                        0,     // length field offset
                                        2,     // length field size (2 bytes)
                                        0,     // length adjustment
                                        2      // strip header
                                ))
                                .addLast(new LengthFieldPrepender(2))
                                .addLast(messageHandler);
                    }
                });

        bootstrap.bind(serverPort).sync().addListener(future -> {
            if (future.isSuccess()) {
                System.out.println("Server started on port 4001");
            } else {
                System.err.println("Oops! Failed to start.");
                future.cause().printStackTrace();
            }
        }).sync();

    }


}
