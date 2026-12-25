package bat.cobblemondaycare.nest;

import com.cobblemon.mod.common.net.messages.client.effect.SpawnSnowstormParticlePacket;
import java.util.List;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;

final class NestShinyParticles {
    private static final ResourceLocation AMBIENT = ResourceLocation.fromNamespaceAndPath((String)"cobblemondaycare", (String)"nest_shiny_sparkle");
    private static final ResourceLocation BURST = ResourceLocation.fromNamespaceAndPath((String)"cobblemon", (String)"shine_sparkle2");

    private NestShinyParticles() {
    }

    static void send(ServerLevel serverLevel, Vec3 vec3, boolean bl) {
        var list = serverLevel.getPlayers(serverPlayer -> serverPlayer.distanceToSqr(vec3.x, vec3.y, vec3.z) <= 576.0);
        if (!list.isEmpty()) {
            new SpawnSnowstormParticlePacket(bl ? BURST : AMBIENT, vec3).sendToPlayers(list);
        }
    }
}

