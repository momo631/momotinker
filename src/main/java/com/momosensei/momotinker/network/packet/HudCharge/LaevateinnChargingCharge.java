package com.momosensei.momotinker.network.packet.HudCharge;

import com.momosensei.momotinker.gui.hudhelder.LaevateinnDrawTime;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;


public class LaevateinnChargingCharge {
    private float charging;
    private boolean charging_usage;
    public LaevateinnChargingCharge(float charging, boolean charging_usage) {
        this.charging = charging;
        this.charging_usage = charging_usage;
    }

    public LaevateinnChargingCharge(FriendlyByteBuf buf) {
        this.charging = buf.readFloat();
        this.charging_usage = buf.readBoolean();
    }

    public static void toByte(LaevateinnChargingCharge packet, FriendlyByteBuf buf) {
        buf.writeFloat(packet.charging);
        buf.writeBoolean(packet.charging_usage);
    }

    public static LaevateinnChargingCharge decode(FriendlyByteBuf buf) {
        return new LaevateinnChargingCharge(buf.readFloat(), buf.readBoolean());
    }

    public static void handle(LaevateinnChargingCharge packet, Supplier<NetworkEvent.Context> supplier) {
        supplier.get().enqueueWork(() -> {
            LaevateinnDrawTime.setChargingPercentage(packet.charging);
            LaevateinnDrawTime.setChargingUsageBoolean(packet.charging_usage);
        });
        supplier.get().setPacketHandled(true);
    }
}
