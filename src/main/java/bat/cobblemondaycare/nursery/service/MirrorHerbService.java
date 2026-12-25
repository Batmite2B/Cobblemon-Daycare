package bat.cobblemondaycare.nursery.service;
import bat.cobblemondaycare.nursery.model.*;
import bat.cobblemondaycare.nursery.storage.NurserySavedData;
import com.cobblemon.mod.common.pokemon.Pokemon;
import com.cobblemon.mod.common.api.moves.MoveTemplate;
import net.minecraft.server.MinecraftServer;
import java.util.UUID;

public final class MirrorHerbService {
    private MirrorHerbService() {}
    public record Result(boolean success, String message) {}
    private static final String HERB = "cobblemon:mirror_herb";
    private static Result fail(String message) {return new Result(false, message);}
    private static boolean herb(BreedingItemSnapshot item) {return item != null && !item.isEmpty() && HERB.equals(item.itemId());}
    public static Result teach(MinecraftServer server, UUID owner, int index, UUID expectedA, UUID expectedB) {
        NurserySavedData data=NurserySavedData.find(server);
        NurseryPlayerState state=data==null?null:data.find(owner).orElse(null);
        if(state==null || index<0 || index>=state.unlockedYardSlots() || index!=state.selectedYardIndex())
            return fail("Select an unlocked habitat first.");
        NurseryYardRecord yard=state.findYard(index).orElse(null);
        if(yard==null || !yard.hasPair()) return fail("Place two Pokemon in the habitat.");
        if(yard.active() || yard.pausedForEggSpace()) return fail("Stop breeding before teaching an Egg Move.");
        ParentSnapshot a=yard.parentA(), b=yard.parentB();
        if(!a.originalPokemonId().equals(expectedA) || !b.originalPokemonId().equals(expectedB) || expectedA.equals(expectedB))
            return fail("The Pokemon changed. Try again.");
        boolean ha=herb(yard.itemA()), hb=herb(yard.itemB());
        if(ha==hb)return fail("Give a Mirror Herb to only the Pokemon that should learn.");
        ParentSnapshot recipient=ha?a:b, donor=ha?b:a;
        Pokemon receiver=new Pokemon().loadFromNBT(server.registryAccess(),recipient.pokemonData().copy());
        Pokemon teacher=new Pokemon().loadFromNBT(server.registryAccess(),donor.pokemonData().copy());
        if(!receiver.getUuid().equals(recipient.originalPokemonId()) || !teacher.getUuid().equals(donor.originalPokemonId())
           || !herb(BreedingItemSnapshot.fromStack(receiver.heldItem()))) return fail("Could not verify the Pokemon or Mirror Herb.");
        if(receiver.getMoveSet().getMoves().size()>=4)return fail("Leave an empty move slot in the Pokemon's summary.");
        for(var donorMove:teacher.getMoveSet().getMoves()){
            MoveTemplate template=donorMove.getTemplate();
            if(!receiver.getForm().getMoves().getEggMoves().contains(template)
              || receiver.getMoveSet().getMoves().stream().anyMatch(m->m.getTemplate().equals(template))
              || receiver.getAllAccessibleMoves().contains(template))continue;
            if(!receiver.getMoveSet().add(template.create()))return fail("Could not add the move.");
            ParentSnapshot next=ParentSnapshot.fromPokemon(server.registryAccess(),receiver);
            NurseryYardRecord updated=new NurseryYardRecord(yard.yardIndex(),ha?next:a,ha?b:next,
               yard.itemA(),yard.itemB(),yard.active(),yard.pausedForEggSpace(),yard.cycleStartedAtEpochMs(),
               yard.cycleReadyAtEpochMs(),yard.cycleSeed(),yard.completedCycles(),yard.eggs());
            data.put(state.upsertYard(updated));
            return new Result(true,receiver.getSpecies().getName()+" learned "+template.getDisplayName().getString()+"!");
        }
        return fail("No new compatible Egg Move among the donor's active moves.");
    }
}
