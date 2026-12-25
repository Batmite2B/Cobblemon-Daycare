package bat.cobblemondaycare.network;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import java.util.UUID;
public record MirrorHerbC2SPayload(BlockPos nurseryPos,int yardIndex,UUID parentA,UUID parentB) implements CustomPacketPayload {
    public static final Type<MirrorHerbC2SPayload> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath("cobblemondaycare","mirror_herb_c2s"));
    public static final StreamCodec<RegistryFriendlyByteBuf,MirrorHerbC2SPayload> STREAM_CODEC=StreamCodec.of(
       (buf,p)->{buf.writeBlockPos(p.nurseryPos());buf.writeVarInt(p.yardIndex());buf.writeUUID(p.parentA());buf.writeUUID(p.parentB());},
       buf->new MirrorHerbC2SPayload(buf.readBlockPos(),buf.readVarInt(),buf.readUUID(),buf.readUUID()));
    @Override public Type<? extends CustomPacketPayload> type(){return TYPE;}
}
