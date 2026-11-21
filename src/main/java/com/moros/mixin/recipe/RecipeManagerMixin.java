package com.moros.mixin.recipe;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.moros.feature.equipment.item.filter.ModItemFilter;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.item.crafting.RecipeManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(RecipeManager.class)
public abstract class RecipeManagerMixin {
    @Unique
    private static final Set<ResourceLocation> BLOCKED_RECIPES = Set.of(
        ResourceLocation.withDefaultNamespace("iron_nugget_from_smelting"),
        ResourceLocation.withDefaultNamespace("iron_nugget_from_blasting"),
        ResourceLocation.withDefaultNamespace("gold_nugget_from_smelting"),
        ResourceLocation.withDefaultNamespace("gold_nugget_from_blasting")
    );

    @Inject(method = "apply(Ljava/util/Map;Lnet/minecraft/server/packs/resources/ResourceManager;Lnet/minecraft/util/profiling/ProfilerFiller;)V", at = @At("HEAD"))
    private void matamoros$apply(Map<ResourceLocation, JsonElement> map, ResourceManager resourceManager, ProfilerFiller profiler, CallbackInfo ci) {
        for (ResourceLocation id : BLOCKED_RECIPES) {
            map.remove(id);
        }
        map.entrySet().removeIf(entry -> {
            if (!entry.getValue().isJsonObject()) {
                return false;
            }
            JsonObject obj = entry.getValue().getAsJsonObject();
            return matamoros$isElementDisabled(obj.get("result")) || matamoros$isElementDisabled(obj.get("base"));
        });
    }

    @Unique
    private static boolean matamoros$isElementDisabled(JsonElement res) {
        if (res == null) {
            return false;
        }
        if (res.isJsonArray()) {
            JsonArray array = res.getAsJsonArray();
            if (array.isEmpty()) {
                return true;
            }
            for (JsonElement elem : array) {
                if (!matamoros$isElementDisabled(elem)) {
                    return false;
                }
            }
            return true;
        }
        String resultId = null;
        if (res.isJsonPrimitive()) {
            resultId = res.getAsString();
        } 
        else if (res.isJsonObject()) {
            JsonObject resObj = res.getAsJsonObject();
            if (resObj.has("id")) {
                resultId = resObj.get("id").getAsString();
            } 
            else if (resObj.has("item")) {
                resultId = resObj.get("item").getAsString();
            }
        }
        if (resultId == null) {
            return false;
        }
        ResourceLocation resLoc = ResourceLocation.tryParse(resultId);
        if (resLoc == null) {
            return false;
        }
        return BuiltInRegistries.ITEM.getOptional(resLoc).map(ModItemFilter::isDisabled).orElse(false);
    }
}
