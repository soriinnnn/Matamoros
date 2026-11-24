package com.moros.client.mixin.patchouli;

import net.minecraft.client.gui.components.EditBox;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(EditBox.class)
public interface EditBoxAccessor {
    @Accessor("highlightPos")
    int matamoros$getHighlightPos();

    @Accessor("displayPos")
    int matamoros$getDisplayPos();
}
