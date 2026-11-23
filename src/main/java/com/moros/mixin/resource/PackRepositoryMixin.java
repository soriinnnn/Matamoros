package com.moros.mixin.resource;

import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackRepository;
import net.minecraft.server.packs.repository.PackSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

@Mixin(value = PackRepository.class, priority = 1500)
public class PackRepositoryMixin {
    @Inject(method = "rebuildSelected", at = @At("RETURN"), cancellable = true)
    private void matamoros$rebuildSelected$changeOrder(Collection<String> enabledNames, CallbackInfoReturnable<List<Pack>> cir) {
        List<Pack> list = cir.getReturnValue();
        if (list == null || list.isEmpty()) {
            return;
        }
        
        List<Pack> result = new ArrayList<>(list);
        List<Pack> matamoros = new ArrayList<>();
        Iterator<Pack> it = result.iterator();
        while (it.hasNext()) {
            Pack pack = it.next();
            if (pack.getId().equals("matamoros") || pack.getId().startsWith("matamoros_")) {
                matamoros.add(pack);
                it.remove();
            }
        }
        if (matamoros.isEmpty()) {
            return;
        }
        
        int insertIndex = -1;
        for (int i = 0; i < result.size(); i++) {
            if (matamoros$isUserPack(result.get(i))) {
                insertIndex = i;
                break;
            }
        }
        if (insertIndex >= 0) {
            result.addAll(insertIndex, matamoros);
        }
        else {
            result.addAll(matamoros);
        }
        
        cir.setReturnValue(Collections.unmodifiableList(result));
    }

    @Unique 
    private static boolean matamoros$isUserPack(Pack pack) {
        PackSource source = pack.getPackSource();
        return pack.getId().startsWith("file/") || source == PackSource.WORLD || source == PackSource.SERVER;
    }
}
