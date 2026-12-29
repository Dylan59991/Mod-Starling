package fr.dylan59991.starling;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.NetworkHooks;
import net.minecraftforge.registries.*;
import java.util.*;
import net.minecraft.util.Mth;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.*;
import software.bernie.geckolib.util.GeckoLibUtil;

import static fr.dylan59991.starling.Pets.*;

/** Ephemeral projection. The persistent record is always the player's bestiary entry. */
@Mod.EventBusSubscriber(modid=Starling.MOD_ID)
public final class Companion extends Entity implements GeoEntity {
    static final DeferredRegister<EntityType<?>> TYPES=DeferredRegister.create(ForgeRegistries.ENTITY_TYPES,Starling.MOD_ID);
    static final RegistryObject<EntityType<Companion>> TYPE=TYPES.register("familier",()->EntityType.Builder
            .<Companion>of(Companion::new,MobCategory.MISC).sized(.65f,.7f).noSave().noSummon()
            .clientTrackingRange(8).updateInterval(2).build("starling:familier"));
    private static final EntityDataAccessor<Integer> SPECIES=SynchedEntityData.defineId(Companion.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Long> OUTFIT=SynchedEntityData.defineId(Companion.class,EntityDataSerializers.LONG);
    private static final Map<ServerPlayer,UUID> LIVE=new WeakHashMap<>();
    private static final RawAnimation IDLE=RawAnimation.begin().thenLoop("animation.familier.idle");
    private static final RawAnimation MOVE=RawAnimation.begin().thenLoop("animation.familier.move");
    private static final RawAnimation ATTACK=RawAnimation.begin().thenPlay("animation.familier.attack");
    private final AnimatableInstanceCache animations=GeckoLibUtil.createInstanceCache(this);
    private Vec3 destination;
    private float destinationYaw;
    private int steps, movingTicks, facingTicks;
    private UUID owner;
    private int cooldown;

    public Companion(EntityType<? extends Companion> type,Level world) {
        super(type,world);
        noPhysics=true;
        setNoGravity(true);
    }
    @Override protected void defineSynchedData() { entityData.define(SPECIES,0); entityData.define(OUTFIT,0L); }
    @Override protected void readAdditionalSaveData(CompoundTag t) {}
    @Override protected void addAdditionalSaveData(CompoundTag t) {}
    @Override public Packet<ClientGamePacketListener> getAddEntityPacket() { return NetworkHooks.getEntitySpawningPacket(this); }
    int appearance(){int alt=(int)(outfit()>>40)&255; return alt==0?species():alt==1?250+species()%50:300+species()%50;}
    int species() { return entityData.get(SPECIES); }

    @Override public AnimatableInstanceCache getAnimatableInstanceCache() { return animations; }

    @Override public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this,"movement",3,
                state->state.setAndContinue(movingTicks>0 || (outfit()>>48)==1 || (outfit()>>48)==2 && tickCount%80<35 ? MOVE : IDLE))
                .triggerableAnim("attack",ATTACK));
    }

    // Entity has no LivingEntity walk cycle. Interpolate the server positions and animate
    // actual horizontal travel, independently of camera rotation and network packet spacing.
    @Override public void lerpTo(double x,double y,double z,float yaw,float pitch,int duration,boolean teleport) {
        destination=new Vec3(x,y,z);
        destinationYaw=yaw;
        steps=distanceToSqr(destination)>64 ? 1 : Mth.clamp(duration,1,3);
    }

    private void animateMovement() {
        if(movingTicks>0) movingTicks--;
        if(steps<=0) return;
        Vec3 next=position().lerp(destination,1d/steps);
        if(next.subtract(position()).horizontalDistanceSqr()>.0004) movingTicks=4;
        setYRot(Mth.rotLerp(1f/steps,getYRot(),destinationYaw));
        setPos(next);
        steps--;
    }

    long outfit() { return entityData.get(OUTFIT); }

    private void updateOutfit(CompoundTag t) {
        long packed=0;
        for(int slot=0;slot<5;slot++) {
            int p=PetGear.worn(t,species(),slot);
            if(p>=Holiday.FIRST && p<PetGear.SIZE) packed|=(long)p<<(slot*8);
        }
        packed|=(long)t.getInt("skin"+species())<<40;
        packed|=(long)t.getInt("pose"+species())<<48;
        entityData.set(OUTFIT,packed);
        if(t.getInt("fx"+species())>0 && level() instanceof ServerLevel world)
            world.sendParticles(t.getInt("fx"+species())==1?net.minecraft.core.particles.ParticleTypes.END_ROD:net.minecraft.core.particles.ParticleTypes.HEART,getX(),getY()+1,getZ(),2,.2,.1,.2,0);

    }

    static void sync(ServerPlayer p,CompoundTag t) {
        int wanted=p.isAlive() && !p.isSpectator() && t.contains("active")?t.getInt("active"):-1;
        UUID uuid=LIVE.get(p);
        if(uuid!=null && p.serverLevel().getEntity(uuid) instanceof Companion old) {
            if(old.species()==wanted) { old.updateOutfit(t); return; }
            old.discard();
        }
        LIVE.remove(p);
        if(!owned(t,wanted)) return;
        var pet=new Companion(TYPE.get(),p.level());
        pet.owner=p.getUUID();
        pet.setYRot(p.getYRot());
        pet.entityData.set(SPECIES,wanted);
        pet.updateOutfit(t);
        pet.setPos(p.position().add(1,0,0));
        if(p.serverLevel().addFreshEntity(pet)) LIVE.put(p,pet.getUUID());
    }

    @SubscribeEvent public static void maintain(TickEvent.PlayerTickEvent e) {
        if(e.phase!=TickEvent.Phase.END || !(e.player instanceof ServerPlayer p) || p.tickCount%20!=0) return;
        var wallet=PassData.state(p).tag();
        if(wallet.contains("pets")) sync(p,wallet.getCompound("pets"));
    }

    @SubscribeEvent public static void protect(LivingHurtEvent e) {
        if(!(e.getEntity() instanceof ServerPlayer p) || !(e.getSource().getEntity() instanceof Enemy) || !LIVE.containsKey(p)) return;
        var t=PassData.state(p).tag().getCompound("pets");
        int id=t.getInt("active");
        if(owned(t,id) && t.getInt("mode"+id)==0)
            e.setAmount(e.getAmount()*(1-Math.min(.25f,stat(t,id,2)/500f)));
    }

    @Override public void tick() {
        super.tick();
        if(!(level() instanceof ServerLevel world)) { animateMovement(); return; }
        if(owner==null || !(world.getPlayerByUUID(owner) instanceof ServerPlayer p)
                || !getUUID().equals(LIVE.get(p)) || !p.isAlive() || p.isSpectator()) {
            discard();
            return;
        }
        var dir=Vec3.directionFromRotation(0,p.getYRot());
        var target=p.position().add(dir.z*1.3-dir.x*.7,.12,-dir.x*1.3-dir.z*.7);
        Vec3 travel=target.subtract(position());
        if(facingTicks>0) facingTicks--;
        else {
            float yaw=travel.horizontalDistanceSqr()>.18
                    ? (float)Math.toDegrees(Math.atan2(-travel.x,travel.z)) : p.getYRot();
            setYRot(Mth.approachDegrees(getYRot(),yaw,24));
        }
        setPos(distanceToSqr(target)>64?target:position().lerp(target,.18));
        if(tickCount%10!=0) return;
        var t=PassData.state(p).tag().getCompound("pets");
        int id=species(),mode=t.getInt("mode"+id);
        if(t.getInt("active")!=id) { discard(); return; }
        if(mode==2 || tickCount<cooldown) return;
        var enemy=world.getEntitiesOfClass(Mob.class,p.getBoundingBox().inflate(5),mob->
                mob instanceof Enemy && mob.isAlive() && mob.hasLineOfSight(p) && (mode==1 || mob.getTarget()==p))
                .stream().min(Comparator.comparingDouble(p::distanceToSqr)).orElse(null);
        if(enemy==null) return;
        cooldown=tickCount+Math.max(20,60-stat(t,id,3)/3);
        float damage=1+stat(t,id,1)/40f+stat(t,id,4)/100f;
        if(PetGear.pieces(t,id,0)>=2) damage*=1.1f;
        if(enemy.hurt(p.damageSources().playerAttack(p),damage)) {
            setYRot((float)Math.toDegrees(Math.atan2(getX()-enemy.getX(),enemy.getZ()-getZ())));
            facingTicks=9;
            triggerAnim("movement","attack");
            world.sendParticles(ParticleTypes.ENCHANTED_HIT,enemy.getX(),enemy.getY()+.6,enemy.getZ(),8,.2,.3,.2,.03);
        }
    }
}
