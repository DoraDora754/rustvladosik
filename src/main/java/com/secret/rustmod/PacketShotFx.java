package com.secret.rustmod;

import io.netty.buffer.ByteBuf;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

/** Server -> client: visual effects of one shot (tracer, impact). */
public class PacketShotFx implements IMessage {
    public int shooter;
    public int gun;
    public double hx, hy, hz;
    public int kind;      // 0 = air, 1 = block, 2 = entity
    public int stateId;   // block state id for impact particles

    public PacketShotFx() {}

    public PacketShotFx(int shooter, int gun, double hx, double hy, double hz, int kind, int stateId) {
        this.shooter = shooter; this.gun = gun; this.hx = hx; this.hy = hy; this.hz = hz; this.kind = kind; this.stateId = stateId;
    }

    @Override
    public void fromBytes(ByteBuf b) {
        shooter = b.readInt(); gun = b.readByte(); hx = b.readDouble(); hy = b.readDouble(); hz = b.readDouble(); kind = b.readByte(); stateId = b.readInt();
    }

    @Override
    public void toBytes(ByteBuf b) {
        b.writeInt(shooter); b.writeByte(gun); b.writeDouble(hx); b.writeDouble(hy); b.writeDouble(hz); b.writeByte(kind); b.writeInt(stateId);
    }

    public static class Handler implements IMessageHandler<PacketShotFx, IMessage> {
        @Override
        public IMessage onMessage(final PacketShotFx m, MessageContext ctx) {
            RustMod.proxy.handleFx(m);
            return null;
        }
    }
}
