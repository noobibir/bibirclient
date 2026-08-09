package net.bibirclient.socks5;

import io.netty.channel.ChannelDuplexHandler;
import io.netty.channel.ChannelFutureListener;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelPromise;
import io.netty.util.AttributeKey;

import java.net.InetSocketAddress;
import java.net.SocketAddress;

public class Socks5Interceptor extends ChannelDuplexHandler {
    public static final AttributeKey<InetSocketAddress> TARGET = AttributeKey.valueOf("socks_target");
    public static final AttributeKey<Boolean> CONN_FINISHED = AttributeKey.valueOf("conn_finished");

    @Override
    public void connect(ChannelHandlerContext ctx, SocketAddress remoteAddress, SocketAddress localAddress, ChannelPromise promise) throws Exception {
        ctx.channel().attr(TARGET).set((InetSocketAddress) remoteAddress);
        ctx.channel().attr(CONN_FINISHED).set(false);
        System.out.println("Connected to " + remoteAddress);

        SocketAddress proxy = new InetSocketAddress(Socks5Globals.ip, Socks5Globals.port);
        ChannelPromise proxyPromise = ctx.newPromise();
        proxyPromise.addListener((ChannelFutureListener) f -> {
            if (f.isSuccess()) {
                promise.trySuccess();
            } else if (!promise.isDone()) {
                promise.tryFailure(f.cause());
            }
        });
        ctx.connect(proxy, localAddress, proxyPromise);
    }
}
