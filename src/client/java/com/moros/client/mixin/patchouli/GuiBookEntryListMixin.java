package com.moros.client.mixin.patchouli;

import net.minecraft.client.gui.components.EditBox;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "vazkii.patchouli.client.book.gui.GuiBookEntryList")
public class GuiBookEntryListMixin {
    @Inject(method = "createSearchBar", at = @At("RETURN"))
    private void matamoros$positionSearchBar(CallbackInfoReturnable<EditBox> cir) {
        EditBox field = cir.getReturnValue();
        field.setX(174);
        field.setY(-8);
    }
}
