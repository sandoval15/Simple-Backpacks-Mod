package net.anzhi.simplebackpacks.network;

import net.anzhi.simplebackpacks.item.BackpackItem;
import net.anzhi.simplebackpacks.menu.BackpackMenu;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;
import top.theillusivec4.curios.api.CuriosApi;

import java.util.function.Supplier;

/** Sent by the client when the "open backpack" key is pressed: opens the backpack worn on the back. */
public record OpenBackpackPacket() {
    public void encode(FriendlyByteBuf buf) {
    }

    public static OpenBackpackPacket decode(FriendlyByteBuf buf) {
        return new OpenBackpackPacket();
    }

    public void handle(Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(() -> {
            ServerPlayer player = context.get().getSender();
            if (player == null) {
                return;
            }
            CuriosApi.getCuriosInventory(player).resolve()
                    .flatMap(curios -> curios.findFirstCurio(stack -> stack.getItem() instanceof BackpackItem))
                    .ifPresent(result -> ((BackpackItem) result.stack().getItem())
                            .openMenu(player, result.stack(), BackpackMenu.Source.BACK));
        });
        context.get().setPacketHandled(true);
    }
}
