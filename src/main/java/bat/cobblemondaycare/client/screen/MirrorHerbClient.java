package bat.cobblemondaycare.client.screen;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import bat.cobblemondaycare.network.*;
public final class MirrorHerbClient {
    private MirrorHerbClient(){}
    private static boolean eligible(DaycareYardPayload y) {
        return y!=null && y.unlocked() && y.parentA()!=null && y.parentB()!=null
           && !"BREEDING".equals(y.visualState()) && !"PAUSED_NO_SPACE".equals(y.visualState())
           && ("cobblemon:mirror_herb".equals(y.parentA().heldItemId()) || "cobblemon:mirror_herb".equals(y.parentB().heldItemId()));
    }
    public static boolean visible(DaycareYardPayload y) {return eligible(y) && ClientPlayNetworking.canSend(MirrorHerbC2SPayload.TYPE);}
    private static DaycareYardPayload selected(OpenDaycareScreenS2CPayload p) {
        if(p==null)return null;
        return p.yards().stream().filter(y->y.yardIndex()==p.selectedYardIndex()).findFirst().orElse(null);
    }
    public static boolean bindingChanged(OpenDaycareScreenS2CPayload old,OpenDaycareScreenS2CPayload next) {
        var a=selected(old);var b=selected(next);boolean av=eligible(a), bv=eligible(b);
        return av!=bv || (av && (!a.parentA().pokemonId().equals(b.parentA().pokemonId()) || !a.parentB().pokemonId().equals(b.parentB().pokemonId())));
    }
    public static Runnable action(OpenDaycareScreenS2CPayload p,DaycareYardPayload y) {
        var payload=new MirrorHerbC2SPayload(p.nurseryPos(),y.yardIndex(),y.parentA().pokemonId(),y.parentB().pokemonId());
        return ()->ClientPlayNetworking.send(payload);
    }
    static NurseryPcLayout.ButtonArt buttonArt(String key){
        return "mirror_herb".equals(key)?NurseryPcLayout.ButtonArt.HELP:NurseryPcLayout.ButtonArt.DOCK;
    }
}
