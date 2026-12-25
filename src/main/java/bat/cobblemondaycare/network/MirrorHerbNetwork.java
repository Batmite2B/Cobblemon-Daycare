package bat.cobblemondaycare.network;
import bat.cobblemondaycare.nursery.service.MirrorHerbService;
import net.minecraft.network.chat.Component;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
public final class MirrorHerbNetwork {
    private MirrorHerbNetwork(){}
    public static void register(){
        PayloadTypeRegistry.playC2S().register(MirrorHerbC2SPayload.TYPE,MirrorHerbC2SPayload.STREAM_CODEC);
        ServerPlayNetworking.registerGlobalReceiver(MirrorHerbC2SPayload.TYPE,(payload,context)->context.player().server.execute(()->{
            var player=context.player();
            if(!NurseryNetworking.canUseNursery(player,payload.nurseryPos()))return;
            var result=MirrorHerbService.teach(player.server,player.getUUID(),payload.yardIndex(),payload.parentA(),payload.parentB());
            if(result.success())player.displayClientMessage(Component.literal(result.message()),false);
            NurseryNetworking.openScreen(player,payload.nurseryPos(),result.message(),result.success());
        }));
    }
}
