package fr.starling;

import com.google.gson.JsonObject;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.*;

final class Milling extends SingleItemRecipe {
  static final DeferredRegister<RecipeType<?>> TYPES =
      DeferredRegister.create(ForgeRegistries.RECIPE_TYPES, "starling");
  static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS =
      DeferredRegister.create(ForgeRegistries.RECIPE_SERIALIZERS, "starling");
  static final RegistryObject<RecipeType<Milling>> TYPE =
      TYPES.register(
          "milling",
          () ->
              new RecipeType<>() {
                public String toString() {
                  return "starling:milling";
                }
              });
  static final RegistryObject<RecipeSerializer<Milling>> SERIAL =
      SERIALIZERS.register("milling", Serializer::new);
  final int seconds;

  static void register(IEventBus bus) {
    TYPES.register(bus);
    SERIALIZERS.register(bus);
  }

  Milling(ResourceLocation id, Ingredient in, ItemStack out, int seconds) {
    super(TYPE.get(), SERIAL.get(), id, "", in, out);
    if (seconds < 1 || seconds > 300 || out.isEmpty() || out.getCount() > out.getMaxStackSize())
      throw new IllegalArgumentException(id.toString());
    this.seconds = seconds;
  }

  public boolean matches(Container c, Level l) {
    return accepts(c.getItem(0));
  }

  boolean accepts(ItemStack stack) {
    return ingredient.test(stack);
  }

  public boolean isSpecial() {
    return true;
  }

  public ItemStack getToastSymbol() {
    return new ItemStack(Mill.BLOCK.get());
  }

  static List<Milling> recipes(Level level) {
    return level.getRecipeManager().getAllRecipesFor(TYPE.get());
  }

  static class Serializer implements RecipeSerializer<Milling> {
    public Milling fromJson(ResourceLocation id, JsonObject json) {
      return new Milling(
          id,
          Ingredient.fromJson(json.get("ingredient")),
          ShapedRecipe.itemStackFromJson(json.getAsJsonObject("result")),
          json.get("seconds").getAsInt());
    }

    public Milling fromNetwork(ResourceLocation id, FriendlyByteBuf buf) {
      return new Milling(id, Ingredient.fromNetwork(buf), buf.readItem(), buf.readVarInt());
    }

    public void toNetwork(FriendlyByteBuf buf, Milling r) {
      r.ingredient.toNetwork(buf);
      buf.writeItem(r.result);
      buf.writeVarInt(r.seconds);
    }
  }
}
