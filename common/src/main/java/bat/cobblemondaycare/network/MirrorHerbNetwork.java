package bat.cobblemondaycare.network;
import bat.cobblemondaycare.nursery.service.MirrorHerbService;
import net.minecraft.network.chat.Component;
public final class MirrorHerbNetwork {
    private MirrorHerbNetwork(){}
    public static void register(){
        PlatformNetwork.c2s(MirrorHerbC2SPayload.TYPE,MirrorHerbC2SPayload.STREAM_CODEC);
        PlatformNetwork.receiveServer(MirrorHerbC2SPayload.TYPE,(payload,player)->player.server.execute(()->{
            if(!NurseryNetworking.canUseNursery(player,payload.nurseryPos()))return;
            var result=MirrorHerbService.teach(player.server,player.getUUID(),payload.yardIndex(),payload.parentA(),payload.parentB());
            if(result.success())player.displayClientMessage(Component.literal(result.message()),false);
            NurseryNetworking.openScreen(player,payload.nurseryPos(),result.message(),result.success());
        }));
    }
}
