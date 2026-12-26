package fr.starling;

import java.io.*;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.nbt.*;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.*;
import net.minecraft.world.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.phys.*;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.RegistryObject;

final class Syl extends Block implements EntityBlock {
  static final String[] names = {
    "Reine Aelwyn",
    "Thalion",
    "Lyrielle",
    "Eldarion",
    "Faelwen",
    "Aerendir",
    "Naëlys",
    "Sylwen",
    "Elaris",
    "Lorandel",
    "Vaelorn",
    "Miralys",
    "Thalwen",
    "Caelion",
    "Nyméria",
    "Aethalion"
  };
  static final String[] speech = {
    "Bienvenue, voyageur. Les trois ponts dorés ont besoin de planches de chêne.",
    "La garde paie les patrouilles en soie. Apporte-moi huit fils chaque jour.",
    "Tire une flèche sur le sceau lumineux derrière notre pavillon, à cinq pas.",
    "Dans ma bibliothèque, six runes donnent vie à ton grimoire.",
    "Chaque semaine, rapporte huit yeux d’araignée pour mon antidote.",
    "Au nord, offre un lingot de fer au sceau de ma forge.",
    "Mes outils viennent du bois des arbres millénaires.",
    "La sève nourrit tes talents. Choisis une branche et un rang.",
    "Nos grimoires reposent sous trois sceaux au nord des maisons.",
    "Libère les trois esprits captifs sur les plateformes extérieures.",
    "Je veille sur les trois gardiens. Prépare ton équipement avant le défi.",
    "Décore ton refuge avec les trésors des Cimes.",
    "Je cultive les vingt-deux plantes sacrées. Déploie tes machines ici.",
    "La salle cachée se trouve sous la plateforme solitaire, au sud-est.",
    "Mes runes ne sont vendues qu’aux alliés de la couronne.",
    "Ici chaque œuf peut donner un compagnon de vol. Garde ton sifflet."
  };
  static final int[] required = {
    0, 0, 100, 500, 0, 200, 100, 350, 250, 300, 1000, 150, 100, 0, 1500, 500
  };
  static final String[] sale = {
    "nature_rune",
    "crate_0",
    "syl_focus",
    "spell_book",
    "catalyst",
    "mithril_fragment",
    "syl_focus",
    "syl_essence",
    "spell_book",
    "mystery_egg",
    "crate_2",
    "syl_decor_0",
    "enchanted_flour",
    "mana_crystal",
    "nature_rune",
    "syl_whistle"
  };
  static final String[] quests = {
    "Bienvenue à Sylvarëa",
    "Les branches brisées",
    "La lumière perdue",
    "Les graines sacrées",
    "L’apprenti archer",
    "Les familiers disparus",
    "Le poison des racines",
    "La forge oubliée",
    "Les grimoires volés",
    "L’invasion des araignées",
    "Le secret de la reine",
    "Le gardien corrompu",
    "La reine des branches",
    "Le réveil du dragon",
    "Le sauveur du royaume"
  };
  static final String[] goals = {
    "Rencontre Aelwyn",
    "Répare les ponts avec 4 planches de chêne chacun",
    "Trouve les cinq cristaux sur les sceaux",
    "Récolte dix blés mûrs",
    "Vise le sceau de Lyrielle à 5 blocs ou plus",
    "Libère les trois esprits",
    "Purifie les racines avec un seau de lait",
    "Réactive la forge avec un lingot de fer",
    "Retrouve les trois grimoires",
    "Élimine vingt araignées",
    "Entre dans la salle secrète",
    "Vaincs Malakar",
    "Vaincs Arachnë",
    "Vaincs Vaelthar",
    "Reviens auprès de la reine"
  };
  static final int[] rep = {
    100, 150, 200, 100, 150, 250, 300, 250, 300, 350, 400, 500, 750, 1000, 1500
  };
  static final int[] need = {1, 3, 5, 10, 1, 3, 1, 1, 3, 20, 1, 1, 1, 1, 1};
  static final String[] specs = {
    "Archer sylvestre",
    "Druide ancestral",
    "Gardien des Cimes",
    "Assassin lunaire",
    "Archimage elfique",
    "Maître des esprits"
  };
  static final String[] ranks = {
    "Étranger", "Visiteur", "Allié", "Protecteur", "Gardien des Cimes", "Héros de Sylvarëa"
  };

  static String rank(int r) {
    return ranks[r < 100 ? 0 : r < 1500 ? 1 : r < 3500 ? 2 : r < 5500 ? 3 : r < 8000 ? 4 : 5];
  }

  static final List<RegistryObject<Syl>> blocks = new ArrayList<>();
  static final RegistryObject<BlockEntityType<Post>> TYPE =
      Mill.TYPES.register(
          "syl_post",
          () ->
              BlockEntityType.Builder.of(
                      Post::new, blocks.stream().map(RegistryObject::get).toArray(Block[]::new))
                  .build(null));
  static final RegistryObject<EntityType<Elf>> ELF =
      Pets.entities.register(
          "syl_elf",
          () ->
              EntityType.Builder.of(Elf::new, MobCategory.MISC)
                  .sized(.65f, 1.97f)
                  .noSave()
                  .noSummon()
                  .build("starling:syl_elf"));

  static final java.util.List<String> passItems = new java.util.ArrayList<>();

  static void register(IEventBus bus) {
    SylGarden.register();
    Sky.init();
    SylGuardian.register(bus);
    bus.addListener(
        (EntityAttributeCreationEvent e) -> {
          e.put(ELF.get(), Mob.createMobAttributes().build());
          e.put(Sky.TYPE.get(), Mob.createMobAttributes().build());
        });
    for (int i = -2; i < 6; i++)
      blocks.add(
          Starling.BLOCKS.register(
              i == -2 ? "syl_post" : i == -1 ? "syl_rune" : "syl_cache_" + i, Syl::new));
    for (int i = 0; i < 15; i++) {
      int k = i;
      String id = "syl_decor_" + k;
      var b = Starling.BLOCKS.register(id, () -> new Decor(k));
      Starling.items.put(
          id, Starling.ITEMS.register(id, () -> new BlockItem(b.get(), new Item.Properties())));
    }
    try (var in =
        new BufferedReader(
            new InputStreamReader(
                Syl.class.getResourceAsStream("/syl_items.txt"),
                java.nio.charset.StandardCharsets.UTF_8))) {
      var catalog = in.lines().toList();
      passItems.addAll(catalog.subList(0, 59));
      for (int i = 0; i < 15; i++) passItems.add("syl_decor_" + i);
      passItems.addAll(catalog.subList(59, catalog.size()));
      passItems.stream()
          .filter(id -> !id.startsWith("syl_decor_"))
          .filter(id -> !id.startsWith("machine_"))
          .forEach(id -> Starling.items.put(id, Starling.ITEMS.register(id, () -> new Tool(id))));
    } catch (IOException ex) {
      throw new UncheckedIOException(ex);
    }
  }

  Syl() {
    super(
        BlockBehaviour.Properties.copy(Blocks.REINFORCED_DEEPSLATE)
            .strength(-1, 3600000)
            .noLootTable()
            .noOcclusion()
            .lightLevel(s -> 12));
  }

  public BlockEntity newBlockEntity(BlockPos pos, BlockState s) {
    return new Post(pos, s);
  }

  public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
      Level w, BlockState s, BlockEntityType<T> type) {
    return w.isClientSide || type != TYPE.get() ? null : (l, p, b, t) -> ((Post) t).tick();
  }

  public InteractionResult use(
      BlockState state,
      Level world,
      BlockPos pos,
      Player player,
      InteractionHand hand,
      BlockHitResult hit) {
    if (player instanceof ServerPlayer p
        && !p.isSpectator()
        && world.getBlockEntity(pos) instanceof Post post) {
      String msg = post.interact(p);
      if (!msg.isEmpty()) say(p, msg);
    }
    return InteractionResult.sidedSuccess(world.isClientSide);
  }

  static void say(ServerPlayer p, String s) {
    p.sendSystemMessage(Component.literal("§6Sylvarëa §f• " + s));
  }

  static CompoundTag data(Economy e) {
    return Economy.child(e.user, "sylvarea");
  }

  static CompoundTag read(ServerPlayer p) {
    var store =
        p.getServer().overworld().getDataStorage().get(Economy.Data::new, "starling_market");
    return store == null
        ? new CompoundTag()
        : store.root.getCompound("players").getCompound(p.getStringUUID()).getCompound("sylvarea");
  }

  static boolean spend(Economy e, int cost, ItemStack... ingredients) {
    if (cost < 0 || e.user.getLong("money") < cost) return false;
    var bag = e.new Bag();
    for (var s : ingredients) if (!bag.move(s, -s.getCount())) return false;
    if (ingredients.length != 0) bag.commit();
    if (cost > 0) e.money(e.user, -cost);
    return true;
  }

  static ItemStack stack(String id) {
    return new ItemStack(Mill.item(id));
  }

  static void reward(Economy e, String id) {
    Crates.deliver(e, stack(id));
  }

  static void credit(CompoundTag d, int n) {
    d.putInt("rep", Math.min(8000, d.getInt("rep") + n));
  }

  static void advance(Economy e, int index) {
    var d = data(e);
    if (index != d.getInt("quest") || index >= 15) return;
    Pets.add(d, "steps", 1);
    if (d.getInt("steps") < need[index]) {
      say(e.p, quests[index] + " • " + d.getInt("steps") + " / " + need[index]);
      return;
    }
    d.putInt("steps", 0);
    Pets.add(d, "quest", 1);
    credit(d, rep[index]);
    e.money(e.user, rep[index] * 3);
    say(
        e.p,
        quests[index]
            + " • +"
            + rep[index]
            + " réputation"
            + (index == 14 ? " • Histoire terminée" : " • " + goals[index + 1]));
    if (index == 0) {
      reward(e, "syl_focus");
      reward(e, "nature_rune");
    }
    if (index == 14) reward(e, "crate_5");
  }

  static final class Post extends BlockEntity {
    int station = -1;
    boolean taken;

    Post(BlockPos pos, BlockState state) {
      super(TYPE.get(), pos, state);
    }

    public void load(CompoundTag n) {
      super.load(n);
      station = n.contains("station") ? n.getInt("station") : -1;
      taken = n.getBoolean("taken");
    }

    protected void saveAdditional(CompoundTag n) {
      super.saveAdditional(n);
      n.putInt("station", station);
      n.putBoolean("taken", taken);
    }

    void tick() {
      if (station < 0 || station >= 16 || (level.getGameTime() + station) % 40 != 0) return;
      var pos = worldPosition.above();
      if (!level.hasNearbyAlivePlayer(pos.getX(), pos.getY(), pos.getZ(), 40)
          || !level.getEntitiesOfClass(Elf.class, new AABB(pos).inflate(.5)).isEmpty()) return;
      var elf = ELF.get().create(level);
      elf.entity().set(Elf.INDEX, station);
      elf.moveTo(pos.getX() + .5, pos.getY(), pos.getZ() + .5, 0, 0);
      elf.setCustomName(Component.literal(names[station]));
      elf.setCustomNameVisible(true);
      level.addFreshEntity(elf);
    }

    String interact(ServerPlayer p) {
      var e = new Economy(p, "market");
      var d = data(e);
      int k = station;
      if (k < 16) return "Parle à l’elfe sur ce sceau.";
      if (k < 36) {
        if (taken) return "Trésor déjà récupéré.";
        int tier = k < 22 ? 0 : k < 27 ? 1 : k < 31 ? 2 : k < 34 ? 3 : k == 34 ? 4 : 5;
        int min = new int[] {0, 100, 500, 1500, 3500, 5500}[tier];
        if (d.getInt("rep") < min) return "Réputation requise • " + min;
        taken = true;
        setChanged();
        reward(e, "crate_" + tier);
        Crates.deliver(
            e,
            switch (tier) {
              case 0 -> new ItemStack(Items.OAK_PLANKS, 12 + p.getRandom().nextInt(21));
              case 1 ->
                  net.minecraft.world.item.alchemy.PotionUtils.setPotion(
                      new ItemStack(Items.POTION),
                      net.minecraft.world.item.alchemy.Potions.HEALING);
              case 2 -> new ItemStack(Items.DIAMOND_BOOTS);
              case 3 -> stack("syl_focus");
              case 4 -> new ItemStack(Items.NETHERITE_CHESTPLATE);
              default -> stack("mount_7");
            });
        reward(
            e,
            new String[] {
                  "enchanted_flour",
                  "mana_crystal",
                  "nature_rune",
                  "eternal_essence",
                  "gear_1",
                  "dragon_fruit"
                }
                [tier]);
        return "Trésor des Cimes récupéré • surplus dans /crates.";
      }
      if (k == 56 || k == 57 || k == 53 || k == 58) {
        int h = k == 56 ? 16 : k == 57 ? -16 : k == 53 ? -7 : 7;
        var to = worldPosition.above(h);
        if (!(level.getBlockEntity(to) instanceof Post tmp)
            || tmp.station != (k == 56 ? 57 : k == 57 ? 56 : k == 53 ? 58 : 53)
            || !level.isEmptyBlock(to.above())
            || !level.isEmptyBlock(to.above(2))) return "Passage bloqué";
        p.teleportTo(to.getX() + .5, to.getY() + 1, to.getZ() + .5);
        p.fallDistance = 0;
        if (k == 53) advance(e, 10);
        return "Ascenseur de la Sylve";
      }
      if (k == 55) {
        if (d.getBoolean("elf")) return "Le rituel est accompli.";
        if (!d.getBoolean("blood")
            || p.experienceLevel < 25
            || d.getInt("rep") < 1500
            || !spend(e, 0, stack("nature_rune")))
          return "Rituel • niveau 25, Allié, Sang des Anciens et rune de la nature.";
        d.putBoolean("elf", true);
        d.putInt("class", 1);
        d.putInt("points", 1);
        d.putInt("mana", 200);
        return "Elfe novice • parle à Aelwyn pour choisir ta voie.";
      }
      if (k == 39) return "Cible de Lyrielle • tire une flèche à 5 blocs ou plus.";
      int q = k < 39 ? 1 : k < 45 ? 2 : k < 48 ? 5 : k == 48 ? 6 : k == 49 ? 7 : k <= 52 ? 8 : 9;
      if (q != d.getInt("quest")) return quests[q] + " • " + goals[q];
      if (k == 54) {
        if (level
                .getEntitiesOfClass(
                    net.minecraft.world.entity.monster.Spider.class,
                    new AABB(worldPosition).inflate(20))
                .size()
            < 4)
          for (int i = 0; i < 4; i++) {
            var spider = EntityType.SPIDER.create(level);
            spider.moveTo(
                worldPosition.getX() + .5,
                worldPosition.getY() + 1,
                worldPosition.getZ() + .5,
                0,
                0);
            level.addFreshEntity(spider);
          }
        return "Invasion • élimine les araignées.";
      }
      if (d.getBoolean("seal" + k)) return "Sceau déjà activé";
      if (q == 1 && !spend(e, 0, new ItemStack(Items.OAK_PLANKS, 4)))
        return "4 planches de chêne requises";
      if (q == 6) {
        if (!spend(e, 0, new ItemStack(Items.MILK_BUCKET))) return "Un seau de lait est requis";
        Crates.deliver(e, new ItemStack(Items.BUCKET));
      }
      if (q == 7 && !spend(e, 0, new ItemStack(Items.IRON_INGOT)))
        return "Un lingot de fer est requis";
      if (q == 1) level.setBlockAndUpdate(worldPosition, Blocks.OAK_PLANKS.defaultBlockState());
      if (q == 2) reward(e, "mana_crystal");
      if (q == 5) Crates.egg(p, 0, 1);
      if (q == 8) reward(e, "spell_book");
      d.putBoolean("seal" + k, true);
      advance(e, q);
      return "";
    }
  }

  static class Elf extends PathfinderMob {
    static final net.minecraft.network.syncher.EntityDataAccessor<Integer> INDEX =
        net.minecraft.network.syncher.SynchedEntityData.defineId(
            Elf.class, net.minecraft.network.syncher.EntityDataSerializers.INT);

    Elf(EntityType<? extends Elf> type, Level world) {
      super(type, world);
      setNoAi(true);
      setNoGravity(true);
      setPersistenceRequired();
    }

    protected void defineSynchedData() {
      super.defineSynchedData();
      entityData.define(INDEX, 0);
    }

    net.minecraft.network.syncher.SynchedEntityData entity() {
      return entityData;
    }

    int index() {
      return entityData.get(INDEX);
    }

    public boolean hurt(net.minecraft.world.damagesource.DamageSource s, float v) {
      return false;
    }

    public boolean isPushable() {
      return false;
    }

    public void move(MoverType cause, Vec3 v) {}

    public void tick() {
      super.tick();
      if (!level().isClientSide && tickCount % 10 == 0) {
        if (!(level().getBlockEntity(blockPosition().below()) instanceof Post post)
            || post.station != index()) {
          discard();
          return;
        }
        var p = level().getNearestPlayer(this, 8);
        if (p != null)
          setYRot((float) (Math.atan2(p.getZ() - getZ(), p.getX() - getX()) * 180 / Math.PI) - 90);
      }
    }

    public InteractionResult mobInteract(Player player, InteractionHand h) {
      if (player instanceof ServerPlayer p && !p.isSpectator()) {
        var e = new Economy(p, "market");
        if (index() == 0) {
          advance(e, 0);
          advance(e, 14);
        }
        show(e, this, true, "");
      }
      return InteractionResult.sidedSuccess(level().isClientSide);
    }
  }

  static void show(Economy e, Elf npc, boolean open, String msg) {
    var p = e.p;
    var d = data(e);
    SylFarm.update(d, System.currentTimeMillis());
    var v = new CompoundTag();
    long token = p.getRandom().nextLong();
    Network.sessions.put(p, new Network.Session("syl", token, npc.getId()));
    v.putBoolean("syl", true);
    v.putLong("session", token);
    v.putInt("npc", npc.index());
    v.putBoolean("open", open);
    v.putString("msg", msg);
    v.putLong("server", System.currentTimeMillis());
    v.putLong("money", e.user.getLong("money"));
    v.put("book", d.copy());
    Network.view(p, v);
  }

  static void handle(ServerPlayer p, Network.Session s, Network.Request r) {
    if (!(p.serverLevel().getEntity(s.actor()) instanceof Elf npc)
        || !npc.isAlive()
        || p.distanceToSqr(npc) > 36
        || Network.sessions.get(p) != s) return;
    var e = new Economy(p, "market");
    show(e, npc, false, action(e, npc.index(), r));
  }

  static String action(Economy e, int n, Network.Request r) {
    var p = e.p;
    var d = data(e);
    int i = r.id();
    String op = r.op();
    if (op.equals("refresh")) return "";
    if (d.getInt("rep") < required[n]) return required[n] + " réputation requise";
    if (op.equals("buy")) {
      if (!spend(e, 500)) return "500 $ requis";
      reward(e, sale[n]);
      return "Achat effectué";
    }
    if ((n == 1 || n == 4) && op.equals("mission")) {
      long day = System.currentTimeMillis() / (86400000L * (n == 1 ? 1 : 7));
      if (d.getLong("last" + n) == day) return "Déjà accomplie";
      if (!spend(e, 0, new ItemStack(n == 1 ? Items.STRING : Items.SPIDER_EYE, 8)))
        return speech[n];
      d.putLong("last" + n, day);
      credit(d, n == 1 ? 100 : 500);
      e.money(e.user, n == 1 ? 500 : 2500);
      return "Contrat terminé";
    }
    if (n == 0 && op.equals("blood") && !d.getBoolean("blood")) {
      if (d.getInt("rep") < 1500
          || p.experienceLevel < 25
          || !spend(e, 0, new ItemStack(Mill.item("mana_crystal"), 5)))
        return "Niveau 25 • Allié • 5 cristaux de mana";
      d.putBoolean("blood", true);
      return "Le Sang des Anciens • accomplis le rituel au temple derrière la reine.";
    }
    if (n == 0 && op.equals("spec") && d.getBoolean("elf") && i >= 0 && i < 6) {
      d.putInt("spec", i);
      return specs[i];
    }
    if (n == 10 && op.equals("boss")) return SylMagic.challenge(e, i);
    if (n == 7 || n == 3) return SylMagic.action(e, n, r);
    if (n == 12 || n == 11) return SylFarm.action(e, n, r);
    if (n == 15) return Sky.action(e, r);
    return "Action indisponible";
  }

  static final class Tool extends Item {
    final String id;

    Tool(String id) {
      super(
          new Item.Properties()
              .stacksTo(id.equals("syl_focus") || id.equals("syl_whistle") ? 1 : 64));
      this.id = id;
    }

    public InteractionResultHolder<ItemStack> use(
        Level world, Player player, InteractionHand hand) {
      if (!Set.of("syl_focus", "syl_whistle", "mana_berry", "ancestral_food").contains(id))
        return InteractionResultHolder.pass(player.getItemInHand(hand));
      if (player instanceof ServerPlayer p && !p.isSpectator()) {
        var e = new Economy(p, "market");
        var d = data(e);
        if (id.equals("syl_focus")) SylMagic.cast(e);
        else if (id.equals("syl_whistle")) Sky.call(e);
        else {
          if (id.equals("mana_berry")) d.putInt("mana", Math.min(200, d.getInt("mana") + 40));
          else p.getFoodData().eat(8, .8f);
          p.getItemInHand(hand).shrink(1);
        }
      }
      return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), world.isClientSide);
    }
  }

  static class Decor extends Block {
    int k;

    Decor(int i) {
      super(
          BlockBehaviour.Properties.copy(Blocks.OAK_PLANKS)
              .noOcclusion()
              .lightLevel(s -> i == 4 || i == 5 || i == 13 ? 14 : 3));
      k = i;
    }

    public InteractionResult use(
        BlockState s, Level l, BlockPos pos, Player pl, InteractionHand h, BlockHitResult hit) {
      if (pl instanceof ServerPlayer p) {
        if (k == 12)
          p.openMenu(
              new SimpleMenuProvider(
                  (id, inv, user) ->
                      net.minecraft.world.inventory.ChestMenu.threeRows(
                          id, inv, p.getEnderChestInventory()),
                  getName()));
        if (k == 13) say(p, SylFarm.visit(p));
        if (k == 4) data(new Economy(p, "market")).putInt("mana", 200);
        if (k == 9) say(p, speech[0]);
        if (k == 0 && l.dimension() == Level.OVERWORLD)
          p.setRespawnPosition(l.dimension(), pos.above(), p.getYRot(), true, true);
      }
      return InteractionResult.sidedSuccess(l.isClientSide);
    }
  }
}
