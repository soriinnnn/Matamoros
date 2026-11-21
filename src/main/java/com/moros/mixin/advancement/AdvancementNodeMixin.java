package com.moros.mixin.advancement;

import java.util.Comparator;
import java.util.Set;
import java.util.TreeSet;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementNode;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AdvancementNode.class)
public class AdvancementNodeMixin {
    @Shadow @Final @Mutable
    private Set<AdvancementNode> children;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void matamoros$init$makeChildrenDeterministic(AdvancementHolder holder, AdvancementNode parent, CallbackInfo ci) {
        this.children = new TreeSet<>(Comparator.comparing((AdvancementNode node) -> node.holder().id()));
    }
}
