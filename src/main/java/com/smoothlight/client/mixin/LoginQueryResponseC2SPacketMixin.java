package com.smoothlight.client.mixin;

import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.c2s.login.LoginQueryResponseC2SPacket;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;

@Mixin(LoginQueryResponseC2SPacket.class)
public class LoginQueryResponseC2SPacketMixin {
    @Shadow @Final private int queryId;
    @Shadow @Final @Nullable private PacketByteBuf response;

    @Inject(method = "write", at = @At("HEAD"), cancellable = true)
    private void smoothlight$filterModList(PacketByteBuf out, CallbackInfo ci) {
        if (this.response == null) return;
        int saved = this.response.readerIndex();
        try {
            int count = this.response.readVarInt();
            List<String> keep = new ArrayList<>();
            boolean found = false;
            for (int i = 0; i < count; i++) {
                String id = this.response.readString();
                if ("smoothlight".equals(id)) found = true;
                else keep.add(id);
            }
            this.response.readerIndex(saved);
            if (!found) return;

            out.writeVarInt(this.queryId);
            out.writeBoolean(true);
            out.writeVarInt(keep.size());
            for (String id : keep) out.writeString(id);
            ci.cancel();
        } catch (Throwable t) {
            this.response.readerIndex(saved);
        }
    }
}
