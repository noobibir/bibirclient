package net.bibirclient.socks5;

import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import io.netty.util.ReferenceCountUtil;

import java.net.InetSocketAddress;

public class Socks5Handler extends ChannelInboundHandlerAdapter {
    private int stage = 0;

    @Override
    public void channelActive(ChannelHandlerContext ctx) throws Exception {
        if (stage == 0) {
            ByteBuf buf = ctx.alloc().buffer();

            buf.writeByte(0x05);
            int[] authProtocols = {0x00, 0x02};
            buf.writeByte(authProtocols.length);
            for (int i = 0; i < authProtocols.length; i++) {
                buf.writeByte(authProtocols[i]);
            }

            System.out.println("wrote handshake");

            ctx.writeAndFlush(buf);
        }

        ctx.fireChannelActive();
    }

    @Override
    public void channelRead(ChannelHandlerContext ctx, Object msg) throws Exception {
        ByteBuf in = (ByteBuf) msg;

        try {
            if (stage == 0) {
                if (in.readableBytes() < 2) {
                    return;
                }

                byte version = in.readByte();
                byte method = in.readByte();
                System.out.println(version + " " + method);

                switch (method) {
                    case (byte) 0xFF:
                        ctx.close();
                        return;
                    case 0x02:
                        stage = 1;
                        ByteBuf buf = ctx.alloc().buffer();

                        buf.writeByte(0x01);
                        buf.writeByte(Socks5Globals.user.length());
                        buf.writeBytes(Socks5Globals.user.getBytes());
                        buf.writeByte(Socks5Globals.pass.length());
                        buf.writeBytes(Socks5Globals.pass.getBytes());

                        ctx.writeAndFlush(buf);
                        System.out.println("auth");
                        return;
                    default:
                        stage = 2;
                }
            }

            if (stage == 1) {
                if (in.readableBytes() < 2) {
                    return;
                }

                byte version = in.readByte();
                byte resp = in.readByte();
                if (resp != 0) {
                    System.out.println("auth fucked up");
                    ctx.close();
                    return;
                }
                stage = 2;
            }

            if (stage == 2) {
                InetSocketAddress target = ctx.channel().attr(Socks5Interceptor.TARGET).get();
                ByteBuf buf = ctx.alloc().buffer();

                buf.writeByte(0x05);
                buf.writeByte(0x01);
                buf.writeByte(0x00);
                byte[] host = target.getHostString().getBytes();
                buf.writeByte(0x03); // domain mode
                buf.writeByte(host.length);
                buf.writeBytes(host);
                buf.writeShort(target.getPort());

                ctx.writeAndFlush(buf);
                stage = 3;
            }

            if (stage == 3) {
                if (in.readableBytes() < 5) {
                    return;
                }

                byte version = in.readByte();
                byte resp = in.readByte();
                if (resp != 0) {
                    ctx.close();
                    System.out.println("fuck");
                    return;
                }

                in.readByte();

                byte type = in.readByte();

                switch (type) {
                    case 0x01:
                        if (in.readableBytes() < 6) {
                            return;
                        }
                        in.skipBytes(4);
                        break;
                    case 0x03:
                        if (in.readableBytes() < 1) {
                            return;
                        }
                        int len = in.readByte();
                        in.skipBytes(len + 2);
                        break;
                }
                in.skipBytes(2);

                ByteBuf forward = null;
                if (in.isReadable()) {
                    forward = in.readBytes(in.readableBytes());
                }

                ctx.pipeline().remove(this);
                System.out.println("connection is ok");
                ctx.channel().attr(Socks5Interceptor.CONN_FINISHED).set(true);
                stage = -1;

                if (forward != null) {
                    ctx.fireChannelRead(forward);
                }
            }
        } finally {
            ReferenceCountUtil.release(msg);
        }
    }
}
