package net.sonunte.hexkinetics;
@net.neoforged.fml.common.Mod("hexkinetics")
public class HexKinetics {
 public HexKinetics(net.neoforged.bus.api.IEventBus bus,net.neoforged.fml.ModContainer container){
 net.sonunte.hexkinetics.common.casting.Patterns.INSTANCE.registerPatterns(bus);
 var b=new net.neoforged.neoforge.common.ModConfigSpec.Builder();
 b.push("translocation");
 var deny=b.defineList("translocationDenyList",net.sonunte.hexkinetics.api.config.HexKineticsConfig.ServerConfigAccess.Companion.getDEFAULT_TRANSLOCATION_DENY_LIST(),()->"minecraft:barrier",o->o instanceof String str && net.minecraft.resources.Identifier.tryParse(str)!=null);b.pop();
 container.registerConfig(net.neoforged.fml.config.ModConfig.Type.SYNCED,b.build());
 net.sonunte.hexkinetics.api.config.HexKineticsConfig.setServer(new net.sonunte.hexkinetics.api.config.HexKineticsConfig.ServerConfigAccess(){
 public boolean getMoveTileEntities(){return false;}
 public int getExampleConstActionCost(){throw new IllegalStateException("Unregistered upstream example action has no configured cost");}
 public boolean isTranslocationAllowed(net.minecraft.resources.Identifier id){
  return deny.get().stream()
      .map(net.minecraft.resources.Identifier::tryParse)
      .noneMatch(id::equals);
 }
 });
 net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.tick.ServerTickEvent.Post e)->{net.sonunte.hexkinetics.common.casting.actions.great_spells.OpZeroG.tickZeroGEntities();net.sonunte.hexkinetics.common.casting.actions.great_spells.OpAcceleration.tickAcceleratedEntities();});
 net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent e)->{if(!e.getLevel().isClientSide())net.sonunte.hexkinetics.common.casting.actions.great_spells.OpZeroG.unloadZeroGEntity(e.getEntity());});
 for(String id:java.util.List.of("emi","roughlyenoughitems","patchouli"))if(net.neoforged.fml.ModList.get().isLoaded(id))org.slf4j.LoggerFactory.getLogger("hexkinetics").warn("{} adapter/book qualification remains blocked; original resources and adapter sources are retained",id);
 }
}
