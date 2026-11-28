package org.hexcasting.addons.acceptance;
import at.petrak.hexcasting.api.HexRegistries;
import at.petrak.hexcasting.api.casting.*;
import at.petrak.hexcasting.api.casting.arithmetic.Arithmetic;
import at.petrak.hexcasting.api.casting.eval.*;
import at.petrak.hexcasting.api.casting.eval.env.StaffCastEnv;
import at.petrak.hexcasting.api.casting.eval.vm.*;
import at.petrak.hexcasting.api.casting.iota.*;
import at.petrak.hexcasting.api.casting.math.*;
import at.petrak.hexcasting.api.utils.TreeList;
import at.petrak.hexcasting.common.lib.hex.HexActions;
import at.petrak.hexcasting.common.msgs.MsgNewSpellPatternS2C;
import net.minecraft.world.item.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import at.petrak.hexcasting.api.HexAPI;
import at.petrak.hexcasting.common.lib.HexItems;
import at.petrak.hexcasting.api.misc.MediaConstants;



import io.netty.buffer.Unpooled;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.*;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.resources.*;
import net.minecraft.server.level.*;
import net.minecraft.world.InteractionHand;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import java.nio.file.*;
import java.util.*;

@Mod("hexkinetics_acceptance")
public final class HexkineticsAcceptance {
 public HexkineticsAcceptance(){NeoForge.EVENT_BUS.addListener((ServerStartedEvent e)->{e.getServer().overworld().setChunkForced(0,0,true);e.getServer().overworld().getChunk(0,0);});NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.tick.ServerTickEvent.Post e)->{if(e.getServer().getTickCount()==10)started(new ServerStartedEvent(e.getServer()));});}
 static void check(boolean b,String m){if(!b)throw new IllegalStateException(m);}
 @SuppressWarnings("unchecked") static Registry<ActionRegistryEntry> actions(){return (Registry<ActionRegistryEntry>)BuiltInRegistries.REGISTRY.getValue(HexRegistries.ACTION.identifier());}
 static HexPattern pattern(String id){var e=actions().getValue(Identifier.fromNamespaceAndPath("hexkinetics",id));check(e!=null,"registered "+id);return e.prototype();}
 static CastingImage image(List<Iota> stack){return new CastingImage(TreeList.from(stack),0,TreeList.empty(),false,false,0,Map.of());}
 static CastingVM run(ServerPlayer p,CastingImage image,List<Iota> program,boolean success){var vm=new CastingVM(image,new StaffCastEnv(p,InteractionHand.MAIN_HAND));var result=vm.queueExecuteAndWrapIotas(program,p.level());check(result.getResolutionType().getSuccess()==success,"VM resolution "+result.getResolutionType()+" program="+program);return vm;}
 static CastingVM cast(ServerPlayer p,List<Iota> stack,HexPattern pattern,boolean success){return run(p,image(stack),List.of(new PatternIota(pattern)),success);}
 static Iota top(CastingVM vm){return vm.getImage().getStack().getLast();}
 static ListIota list(double... values){return new ListIota(Arrays.stream(values).mapToObj(v->(Iota)new DoubleIota(v)).toList());}
 static void numbers(Iota actual,double... expected){check(actual instanceof ListIota,"list result");var a=((ListIota)actual).getList();check(a.size()==expected.length,"list size "+a);for(int i=0;i<expected.length;i++)check(a.get(i).equals(new DoubleIota(expected[i])),"ordered list element "+i);}

 static ItemStack item(String id){return new ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath("hexkinetics",id)));}
 static Vec3Iota pos(int x,int y,int z){return new Vec3Iota(new Vec3(x,y,z));}
 static PatternIota action(net.minecraft.core.Holder<ActionRegistryEntry> h){return new PatternIota(h.value().prototype());}
 static void fund(ServerPlayer p){p.getInventory().clearContent();p.getInventory().setItem(9,new ItemStack(HexItems.CHARGED_AMETHYST.get(),64));}
 static void bullet(ItemStack stack,List<Iota> code){check(HexAPI.instance().findIotaHolder(stack).writeIota(new ListIota(code),false),"native bullet write through base API");}
 static HexPattern great(ServerLevel l,String id){var key=ResourceKey.create(HexRegistries.ACTION,Identifier.fromNamespaceAndPath("hexkinetics",id));var pair=at.petrak.hexcasting.server.ScrungledPatternsSave.open(l).lookupReverse(key);check(pair!=null,"original per-world expose-mind tag");return new HexPattern(pair.getSecond().canonicalStartDir(),pair.getFirst());}
 static void saveItem(Path dir,String name,ItemStack stack,ServerLevel l)throws Exception {NbtIo.writeCompressed((CompoundTag)ItemStack.CODEC.encodeStart(RegistryOps.create(NbtOps.INSTANCE,l.registryAccess()),stack).getOrThrow(),dir.resolve(name));}
 static ItemStack loadItem(Path dir,String name,ServerLevel l)throws Exception {return ItemStack.CODEC.parse(RegistryOps.create(NbtOps.INSTANCE,l.registryAccess()),NbtIo.readCompressed(dir.resolve(name),NbtAccounter.unlimitedHeap())).getOrThrow();}
 void integration(ServerPlayer p,ServerLevel l)throws Exception {fund(p);var gun=new ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.parse("hex_machina:hex_gun")));var bullet=new ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.parse("hex_machina:amethyst_bullet")));var focus=new ItemStack(HexItems.FOCUS.get());var program=List.<Iota>of(action(HexActions.ESCAPE),new ListIota(List.of(pos(0,0,0),pos(2,0,0))),new PatternIota(pattern("get_vec_from/const")),action(HexActions.WRITE));check(HexAPI.instance().findIotaHolder(bullet).writeIota(new ListIota(program),false),"cross-addon native bullet accepts registered kinetics program");var slots=new ArrayList<ItemStack>(Collections.nCopies(6,ItemStack.EMPTY));slots.set(0,bullet);com.hakimen.hex_machina.common.items.GunData.bullets(gun,slots);p.setItemInHand(InteractionHand.MAIN_HAND,gun);p.setItemInHand(InteractionHand.OFF_HAND,focus);gun.getItem().use(l,p,InteractionHand.MAIN_HAND);var result=HexAPI.instance().findIotaHolder(focus).readIota();check(result instanceof ListIota&&((ListIota)result).getList().size()==2,"actual HexMachina gun casts HexKinetics path action into focus");}
 void remaining(ServerPlayer p,ServerLevel l,Path dir)throws Exception {
 fund(p);var path=new ListIota(List.of(pos(0,0,0),pos(2,0,0)));var points=top(cast(p,List.of(path),pattern("get_vec_from/const"),true));check(points instanceof ListIota&&((ListIota)points).getList().size()==2,"registered path interpolation endpoints safe");
 var pig=EntityTypes.PIG.create(l,EntitySpawnReason.COMMAND);pig.setNoAi(true);pig.setNoGravity(true);pig.setPos(7.2,82,5.2);l.addFreshEntity(pig);
 cast(p,List.of(new EntityIota(pig),new DoubleIota(50)),pattern("lesser_teleport/spell"),true);check(Math.abs(pig.getX()-7.5)<0.001&&Math.abs(pig.getZ()-5.5)<0.001,"actual lesser fractional teleport");
 cast(p,List.of(new EntityIota(pig),pos(1,0,0)),pattern("rotate/spell"),true);check(pig.getLookAngle().x>0.99,"actual entity look rotation");pig.setDeltaMovement(new Vec3(0,0,2));cast(p,List.of(new EntityIota(pig),pos(1,0,0)),pattern("rotate_two/spell"),true);check(pig.getDeltaMovement().x>1.9&&Math.abs(pig.getDeltaMovement().z)<0.001,"actual momentum rotation");
 var pos=new BlockPos(9,82,9);l.setBlockAndUpdate(pos,Blocks.PISTON.defaultBlockState());cast(p,List.of(new Vec3Iota(Vec3.atCenterOf(pos)),pos(1,0,0)),pattern("rotate_block/spell"),true);check(l.getBlockState(pos).getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.FACING)==net.minecraft.core.Direction.EAST,"actual block-facing rotation");
 l.setBlockAndUpdate(new BlockPos(10,85,5),Blocks.STONE.defaultBlockState());var hit=top(cast(p,List.of(new Vec3Iota(new Vec3(6.5,85.5,5.5)),pos(1,0,0)),pattern("pixel/raycast"),true));check(hit instanceof Vec3Iota&&Math.abs(((Vec3Iota)hit).getVec3().x-10)<0.001,"actual precise block raycast");
 for(var item:List.of(Items.ARROW,Items.TIPPED_ARROW,Items.SPECTRAL_ARROW,Items.ENDER_PEARL,Items.EGG,Items.TRIDENT,Items.ENDER_EYE,Items.FIRE_CHARGE)){fund(p);p.setItemInHand(InteractionHand.OFF_HAND,new ItemStack(item,2));int before=l.getEntitiesOfClass(Entity.class,new net.minecraft.world.phys.AABB(3,80,3,15,90,15)).size();cast(p,List.of(pos(12,86,12)),pattern("projectile/spell"),true);check(p.getOffhandItem().getCount()==1&&l.getEntitiesOfClass(Entity.class,new net.minecraft.world.phys.AABB(3,80,3,15,90,15)).size()==before+1,"actual projectile variant "+item);}
 Files.writeString(dir.resolve("persist-pig.txt"),pig.getUUID().toString());Files.writeString(dir.resolve("persist-block.txt"),"9,82,9");
 }
 void restored(ServerPlayer p,ServerLevel l,Path dir)throws Exception {var entity=l.getEntity(UUID.fromString(Files.readString(dir.resolve("persist-pig.txt"))));check(entity!=null&&entity.isNoGravity(),"original persistent entity state survives separate JVM");check(l.getBlockState(new BlockPos(9,82,9)).getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.FACING)==net.minecraft.core.Direction.EAST,"actual block rotation persists separate JVM");check(net.sonunte.hexkinetics.api.config.HexKineticsConfig.getServer().isTranslocationAllowed(Identifier.parse("minecraft:stone"))&&!net.sonunte.hexkinetics.api.config.HexKineticsConfig.getServer().isTranslocationAllowed(Identifier.parse("minecraft:barrier")),"synced translocation deny config restores from disk");}
 void consequential(ServerPlayer p,ServerLevel l)throws Exception {
 var adv=l.getServer().getAdvancements().get(Identifier.fromNamespaceAndPath("hexcasting","enlightenment"));for(var c:adv.value().criteria().keySet())p.getAdvancements().award(adv,c);fund(p);
 var pig=EntityTypes.PIG.create(l,EntitySpawnReason.COMMAND);pig.setNoAi(true);pig.setPos(7,81,5);l.addFreshEntity(pig);pig.setDeltaMovement(Vec3.ZERO);
 cast(p,List.of(new EntityIota(pig),new DoubleIota(2),pos(1,0,0)),great(l,"fast/spell"),true);
 for(int i=0;i<5;i++)net.sonunte.hexkinetics.common.casting.actions.great_spells.OpAcceleration.tickAcceleratedEntities();check(pig.getDeltaMovement().equals(Vec3.ZERO),"acceleration waits first five ticks");
 net.sonunte.hexkinetics.common.casting.actions.great_spells.OpAcceleration.tickAcceleratedEntities();check(pig.getDeltaMovement().equals(new Vec3(1,0,0)),"sixth tick applies actual acceleration");
 for(int i=0;i<20;i++)net.sonunte.hexkinetics.common.casting.actions.great_spells.OpAcceleration.tickAcceleratedEntities();check(pig.getDeltaMovement().equals(new Vec3(2,0,0)),"two pulses then expiration");
 pig.setDeltaMovement(Vec3.ZERO);cast(p,List.of(new EntityIota(pig),new DoubleIota(0),pos(1,0,0)),great(l,"fast/spell"),true);for(int i=0;i<8;i++)net.sonunte.hexkinetics.common.casting.actions.great_spells.OpAcceleration.tickAcceleratedEntities();check(pig.getDeltaMovement().equals(Vec3.ZERO),"expired entry accepts zero-duration boundary without pulse");
 var source=new BlockPos(8,81,8);var dest=source.east();var move=great(l,"move_block/spell");
 l.setBlockAndUpdate(source,Blocks.STONE.defaultBlockState());l.setBlockAndUpdate(dest,Blocks.AIR.defaultBlockState());fund(p);cast(p,List.of(new Vec3Iota(Vec3.atCenterOf(source)),pos(1,0,0)),move,true);check(l.getBlockState(source).isAir()&&l.getBlockState(dest).is(Blocks.STONE),"actual translocation stone into air");
 var deny=new java.util.concurrent.atomic.AtomicBoolean(true);var seen=new java.util.concurrent.atomic.AtomicInteger();java.util.function.Consumer<net.neoforged.neoforge.event.level.block.BreakBlockEvent> handler=e->{if(e.getPos().equals(source)||e.getPos().equals(dest)){seen.incrementAndGet();if(deny.get())e.setCanceled(true);}};NeoForge.EVENT_BUS.addListener(handler);
 try{l.setBlockAndUpdate(source,Blocks.STONE.defaultBlockState());l.setBlockAndUpdate(dest,Blocks.AIR.defaultBlockState());fund(p);cast(p,List.of(new Vec3Iota(Vec3.atCenterOf(source)),pos(1,0,0)),move,true);check(seen.get()>0&&l.getBlockState(source).is(Blocks.STONE)&&l.getBlockState(dest).isAir(),"real cancellation event denies translocation");deny.set(false);
 l.setBlockAndUpdate(source,Blocks.BARRIER.defaultBlockState());fund(p);cast(p,List.of(new Vec3Iota(Vec3.atCenterOf(source)),pos(1,0,0)),move,true);check(l.getBlockState(source).is(Blocks.BARRIER)&&l.getBlockState(dest).isAir(),"configured protected barrier denied");
 l.setBlockAndUpdate(source,Blocks.CHEST.defaultBlockState());fund(p);cast(p,List.of(new Vec3Iota(Vec3.atCenterOf(source)),pos(1,0,0)),move,true);check(l.getBlockState(source).is(Blocks.CHEST)&&l.getBlockState(dest).isAir(),"original moveTileEntities false prevents chest movement");
 }finally{NeoForge.EVENT_BUS.unregister(handler);}
 var config=FMLPaths.GAMEDIR.get().resolve("config/hexkinetics-server.toml");check(Files.walk(FMLPaths.GAMEDIR.get()).anyMatch(f->f.getFileName().toString().contains("hexkinetics")&&f.toString().endsWith(".toml")),"native config serialized");
 }
 void started(ServerStartedEvent event){var dir=FMLPaths.GAMEDIR.get();try{var l=event.getServer().overworld();var p=new ServerPlayer(event.getServer(),l,new com.mojang.authlib.GameProfile(UUID.fromString("1b34f340-c537-4f3e-ab21-1c7f109afcd2"),"KineticsFixture"),ClientInformation.createDefault());p.connection=FakePlayerFactory.getMinecraft(l).connection;p.connection.markClientLoaded();p.setPos(5,81,5);l.addNewPlayer(p);fund(p);
 if(dir.getFileName().toString().contains("integration")){integration(p,l);}else if(dir.getFileName().toString().contains("remaining")){if(Files.exists(dir.resolve("persist-pig.txt")))restored(p,l,dir);else remaining(p,l,dir);}else if(dir.getFileName().toString().contains("next")){consequential(p,l);}else{
check(top(cast(p,List.of(new DoubleIota(2.6)),pattern("round/const"),true)).equals(new DoubleIota(3)),"actual registered scalar rounding");
 check(top(cast(p,List.of(new Vec3Iota(new Vec3(2,3,4)),new Vec3Iota(new Vec3(5,6,7))),pattern("hadamard/const"),true)).equals(new Vec3Iota(new Vec3(10,18,28))),"actual hadamard vector operation");
 var pig=EntityTypes.PIG.create(l,EntitySpawnReason.COMMAND);pig.setPos(7,81,5);pig.setNoAi(true);l.addFreshEntity(pig);
 check(top(cast(p,List.of(new EntityIota(pig)),pattern("get_vehicle/const"),true)) instanceof NullIota,"vehicle null query");
 var z=great(l,"zero_g/spell");cast(p,List.of(new EntityIota(pig),new DoubleIota(1)),z,true);check(!pig.isNoGravity(),"funded unenlightened great spell does not apply zero gravity");
 var adv=l.getServer().getAdvancements().get(Identifier.fromNamespaceAndPath("hexcasting","enlightenment"));for(var c:adv.value().criteria().keySet())p.getAdvancements().award(adv,c);
 cast(p,List.of(new EntityIota(pig),new DoubleIota(1)),z,true);check(pig.isNoGravity(),"real enlightened great spell applies zero gravity");for(int i=0;i<22;i++)net.sonunte.hexkinetics.common.casting.actions.great_spells.OpZeroG.tickZeroGEntities();check(!pig.isNoGravity(),"zero gravity expires through actual tick handler");
 fund(p);p.setItemInHand(InteractionHand.OFF_HAND,new ItemStack(Items.SNOWBALL,2));cast(p,List.of(pos(8,83,5)),pattern("projectile/spell"),true);check(p.getOffhandItem().getCount()==1,"projectile consumes actual operative item");check(l.getEntitiesOfClass(net.minecraft.world.entity.projectile.throwableitemprojectile.Snowball.class,new net.minecraft.world.phys.AABB(7,82,4,9,84,6)).stream().anyMatch(e->p.equals(e.getOwner())),"native projectile spawn and owner");
 }
Files.writeString(dir.resolve("acceptance-result.txt"),"PASS "+Files.readString(dir.resolve("expected-token.txt")));org.slf4j.LoggerFactory.getLogger("HexkineticsAcceptance").info("HEXKINETICS ACCEPTANCE PASS");}catch(Throwable t){org.slf4j.LoggerFactory.getLogger("HexkineticsAcceptance").error("HEXKINETICS ACCEPTANCE FAIL",t);try{Files.writeString(dir.resolve("acceptance-result.txt"),"FAIL "+t);}catch(Exception ignored){}}finally{event.getServer().halt(false);}}
}
