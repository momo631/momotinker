package com.momosensei.momotinker.network.packet.HudCharge;

import com.momosensei.momotinker.gui.hudhelder.LaevateinnDrawTime;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;


public class LaevateinnStageCharge {
    private float stage;
    public LaevateinnStageCharge(float stage) {;
        this.stage =stage;
    }
    public LaevateinnStageCharge(FriendlyByteBuf buf){
        this.stage =buf.readFloat();
    }

    public static void toByte(LaevateinnStageCharge packet, FriendlyByteBuf buf) {
        buf.writeFloat(packet.stage);
    }

    public static LaevateinnStageCharge decode(FriendlyByteBuf buf) {
        return new LaevateinnStageCharge(buf.readFloat());
    }

    public static void handle(LaevateinnStageCharge packet, Supplier<NetworkEvent.Context> supplier) {
        supplier.get().enqueueWork(() -> {
            LaevateinnDrawTime.setStagePercentage(packet.stage);
        });
        supplier.get().setPacketHandled(true);
    }
}
