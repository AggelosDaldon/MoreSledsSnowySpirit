#!/usr/bin/env python3
"""Offline Java 17 production-SRG build using compile-only API contracts.
No Minecraft, Forge, Moonlight or Snowy Spirit classes or textures packaged."""
from pathlib import Path
import tempfile, subprocess, shutil, zipfile, json
ROOT=Path(__file__).resolve().parent
S={
"net.minecraftforge.api.distmarker.Dist":"public enum Dist { CLIENT, DEDICATED_SERVER }",
"net.minecraftforge.eventbus.api.SubscribeEvent":"import java.lang.annotation.*; @Retention(RetentionPolicy.RUNTIME) @Target(ElementType.METHOD) public @interface SubscribeEvent {}",
"net.minecraftforge.eventbus.api.IEventBus":"public interface IEventBus { <T> void addListener(java.util.function.Consumer<T> listener); }",
"net.minecraftforge.fml.common.Mod":'''import java.lang.annotation.*; @Retention(RetentionPolicy.RUNTIME) @Target(ElementType.TYPE) public @interface Mod { String value(); @Retention(RetentionPolicy.RUNTIME) @Target(ElementType.TYPE) @interface EventBusSubscriber {String modid(); Bus bus(); net.minecraftforge.api.distmarker.Dist[] value(); enum Bus {FORGE,MOD} } }''',
"net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext":"import net.minecraftforge.eventbus.api.IEventBus; public class FMLJavaModLoadingContext { public static FMLJavaModLoadingContext get(){return null;} public IEventBus getModEventBus(){return null;} }",
"net.minecraftforge.registries.IForgeRegistry":"import net.minecraft.resources.ResourceLocation; public interface IForgeRegistry<V>{V getValue(ResourceLocation name);}",
"net.minecraftforge.registries.ForgeRegistries":"import net.minecraft.world.item.Item; import net.minecraft.world.entity.EntityType; import net.minecraft.world.level.block.Block; public class ForgeRegistries {public static IForgeRegistry<Item> ITEMS;public static IForgeRegistry<EntityType<?>> ENTITY_TYPES;public static IForgeRegistry<Block> BLOCKS;}",
"net.minecraftforge.registries.DeferredRegister":"import java.util.function.Supplier;import net.minecraftforge.eventbus.api.IEventBus; public class DeferredRegister<T>{public static <B> DeferredRegister<B> create(IForgeRegistry<B> reg,String id){return null;} public <I extends T> RegistryObject<I> register(String id,Supplier<? extends I> factory){return null;} public void register(IEventBus bus){} }",
"net.minecraftforge.registries.RegistryObject":"public class RegistryObject<T> implements java.util.function.Supplier<T>{public T get(){return null;}}",
"net.minecraftforge.event.BuildCreativeModeTabContentsEvent":"import net.minecraft.resources.ResourceKey; public class BuildCreativeModeTabContentsEvent {public ResourceKey<?> getTabKey(){return null;} public void accept(java.util.function.Supplier<? extends net.minecraft.world.level.ItemLike> item){} }",
"net.minecraftforge.client.event.EntityRenderersEvent":"import net.minecraft.world.entity.Entity;import net.minecraft.world.entity.EntityType;import net.minecraft.client.renderer.entity.EntityRendererProvider;public class EntityRenderersEvent { public static final class RegisterRenderers {public <T extends Entity> void registerEntityRenderer(EntityType<? extends T> type,EntityRendererProvider<T> provider){} } }",
"net.minecraft.resources.ResourceLocation":"public class ResourceLocation {public ResourceLocation(String namespace,String path){} public String toString(){return null;}}",
"net.minecraft.resources.ResourceKey":"public class ResourceKey<T>{public ResourceLocation m_135782_(){return null;}}",
"net.minecraft.world.level.ItemLike":"public interface ItemLike {}",
"net.minecraft.world.InteractionHand":"public enum InteractionHand { MAIN_HAND, OFF_HAND }",
"net.minecraft.world.InteractionResult":"public enum InteractionResult { SUCCESS, PASS, CONSUME; public static InteractionResult m_19078_(boolean client){return null;} }",
"net.minecraft.world.InteractionResultHolder":"public class InteractionResultHolder<T> {public static <T> InteractionResultHolder<T> m_19098_(T x){return null;}public static <T> InteractionResultHolder<T> m_19100_(T x){return null;}public static <T> InteractionResultHolder<T> m_19092_(T x,boolean client){return null;}}",
"net.minecraft.world.Container":"public interface Container {}",
"net.minecraft.world.SimpleContainer":"import net.minecraft.world.item.ItemStack;import net.minecraft.world.entity.player.Player; public class SimpleContainer implements Container {public SimpleContainer(int size){} public boolean m_6542_(Player p){return true;} public ItemStack m_8020_(int i){return null;}public void m_6836_(int i,ItemStack s){}}",
"net.minecraft.world.Containers":"import net.minecraft.world.entity.Entity;import net.minecraft.world.level.Level; public class Containers {public static void m_18998_(Level l,Entity e,Container c){}}",
"net.minecraft.world.MenuProvider":"public interface MenuProvider{}",
"net.minecraft.world.SimpleMenuProvider":"import net.minecraft.network.chat.Component; public class SimpleMenuProvider implements MenuProvider{ public SimpleMenuProvider(MenuConstructor m,Component c){} }",
"net.minecraft.world.MenuConstructor":"import net.minecraft.world.entity.player.*;import net.minecraft.world.inventory.AbstractContainerMenu;public interface MenuConstructor{ AbstractContainerMenu m_7208_(int i,Inventory inv,Player player);}",
"net.minecraft.world.inventory.AbstractContainerMenu":"public class AbstractContainerMenu{}",
"net.minecraft.world.inventory.ChestMenu":"import net.minecraft.world.Container;import net.minecraft.world.entity.player.Inventory;public class ChestMenu extends AbstractContainerMenu{ public static ChestMenu m_39246_(int i,Inventory inv,Container c){return null;}}",
"net.minecraft.network.chat.Component":"public interface Component { static MutableComponent m_237115_(String s){return null;} }",
"net.minecraft.network.chat.MutableComponent":"public class MutableComponent implements Component {}",
"net.minecraft.world.entity.player.Inventory":"public class Inventory {}",
"net.minecraft.world.entity.player.Abilities":"public class Abilities {public boolean f_35937_;}",
"net.minecraft.tags.TagKey":"public class TagKey<T>{}",
"net.minecraft.tags.ItemTags":"import net.minecraft.world.item.Item; public class ItemTags{public static TagKey<Item> f_215867_;}",
"net.minecraft.world.level.material.Fluid":"public class Fluid{}",
"net.minecraft.tags.FluidTags":"import net.minecraft.world.level.material.Fluid;public class FluidTags {public static TagKey<Fluid> f_13131_;}",
"net.minecraft.world.phys.Vec3":"public class Vec3 { public final double f_82479_,f_82480_,f_82481_;public Vec3(double x,double y,double z){f_82479_=x;f_82480_=y;f_82481_=z;} public Vec3 m_82524_(float yaw){return null;} public Vec3 m_82520_(double x,double y,double z){return null;} }",
"net.minecraft.world.phys.AABB":"public class AABB{public AABB(double a,double b,double c,double d,double e,double f){}}",
"net.minecraft.world.phys.HitResult":"public class HitResult { public enum Type {MISS,BLOCK,ENTITY} public Type m_6662_(){return null;} public Vec3 m_82450_(){return null;} }",
"net.minecraft.world.phys.BlockHitResult":"public class BlockHitResult extends HitResult {}",
"net.minecraft.world.level.ClipContext":"public class ClipContext { public enum Fluid { NONE,ANY } }",
"net.minecraft.world.level.GameRules":"public class GameRules{public static class Value<T extends Value<T>>{} public static class BooleanValue extends Value<BooleanValue>{} public static class Key<T extends Value<T>>{} public static Key<BooleanValue> f_46137_;public boolean m_46207_(Key<BooleanValue> key){return false;}}",
"net.minecraft.world.level.Level":"import net.minecraft.world.entity.Entity;import net.minecraft.world.phys.AABB;public class Level {public boolean f_46443_;public boolean m_45756_(Entity e,AABB a){return false;}public boolean m_7967_(Entity e){return false;}public long m_46468_(){return 0;}public GameRules m_46469_(){return null;} public <T extends Entity> java.util.List<T> m_45976_(Class<T> cls,AABB a){return null;}}",
"net.minecraft.world.entity.MobCategory":"public enum MobCategory { MISC }",
"net.minecraft.world.entity.EntityType":"import net.minecraft.world.level.Level;public class EntityType<T extends Entity>{public boolean m_204039_(net.minecraft.tags.TagKey<EntityType<?>> t){return false;}public interface EntityFactory<T extends Entity>{T m_20721_(EntityType<T> type,Level level);}public static class Builder<T extends Entity>{public static <T extends Entity> Builder<T> m_20704_(EntityFactory<T> f,MobCategory c){return null;}public Builder<T> m_20699_(float w,float h){return this;}public Builder<T> m_20702_(int i){return this;}public EntityType<T> m_20712_(String n){return null;}}}",
"net.minecraft.world.entity.Entity":'''import net.minecraft.world.level.Level;import net.minecraft.world.phys.*;import net.minecraft.network.syncher.SynchedEntityData;import net.minecraft.tags.TagKey;import net.minecraft.world.item.ItemStack;import net.minecraft.world.entity.item.ItemEntity;import net.minecraft.world.level.material.Fluid;import java.util.List;public class Entity {
protected SynchedEntityData f_19804_;public Entity(EntityType<?> t,Level l){} public EntityType<?> m_6095_(){return null;} public double m_20185_(){return 0;}public double m_20186_(){return 0;}public double m_20189_(){return 0;} public Level m_9236_(){return null;} public void m_6034_(double x,double y,double z){}public void m_146922_(float y){}public float m_146908_(){return 0;}public AABB m_20191_(){return null;}public List<Entity> m_20197_(){return null;}public boolean m_20363_(Entity e){return false;}public boolean m_204029_(TagKey<Fluid> t){return false;}public double m_6049_(){return 0;}public boolean m_213877_(){return false;}public ItemEntity m_19983_(ItemStack s){return null;}public float m_5686_(float partial){return 0;} public float m_20205_(){return 0;} public float m_20206_(){return 0;} public java.util.UUID m_20148_(){return null;} public boolean m_20329_(Entity e){return false;} public void m_20331_(boolean b){} public void m_5618_(float r){}public void m_5616_(float r){} protected void m_20351_(Entity e){} public void m_142687_(RemovalReason r){}public enum RemovalReason {KILLED;public boolean m_146965_(){return true;}}public interface MoveFunction {void m_20372_(Entity e,double x,double y,double z);} }''',
"net.minecraft.world.entity.LivingEntity":"import net.minecraft.world.level.Level; public class LivingEntity extends Entity {public WalkAnimationState f_267362_;public LivingEntity(EntityType<?> t,Level l){super(t,l);}}",
"net.minecraft.world.entity.WalkAnimationState":"public class WalkAnimationState{public float f_267358_,f_267406_;public float m_267731_(){return 0;}public void m_267771_(float f){}}",
"net.minecraft.world.entity.Mob":"import net.minecraft.world.level.Level;public class Mob extends LivingEntity{public Mob(EntityType<?> t,Level l){super(t,l);}public Entity m_21524_(){return null;}public void m_21455_(boolean a,boolean b){}}",
"net.minecraft.world.entity.TamableAnimal":"import net.minecraft.world.level.Level;import net.minecraft.world.entity.animal.Animal;public class TamableAnimal extends Animal{public TamableAnimal(EntityType<?> t,Level l){super(t,l);}public LivingEntity m_269323_(){return null;}public boolean m_21825_(){return false;}public void m_21837_(boolean b){}}",
"net.minecraft.world.entity.animal.Fox":"import net.minecraft.world.entity.*;import net.minecraft.world.level.Level;public class Fox extends Animal{public Fox(EntityType<?> t,Level l){super(t,l);}public boolean m_28529_(java.util.UUID u){return false;}public boolean m_28555_(){return false;}public void m_28610_(boolean b){}}",
"net.mehvahdjukaar.snowyspirit.configs.CommonConfigs":"public class CommonConfigs{public static java.util.function.Supplier<Double> MAX_SLED_PULLER_SIZE;}",
"net.minecraft.world.entity.animal.Animal":"import net.minecraft.world.entity.*;import net.minecraft.world.level.Level; public class Animal extends net.minecraft.world.entity.Mob {public Animal(EntityType<?> t,Level l){super(t,l);}}",
"net.minecraft.world.entity.item.ItemEntity":"public class ItemEntity extends net.minecraft.world.entity.Entity{public ItemEntity(){super(null,null);}}",
"net.minecraft.world.entity.player.Player":"import net.minecraft.world.entity.*;import net.minecraft.world.level.Level;import net.minecraft.world.*;import net.minecraft.world.item.ItemStack;public class Player extends LivingEntity {public Player(){super(null,null);}public ItemStack m_21120_(InteractionHand h){return null;}public Abilities m_150110_(){return null;}public boolean m_6144_(){return false;}public double m_20280_(Entity e){return 0;} public java.util.OptionalInt m_5893_(MenuProvider p){return null;} }",
"net.minecraft.world.item.Item":"import net.minecraft.world.*;import net.minecraft.world.level.*;import net.minecraft.world.phys.BlockHitResult;import net.minecraft.world.entity.player.Player; public class Item implements ItemLike{public Item(Properties p){}public static class Properties{public Properties m_41487_(int n){return this;}}public InteractionResultHolder<ItemStack> m_7203_(Level l,Player p,InteractionHand h){return null;}protected static BlockHitResult m_41435_(Level l,Player p,ClipContext.Fluid f){return null;}}",
"net.minecraft.world.item.ItemStack":"import net.minecraft.nbt.CompoundTag;import net.minecraft.tags.TagKey;import net.minecraft.world.level.ItemLike;public class ItemStack {public static ItemStack f_41583_;public ItemStack(ItemLike i){}public boolean m_41619_(){return false;}public boolean m_204117_(TagKey<Item> tag){return false;}public Item m_41720_(){return null;}public void m_41774_(int n){}public CompoundTag m_41739_(CompoundTag t){return null;}public static ItemStack m_41712_(CompoundTag t){return null;}}",
"net.minecraft.world.item.DyeColor":"public enum DyeColor { RED;public int m_41060_(){return 0;}public static DyeColor m_41053_(int i){return null;}public String m_41065_(){return null;}}",
"net.minecraft.nbt.Tag":"public interface Tag {}",
"net.minecraft.nbt.CompoundTag":"public class CompoundTag implements Tag {public void m_128405_(String key,int n){}public Tag m_128365_(String key,Tag n){return null;}public boolean m_128425_(String key,int t){return false;}public int m_128451_(String key){return 0;}public CompoundTag m_128469_(String key){return null;}}",
"net.minecraft.network.syncher.EntityDataSerializer":"public interface EntityDataSerializer<T>{}",
"net.minecraft.network.syncher.EntityDataAccessor":"public class EntityDataAccessor<T>{}",
"net.minecraft.network.syncher.EntityDataSerializers":"public class EntityDataSerializers{public static EntityDataSerializer<Integer> f_135028_;}",
"net.minecraft.network.syncher.SynchedEntityData":"import net.minecraft.world.entity.Entity;public class SynchedEntityData {public static <T> EntityDataAccessor<T> m_135353_(Class<? extends Entity> c,EntityDataSerializer<T> s){return null;}public <T> void m_135372_(EntityDataAccessor<T> a,T t){}public <T> T m_135370_(EntityDataAccessor<T> a){return null;}public <T> void m_135381_(EntityDataAccessor<T> a,T t){}}",
"net.mehvahdjukaar.moonlight.api.set.wood.WoodType":"public class WoodType{}",
"net.mehvahdjukaar.moonlight.api.set.wood.WoodTypeRegistry":"public class WoodTypeRegistry{public static WoodType fromNBT(String s){return null;}}",
"net.mehvahdjukaar.moonlight.api.set.BlocksColorAPI":"public class BlocksColorAPI{public static net.minecraft.world.item.DyeColor getColor(net.minecraft.world.item.Item i){return null;}}",
"net.mehvahdjukaar.snowyspirit.reg.ModTags":"public class ModTags {public static net.minecraft.tags.TagKey<net.minecraft.world.entity.EntityType<?>> WOLVES;}",
"net.mehvahdjukaar.snowyspirit.common.entity.ContainerHolderEntity":"public class ContainerHolderEntity extends net.minecraft.world.entity.Entity{public ContainerHolderEntity(){super(null,null);}}",
"net.mehvahdjukaar.snowyspirit.common.entity.SledEntity":'''import net.minecraft.world.entity.*;import net.minecraft.world.entity.player.Player;import net.minecraft.world.item.*;import net.minecraft.world.*;import net.minecraft.world.level.Level;import net.minecraft.nbt.CompoundTag;import net.mehvahdjukaar.moonlight.api.set.wood.WoodType;
public class SledEntity extends Entity {public float cachedAdditionalY;public double prevAdditionalY;public net.minecraft.world.phys.Vec3 pullerPos,prevPullerPos,projectedPos;public boolean isMyPuller(Entity e){return false;}public net.minecraft.world.entity.animal.Animal getSledPuller(){return null;}public boolean tryConnectingPuller(Entity e){return false;}public void updatePuller(){}public void setPullerIndex(int i){}public SledEntity(EntityType<?> t,Level l){super(t,l);}protected void m_8097_(){}protected void m_7380_(CompoundTag t){}protected void m_7378_(CompoundTag t){}public void setWoodType(WoodType t){}public Item getSledItem(){return null;}public ContainerHolderEntity tryAddingChest(ItemStack stack){return null;}protected boolean m_7310_(Entity e){return true;}public boolean hasPuller(){return false;}public LivingEntity m_6688_(){return null;}public float getAdditionalY(){return 0;}public double m_6048_(){return 0;}protected void m_19956_(Entity p,MoveFunction f){}protected void clampRotation(Entity e){}public InteractionResult m_6096_(Player p,InteractionHand h){return null;}}''',
"net.minecraft.world.level.block.Block":"import net.minecraft.world.level.block.state.BlockState;public class Block {public BlockState m_49966_(){return null;}}",
"net.minecraft.world.level.block.state.StateHolder":"import net.minecraft.world.level.block.state.properties.Property;public class StateHolder<O,S>{public <T extends Comparable<T>,V extends T>S m_61124_(Property<T> p,V v){return null;}}",
"net.minecraft.world.level.block.state.BlockState":"public class BlockState extends StateHolder<net.minecraft.world.level.block.Block,BlockState>{}",
"net.minecraft.world.level.block.state.properties.Property":"public class Property<T extends Comparable<T>>{}",
"net.minecraft.world.level.block.state.properties.BooleanProperty":"public class BooleanProperty extends Property<Boolean>{}",
"net.minecraft.world.level.block.state.properties.BlockStateProperties":"public class BlockStateProperties{public static BooleanProperty f_61435_;}",
"org.joml.Matrix3f":"public class Matrix3f{}",
"org.joml.Matrix4f":"public class Matrix4f{}",
"org.joml.Quaternionf":"public class Quaternionf{}",
"com.mojang.math.Axis":"public interface Axis{Axis f_252436_=null, f_252495_=null;org.joml.Quaternionf m_252977_(float r);}",
"com.mojang.blaze3d.vertex.PoseStack":"import org.joml.*;public class PoseStack{public void m_85836_(){}public void m_85837_(double x,double y,double z){}public void m_252781_(Quaternionf q){}public void m_85849_(){}public Pose m_85850_(){return null;}public static class Pose{public Matrix4f m_252922_(){return null;}public Matrix3f m_252943_(){return null;}}}",
"com.mojang.blaze3d.vertex.VertexConsumer":"import org.joml.*;public interface VertexConsumer{VertexConsumer m_252986_(Matrix4f m,float x,float y,float z);VertexConsumer m_85950_(float r,float g,float b,float a);VertexConsumer m_7421_(float u,float v);VertexConsumer m_86008_(int o);VertexConsumer m_85969_(int i);VertexConsumer m_252939_(Matrix3f m,float x,float y,float z);void m_5752_();}",
"net.minecraft.client.renderer.MultiBufferSource":"import com.mojang.blaze3d.vertex.VertexConsumer;public interface MultiBufferSource{VertexConsumer m_6299_(RenderType t);}",
"net.minecraft.client.renderer.RenderType":"import net.minecraft.resources.ResourceLocation;public class RenderType{public static RenderType m_110458_(ResourceLocation r){return null;}}",
"net.minecraft.client.renderer.texture.OverlayTexture":"public class OverlayTexture{public static int f_118083_;}",
"net.minecraft.client.renderer.block.BlockRenderDispatcher":"import net.minecraft.world.level.block.state.BlockState;import com.mojang.blaze3d.vertex.PoseStack;import net.minecraft.client.renderer.MultiBufferSource;public class BlockRenderDispatcher{public void m_110912_(BlockState s,PoseStack p,MultiBufferSource b,int l,int o){}}",
"net.minecraft.client.Minecraft":"import net.minecraft.client.renderer.block.BlockRenderDispatcher;public class Minecraft{public static Minecraft m_91087_(){return null;}public BlockRenderDispatcher m_91289_(){return null;}}",
"net.minecraft.client.renderer.entity.EntityRenderer":"import net.minecraft.world.entity.Entity;public class EntityRenderer<T extends Entity>{}",
"net.minecraft.client.renderer.entity.EntityRendererProvider":"import net.minecraft.world.entity.Entity;public interface EntityRendererProvider<T extends Entity>{EntityRenderer<T> m_174009_(Context c);public static class Context{}}",
"net.mehvahdjukaar.snowyspirit.client.SledEntityRenderer":"import net.minecraft.client.renderer.entity.*;import net.mehvahdjukaar.snowyspirit.common.entity.SledEntity;public class SledEntityRenderer extends EntityRenderer<SledEntity>{public SledEntityRenderer(EntityRendererProvider.Context c){}}",
"net.mehvahdjukaar.snowyspirit.client.SledModel":"import com.mojang.blaze3d.vertex.*;public class SledModel{public void m_7695_(PoseStack p,VertexConsumer v,int l,int o,float r,float g,float b,float a){}}",
"org.spongepowered.asm.mixin.Mixin":"import java.lang.annotation.*;@Retention(RetentionPolicy.CLASS) @Target(ElementType.TYPE) public @interface Mixin{Class<?>[] value();boolean remap() default true;}",
"org.spongepowered.asm.mixin.injection.At":"import java.lang.annotation.*;@Retention(RetentionPolicy.RUNTIME) public @interface At{String value();String target() default \"\";boolean remap() default true;}",
"org.spongepowered.asm.mixin.injection.Inject":"import java.lang.annotation.*;@Retention(RetentionPolicy.RUNTIME) @Target(ElementType.METHOD) public @interface Inject{String[] method();At[] at();boolean cancellable() default false;boolean remap() default true;}",
"org.spongepowered.asm.mixin.injection.Redirect":"import java.lang.annotation.*;@Retention(RetentionPolicy.RUNTIME) @Target(ElementType.METHOD) public @interface Redirect{String[] method();At at();boolean remap() default true;}",
"org.spongepowered.asm.mixin.injection.ModifyArg":"import java.lang.annotation.*;@Retention(RetentionPolicy.RUNTIME) @Target(ElementType.METHOD) public @interface ModifyArg{String[] method();At at();int index() default -1;boolean remap() default true;}",
"org.spongepowered.asm.mixin.injection.callback.CallbackInfo":"public class CallbackInfo{public void cancel(){}}",
}
def run(cmd): subprocess.run(cmd,check=True)
def main():
    javac=[shutil.which("javac")] if shutil.which("javac") else ["java","-m","jdk.compiler/com.sun.tools.javac.Main"]
    with tempfile.TemporaryDirectory() as work:
        p=Path(work); st=p/"stubs"; cp=p/"cp"; out=p/"out";cp.mkdir();out.mkdir()
        for name,body in S.items():
            f=st/(name.replace(".","/")+".java");f.parent.mkdir(parents=True,exist_ok=True);f.write_text("package "+name.rsplit(".",1)[0]+";\n"+body+"\n")
        run(javac+["-source","17","-target","17","-proc:none","-d",str(cp)]+[str(f) for f in st.rglob("*.java")])
        run(javac+["-source","17","-target","17","-proc:none","-cp",str(cp),"-d",str(out)]+[str(f) for f in (ROOT/"src/main/java").rglob("*.java")])
        if "--mesh" in __import__("sys").argv:
            helper=ROOT/"tools/DumpMesh.java"
            preview=p/"preview";preview.mkdir()
            run(javac+["-source","17","-target","17","-proc:none","-cp",f"{cp}:{out}","-d",str(preview),str(helper)])
            target=ROOT/"build/mesh.json";target.parent.mkdir(parents=True,exist_ok=True)
            with target.open("w") as stream:
                subprocess.run(["java","-cp",f"{cp}:{out}:{preview}","DumpMesh"],stdout=stream,check=True)
        dest=ROOT/"build/libs/MoreSledsSnowySpirit-1.20.1-0.1.1.jar";dest.parent.mkdir(parents=True,exist_ok=True)
        resource=ROOT/"src/main/resources"
        with zipfile.ZipFile(dest,"w",zipfile.ZIP_DEFLATED) as z:
            z.write(resource/"META-INF/MANIFEST.MF","META-INF/MANIFEST.MF")
            for f in sorted(resource.rglob("*")):
                if f.is_file() and f.name!="MANIFEST.MF":
                    if f.suffix==".json" or f.name=="pack.mcmeta":json.loads(f.read_text())
                    z.write(f,f.relative_to(resource).as_posix())
            for f in sorted(out.rglob("*.class")):
                assert f.relative_to(out).as_posix().startswith("gr/daldon/") and int.from_bytes(f.read_bytes()[6:8],"big")==61
                z.write(f,f.relative_to(out).as_posix())
        with zipfile.ZipFile(dest) as z: assert z.testzip() is None
        print(dest)
if __name__=="__main__":main()
