package com.moros.mixin.entity.villager;

import com.moros.feature.equipment.quality.QualityGenerator;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractVillager.class)
public abstract class AbstractVillagerMixin {
    @Redirect(method = "addOffersFromItemListings", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/npc/VillagerTrades$ItemListing;getOffer(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/util/RandomSource;)Lnet/minecraft/world/item/trading/MerchantOffer;"))
    private MerchantOffer matamoros$addOffersFromItemListings(VillagerTrades.ItemListing listing, Entity entity, RandomSource random) {
        MerchantOffer offer = listing.getOffer(entity, random);
        if (offer == null || offer.getResult().isEmpty()) {
            return null;
        }
        QualityGenerator.applyRandomQualityIfQualifiable(offer.getResult(), random);
        return offer;
    }

    @Inject(method = "getOffers", at = @At("RETURN"))
    private void matamoros$getOffers(CallbackInfoReturnable<MerchantOffers> cir) {
        MerchantOffers offers = cir.getReturnValue();
        if (offers != null) {
            offers.removeIf(offer -> offer.getResult().isEmpty());
        }
    }
}
