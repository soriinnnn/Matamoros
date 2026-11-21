package com.moros.feature.workstation.enchanting.menu;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import java.util.function.Consumer;

public class NotifyingContainer extends SimpleContainer {
    private final Consumer<Container> onChanged;

    public NotifyingContainer(int size, Consumer<Container> onChanged) {
        super(size);
        this.onChanged = onChanged;
    }

    @Override
    public void setChanged() {
        super.setChanged();
        onChanged.accept(this);
    }
}
