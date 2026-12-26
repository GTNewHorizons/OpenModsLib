package openmods.network.rpc;

import io.netty.channel.ChannelHandler.Sharable;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;

@Sharable
public class RpcCallInboundHandler extends SimpleChannelInboundHandler<RpcCall> {

    @Override
    protected void channelRead0(ChannelHandlerContext ctx, RpcCall msg) throws Exception {
        Object target = msg.target.getTarget();
        if (!msg.method.getDeclaringClass().isInstance(target)) {
            return;
        }
        msg.method.invoke(target, msg.args);
        msg.target.afterCall();
    }

}
